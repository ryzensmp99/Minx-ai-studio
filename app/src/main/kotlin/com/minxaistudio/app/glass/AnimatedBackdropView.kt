package com.minxaistudio.app.glass

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.Choreographer
import android.view.View
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random

class AnimatedBackdropView(
    context: Context,
    private val isAmbientOverlay: Boolean = false
) : View(context), Choreographer.FrameCallback {

    private var accent: AccentPreset = AccentPreset.CYAN
    private var style: BackdropStyle = BackdropStyle.AURORA
    private var intensity: AnimationIntensity = AnimationIntensity.MEDIUM
    private var timeSec: Float = 0f
    private var lastFrameNanos: Long = 0L
    private var running: Boolean = false
    private var seedW: Int = 0
    private var seedH: Int = 0

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeWidth = 1.6f }
    private val auroraPath = Path()

    private class Particle(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var radius: Float,
        var phase: Float,
        var depth: Float
    )

    private class ShootingStar(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var life: Float,
        var maxLife: Float
    )

    private val particles = mutableListOf<Particle>()
    private var shootingStar: ShootingStar? = null
    private var nextShootTimer: Float = 2.6f

    init {
        isClickable = false
        isFocusable = false
        importantForAccessibility = IMPORTANT_FOR_ACCESSIBILITY_NO
    }

    fun configure(
        accent: AccentPreset,
        style: BackdropStyle,
        intensity: AnimationIntensity
    ) {
        val styleChanged = this.style != style || this.intensity != intensity
        this.accent = accent
        this.style = style
        this.intensity = intensity
        if (styleChanged && width > 0 && height > 0) {
            reseedParticles(width, height)
        }
        updateLoopState()
        invalidate()
    }

    private fun reseedParticles(w: Int, h: Int) {
        seedW = w
        seedH = h
        particles.clear()
        val rng = Random(42 + style.ordinal * 13)
        val baseCount = when (style) {
            BackdropStyle.SNOW -> if (isAmbientOverlay) 28 else 54
            BackdropStyle.STARS -> if (isAmbientOverlay) 42 else 82
            BackdropStyle.PARTICLES -> if (isAmbientOverlay) 18 else 32
            BackdropStyle.AURORA, BackdropStyle.STATIC -> 0
        }
        val count = (baseCount * intensity.densityFactor).toInt().coerceAtLeast(0)
        repeat(count) {
            val depth = 0.35f + rng.nextFloat() * 0.65f
            val (vx, vy, rad) = when (style) {
                BackdropStyle.SNOW -> Triple(
                    (rng.nextFloat() - 0.5f) * 18f * depth,
                    (26f + rng.nextFloat() * 44f) * depth,
                    (1.8f + rng.nextFloat() * 4.2f) * depth
                )
                BackdropStyle.STARS -> Triple(
                    0f,
                    0f,
                    (1.0f + rng.nextFloat() * 2.5f) * depth
                )
                BackdropStyle.PARTICLES -> Triple(
                    (rng.nextFloat() - 0.5f) * 34f * depth,
                    (rng.nextFloat() - 0.5f) * 34f * depth,
                    (2.2f + rng.nextFloat() * 4.0f) * depth
                )
                else -> Triple(0f, 0f, 0f)
            }
            particles.add(
                Particle(
                    x = rng.nextFloat() * w,
                    y = rng.nextFloat() * h,
                    vx = vx,
                    vy = vy,
                    radius = rad * resources.displayMetrics.density * 0.62f,
                    phase = rng.nextFloat() * (2f * PI.toFloat()),
                    depth = depth
                )
            )
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w > 0 && h > 0 && (w != seedW || h != seedH)) {
            reseedParticles(w, h)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        updateLoopState()
    }

    override fun onDetachedFromWindow() {
        stopLoop()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        updateLoopState()
    }

    private fun updateLoopState() {
        val shouldRun = isAttachedToWindow && visibility == VISIBLE && style != BackdropStyle.STATIC
        if (shouldRun && !running) {
            running = true
            lastFrameNanos = 0L
            Choreographer.getInstance().postFrameCallback(this)
        } else if (!shouldRun && running) {
            stopLoop()
        }
    }

    private fun stopLoop() {
        running = false
        Choreographer.getInstance().removeFrameCallback(this)
    }

    override fun doFrame(frameTimeNanos: Long) {
        if (!running) return
        val dt = if (lastFrameNanos == 0L) {
            0.016f
        } else {
            ((frameTimeNanos - lastFrameNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        }
        lastFrameNanos = frameTimeNanos
        val scaledDt = dt * intensity.speedFactor
        timeSec += scaledDt
        stepSimulation(scaledDt)
        invalidate()
        Choreographer.getInstance().postFrameCallback(this)
    }

    private fun stepSimulation(dt: Float) {
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        when (style) {
            BackdropStyle.SNOW -> {
                for (p in particles) {
                    p.x += (p.vx + sin(timeSec * 1.1f + p.phase) * 16f * p.depth) * dt
                    p.y += p.vy * dt
                    if (p.y > h + 20f) {
                        p.y = -20f
                        p.x = Random.nextFloat() * w
                    }
                    if (p.x < -20f) p.x = w + 20f
                    if (p.x > w + 20f) p.x = -20f
                }
            }
            BackdropStyle.PARTICLES -> {
                for (p in particles) {
                    p.x += p.vx * dt
                    p.y += p.vy * dt
                    if (p.x < 0f || p.x > w) p.vx = -p.vx
                    if (p.y < 0f || p.y > h) p.vy = -p.vy
                    p.x = p.x.coerceIn(0f, w)
                    p.y = p.y.coerceIn(0f, h)
                }
            }
            BackdropStyle.STARS -> {
                nextShootTimer -= dt
                val active = shootingStar
                if (active == null && nextShootTimer <= 0f) {
                    shootingStar = ShootingStar(
                        x = w * (0.15f + Random.nextFloat() * 0.6f),
                        y = h * (0.05f + Random.nextFloat() * 0.35f),
                        vx = w * 0.55f,
                        vy = h * 0.24f,
                        life = 0f,
                        maxLife = 0.85f
                    )
                    nextShootTimer = 3.2f + Random.nextFloat() * 3.5f
                } else if (active != null) {
                    active.x += active.vx * dt
                    active.y += active.vy * dt
                    active.life += dt
                    if (active.life >= active.maxLife) shootingStar = null
                }
            }
            BackdropStyle.AURORA, BackdropStyle.STATIC -> Unit
        }
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val globalAlpha = (if (isAmbientOverlay) 0.42f else 1.0f) * intensity.alphaFactor

        if (!isAmbientOverlay) {
            paint.shader = LinearGradient(
                0f, 0f, w, h,
                intArrayOf(
                    Color.parseColor("#05070F"),
                    Color.parseColor("#0B1124"),
                    Color.parseColor("#120C28")
                ),
                null,
                Shader.TileMode.CLAMP
            )
            paint.alpha = 255
            canvas.drawRect(0f, 0f, w, h, paint)
            paint.shader = null
        }

        drawAmbientGlows(canvas, w, h, globalAlpha)

        when (style) {
            BackdropStyle.AURORA -> drawAurora(canvas, w, h, globalAlpha)
            BackdropStyle.SNOW -> drawSnow(canvas, globalAlpha)
            BackdropStyle.STARS -> drawStars(canvas, w, h, globalAlpha)
            BackdropStyle.PARTICLES -> drawParticles(canvas, w, globalAlpha)
            BackdropStyle.STATIC -> Unit
        }
    }

    private fun drawAmbientGlows(canvas: Canvas, w: Float, h: Float, globalAlpha: Float) {
        val r1 = maxOf(w, h) * 0.56f
        val cx1 = w * (0.18f + 0.08f * cos(timeSec * 0.28f))
        val cy1 = h * (0.16f + 0.06f * sin(timeSec * 0.22f))
        val a1 = ((if (isAmbientOverlay) 40 else 86) * globalAlpha).toInt().coerceIn(0, 140)
        paint.shader = RadialGradient(
            cx1, cy1, r1,
            GlassUiKit.withAlpha(accent.primaryColor, a1),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx1, cy1, r1, paint)

        val r2 = maxOf(w, h) * 0.52f
        val cx2 = w * (0.82f + 0.06f * sin(timeSec * 0.24f))
        val cy2 = h * (0.84f + 0.06f * cos(timeSec * 0.30f))
        val a2 = ((if (isAmbientOverlay) 36 else 78) * globalAlpha).toInt().coerceIn(0, 130)
        paint.shader = RadialGradient(
            cx2, cy2, r2,
            GlassUiKit.withAlpha(accent.secondaryColor, a2),
            Color.TRANSPARENT,
            Shader.TileMode.CLAMP
        )
        canvas.drawCircle(cx2, cy2, r2, paint)
        paint.shader = null
    }

    private fun drawAurora(canvas: Canvas, w: Float, h: Float, globalAlpha: Float) {
        val bandCount = 3
        val step = (w / 10f).coerceAtLeast(24f)
        for (b in 0 until bandCount) {
            val baseY = h * (0.20f + b * 0.22f)
            val amp = h * (0.045f + b * 0.015f)
            val thickness = h * 0.16f
            auroraPath.reset()
            auroraPath.moveTo(0f, baseY)
            var x = 0f
            while (x <= w + step) {
                val wave = sin(x / w * 4.2f + timeSec * (0.55f + b * 0.18f) + b * 1.9f) * amp
                auroraPath.lineTo(x, baseY + wave)
                x += step
            }
            auroraPath.lineTo(w + step, baseY + thickness)
            auroraPath.lineTo(0f, baseY + thickness)
            auroraPath.close()

            val c1 = if (b % 2 == 0) accent.primaryColor else accent.secondaryColor
            val c2 = if (b % 2 == 0) accent.secondaryColor else accent.primaryColor
            val alphaTop = ((if (isAmbientOverlay) 26 else 56) * globalAlpha).toInt().coerceIn(0, 95)
            paint.shader = LinearGradient(
                0f, baseY - amp, w, baseY + thickness,
                intArrayOf(
                    GlassUiKit.withAlpha(c1, 0),
                    GlassUiKit.withAlpha(c1, alphaTop),
                    GlassUiKit.withAlpha(c2, (alphaTop * 0.72f).toInt()),
                    GlassUiKit.withAlpha(c2, 0)
                ),
                null,
                Shader.TileMode.CLAMP
            )
            canvas.drawPath(auroraPath, paint)
        }
        paint.shader = null
    }

    private fun drawSnow(canvas: Canvas, globalAlpha: Float) {
        for (p in particles) {
            val twinkle = 0.72f + 0.28f * sin(timeSec * 1.6f + p.phase)
            val a = ((110 + 115 * p.depth) * twinkle * globalAlpha).toInt().coerceIn(18, 235)
            paint.color = Color.argb(a, 240, 248, 255)
            canvas.drawCircle(p.x, p.y, p.radius, paint)
            if (p.depth > 0.72f) {
                paint.color = GlassUiKit.withAlpha(accent.primaryColor, (a * 0.24f).toInt())
                canvas.drawCircle(p.x, p.y, p.radius * 2.2f, paint)
            }
        }
    }

    private fun drawStars(canvas: Canvas, w: Float, h: Float, globalAlpha: Float) {
        for (p in particles) {
            val twinkle = 0.32f + 0.68f * (0.5f + 0.5f * sin(timeSec * (1.8f + p.depth * 1.4f) + p.phase))
            val a = ((90 + 150 * p.depth) * twinkle * globalAlpha).toInt().coerceIn(15, 245)
            paint.color = if (p.depth > 0.78f) {
                GlassUiKit.withAlpha(accent.primaryColor, a)
            } else {
                Color.argb(a, 236, 244, 255)
            }
            canvas.drawCircle(p.x, p.y, p.radius, paint)
        }
        val shoot = shootingStar
        if (shoot != null) {
            val fade = (1f - shoot.life / shoot.maxLife).coerceIn(0f, 1f)
            val tailLen = minOf(w, h) * 0.16f
            val a = (220 * fade * globalAlpha).toInt().coerceIn(0, 245)
            linePaint.shader = LinearGradient(
                shoot.x, shoot.y,
                shoot.x - tailLen, shoot.y - tailLen * 0.44f,
                Color.argb(a, 255, 255, 255),
                GlassUiKit.withAlpha(accent.primaryColor, 0),
                Shader.TileMode.CLAMP
            )
            linePaint.strokeWidth = resources.displayMetrics.density * 2.2f
            canvas.drawLine(shoot.x, shoot.y, shoot.x - tailLen, shoot.y - tailLen * 0.44f, linePaint)
            linePaint.shader = null
        }
    }

    private fun drawParticles(canvas: Canvas, w: Float, globalAlpha: Float) {
        val maxDist = w * 0.24f
        val maxDistSq = maxDist * maxDist
        linePaint.strokeWidth = resources.displayMetrics.density * 1f
        for (i in particles.indices) {
            val a = particles[i]
            for (j in i + 1 until particles.size) {
                val b = particles[j]
                val dx = a.x - b.x
                val dy = a.y - b.y
                val distSq = dx * dx + dy * dy
                if (distSq < maxDistSq) {
                    val ratio = 1f - sqrt(distSq) / maxDist
                    val lineAlpha = (ratio * 78f * globalAlpha).toInt().coerceIn(0, 120)
                    linePaint.color = GlassUiKit.withAlpha(accent.primaryColor, lineAlpha)
                    canvas.drawLine(a.x, a.y, b.x, b.y, linePaint)
                }
            }
        }
        for (p in particles) {
            val pulse = 0.78f + 0.22f * sin(timeSec * 2.1f + p.phase)
            val coreColor = if (p.depth > 0.55f) accent.primaryColor else accent.secondaryColor
            val glowA = (62 * pulse * globalAlpha).toInt().coerceIn(0, 110)
            paint.color = GlassUiKit.withAlpha(coreColor, glowA)
            canvas.drawCircle(p.x, p.y, p.radius * 2.6f, paint)
            val coreA = (185 * pulse * globalAlpha).toInt().coerceIn(25, 240)
            paint.color = GlassUiKit.withAlpha(coreColor, coreA)
            canvas.drawCircle(p.x, p.y, p.radius, paint)
        }
    }
}
