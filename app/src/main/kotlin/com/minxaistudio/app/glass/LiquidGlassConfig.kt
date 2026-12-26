package com.minxaistudio.app.glass

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject

enum class AccentPreset(
    val id: String,
    val label: String,
    val primaryColor: Int,
    val secondaryColor: Int,
    val glowColor: Int
) {
    CYAN("cyan", "Liquid Cyan", Color.parseColor("#00E5FF"), Color.parseColor("#6366F1"), Color.parseColor("#4D00E5FF")),
    VIOLET("violet", "Nebula Violet", Color.parseColor("#A855F7"), Color.parseColor("#22D3EE"), Color.parseColor("#4DA855F7")),
    EMERALD("emerald", "Emerald Pulse", Color.parseColor("#10B981"), Color.parseColor("#06B6D4"), Color.parseColor("#4D10B981")),
    ROSE("rose", "Aurora Rose", Color.parseColor("#F43F5E"), Color.parseColor("#A855F7"), Color.parseColor("#4DF43F5E")),
    AMBER("amber", "Solar Amber", Color.parseColor("#F59E0B"), Color.parseColor("#EC4899"), Color.parseColor("#4DF59E0B")),
    COBALT("cobalt", "Electric Cobalt", Color.parseColor("#3B82F6"), Color.parseColor("#00E5FF"), Color.parseColor("#4D3B82F6"));

    companion object {
        fun fromId(id: String?): AccentPreset =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: CYAN
    }
}

enum class BackdropStyle(
    val id: String,
    val label: String,
    val symbol: String,
    val subtitle: String
) {
    AURORA("aurora", "Aurora", "~", "Flowing glass light ribbons"),
    STARS("stars", "Stars", "*", "Twinkling cosmic starfield"),
    SNOW("snow", "Snow", ".", "Soft drifting frosted flakes"),
    PARTICLES("particles", "Particles", "o", "Linked luminous glass nodes"),
    STATIC("static", "Static", "-", "Calm obsidian glass gradient");

    companion object {
        fun fromId(id: String?): BackdropStyle =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: AURORA
    }
}

enum class AnimationIntensity(
    val id: String,
    val label: String,
    val densityFactor: Float,
    val speedFactor: Float,
    val alphaFactor: Float
) {
    LOW("low", "Low", 0.55f, 0.55f, 0.65f),
    MEDIUM("medium", "Medium", 1.0f, 1.0f, 0.90f),
    HIGH("high", "High", 1.55f, 1.35f, 1.15f);

    companion object {
        fun fromId(id: String?): AnimationIntensity =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: MEDIUM
    }
}

enum class BuildStatus(val label: String, val color: Int, val bgColor: Int) {
    SUCCESS("Success", Color.parseColor("#34D399"), Color.parseColor("#2810B981")),
    BUILDING("Building", Color.parseColor("#38BDF8"), Color.parseColor("#280EA5E9")),
    FAILED("Failed", Color.parseColor("#FB7185"), Color.parseColor("#28F43F5E")),
    READY("Ready", Color.parseColor("#C084FC"), Color.parseColor("#28A855F7"));

    companion object {
        fun fromName(name: String?): BuildStatus =
            entries.firstOrNull {
                it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true)
            } ?: READY
    }
}

data class PreviewScreenSpec(
    val id: String,
    val title: String,
    val subtitle: String,
    val highlightChip: String,
    val cards: List<Pair<String, String>>
)

data class ProjectEntry(
    val id: String,
    val name: String,
    val description: String,
    val repoFullName: String,
    val platform: String,
    val status: BuildStatus,
    val fileCount: Int,
    val branch: String,
    val updatedAt: String,
    val keyFiles: List<String>,
    val screens: List<PreviewScreenSpec>
) {
    fun githubUrl(): String = "https://github.com/$repoFullName"
}

class LiquidGlassPrefs(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var accentPreset: AccentPreset
        get() = AccentPreset.fromId(prefs.getString(KEY_ACCENT, AccentPreset.CYAN.id))
        set(value) = prefs.edit().putString(KEY_ACCENT, value.id).apply()

    var backdropStyle: BackdropStyle
        get() = BackdropStyle.fromId(prefs.getString(KEY_BACKDROP, BackdropStyle.AURORA.id))
        set(value) = prefs.edit().putString(KEY_BACKDROP, value.id).apply()

    var animationIntensity: AnimationIntensity
        get() = AnimationIntensity.fromId(prefs.getString(KEY_INTENSITY, AnimationIntensity.MEDIUM.id))
        set(value) = prefs.edit().putString(KEY_INTENSITY, value.id).apply()

    var ambientOverlayEnabled: Boolean
        get() = prefs.getBoolean(KEY_AMBIENT, true)
        set(value) = prefs.edit().putBoolean(KEY_AMBIENT, value).apply()

    fun resetDefaults() {
        prefs.edit()
            .putString(KEY_ACCENT, AccentPreset.CYAN.id)
            .putString(KEY_BACKDROP, BackdropStyle.AURORA.id)
            .putString(KEY_INTENSITY, AnimationIntensity.MEDIUM.id)
            .putBoolean(KEY_AMBIENT, true)
            .apply()
    }

    fun loadProjects(): List<ProjectEntry> {
        val raw = prefs.getString(KEY_PROJECTS_JSON, null)
        if (raw.isNullOrBlank()) return defaultProjects()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    add(parseProject(arr.getJSONObject(i)))
                }
            }.ifEmpty { defaultProjects() }
        }.getOrElse { defaultProjects() }
    }

    fun saveProjects(projects: List<ProjectEntry>) {
        val arr = JSONArray()
        projects.forEach { arr.put(toJson(it)) }
        prefs.edit().putString(KEY_PROJECTS_JSON, arr.toString()).apply()
    }

    private fun parseProject(obj: JSONObject): ProjectEntry {
        val keyFiles = mutableListOf<String>()
        val filesArr = obj.optJSONArray("keyFiles")
        if (filesArr != null) {
            for (i in 0 until filesArr.length()) {
                keyFiles.add(filesArr.optString(i))
            }
        }
        val screens = mutableListOf<PreviewScreenSpec>()
        val screensArr = obj.optJSONArray("screens")
        if (screensArr != null) {
            for (i in 0 until screensArr.length()) {
                val s = screensArr.getJSONObject(i)
                val cards = mutableListOf<Pair<String, String>>()
                val cardsArr = s.optJSONArray("cards")
                if (cardsArr != null) {
                    for (j in 0 until cardsArr.length()) {
                        val c = cardsArr.getJSONObject(j)
                        cards.add(c.optString("title") to c.optString("body"))
                    }
                }
                screens.add(
                    PreviewScreenSpec(
                        id = s.optString("id", "screen_$i"),
                        title = s.optString("title", "Preview"),
                        subtitle = s.optString("subtitle", ""),
                        highlightChip = s.optString("highlightChip", "Live"),
                        cards = cards
                    )
                )
            }
        }
        return ProjectEntry(
            id = obj.optString("id", "project"),
            name = obj.optString("name", "Untitled"),
            description = obj.optString("description", ""),
            repoFullName = obj.optString("repoFullName", "minx-ai/studio"),
            platform = obj.optString("platform", "Android"),
            status = BuildStatus.fromName(obj.optString("status", BuildStatus.READY.name)),
            fileCount = obj.optInt("fileCount", 0),
            branch = obj.optString("branch", "main"),
            updatedAt = obj.optString("updatedAt", "Just now"),
            keyFiles = keyFiles,
            screens = screens
        )
    }

    private fun toJson(project: ProjectEntry): JSONObject {
        val filesArr = JSONArray()
        project.keyFiles.forEach { filesArr.put(it) }
        val screensArr = JSONArray()
        project.screens.forEach { s ->
            val cardsArr = JSONArray()
            s.cards.forEach { (title, body) ->
                cardsArr.put(JSONObject().put("title", title).put("body", body))
            }
            screensArr.put(
                JSONObject()
                    .put("id", s.id)
                    .put("title", s.title)
                    .put("subtitle", s.subtitle)
                    .put("highlightChip", s.highlightChip)
                    .put("cards", cardsArr)
            )
        }
        return JSONObject()
            .put("id", project.id)
            .put("name", project.name)
            .put("description", project.description)
            .put("repoFullName", project.repoFullName)
            .put("platform", project.platform)
            .put("status", project.status.name)
            .put("fileCount", project.fileCount)
            .put("branch", project.branch)
            .put("updatedAt", project.updatedAt)
            .put("keyFiles", filesArr)
            .put("screens", screensArr)
    }

    companion object {
        private const val PREFS_NAME = "minx_liquid_glass_prefs"
        private const val KEY_ACCENT = "accent_preset"
        private const val KEY_BACKDROP = "backdrop_style"
        private const val KEY_INTENSITY = "animation_intensity"
        private const val KEY_AMBIENT = "ambient_overlay_enabled"
        private const val KEY_PROJECTS_JSON = "projects_json"

        fun defaultProjects(): List<ProjectEntry> = listOf(
            ProjectEntry(
                id = "minx-ai-studio",
                name = "Minx AI Studio",
                description = "Liquid glass multi-platform AI builder for Android and desktop workflows.",
                repoFullName = "minx-ai/Minx-ai-studio",
                platform = "Android",
                status = BuildStatus.SUCCESS,
                fileCount = 42,
                branch = "main",
                updatedAt = "2m ago",
                keyFiles = listOf("MainActivity.kt", "LiquidGlassConfig.kt", "StudioGlassOverlay.kt", "AnimatedBackdropView.kt"),
                screens = listOf(
                    PreviewScreenSpec(
                        id = "workspace",
                        title = "Studio Workspace",
                        subtitle = "Prompt, inspect builds, and preview live UI screens.",
                        highlightChip = "AI Ready",
                        cards = listOf(
                            "Prompt Engine" to "Context-aware generation with automated repair loop.",
                            "Build Pipeline" to "Signed Android APK & desktop packaging via GitHub Actions.",
                            "Liquid Glass UI" to "Dynamic aurora, stars, snow, and particle backdrops."
                        )
                    ),
                    PreviewScreenSpec(
                        id = "builds",
                        title = "CI Build Monitor",
                        subtitle = "Live workflow status and signed artifact verification.",
                        highlightChip = "Green Build",
                        cards = listOf(
                            "Gradle Compile" to "Kotlin 17 target with Compose compiler plugin.",
                            "APK Verification" to "Signature and archive integrity checks enabled."
                        )
                    )
                )
            ),
            ProjectEntry(
                id = "nebula-notes",
                name = "Nebula Notes",
                description = "Offline-first frosted glass markdown workspace with smart tagging.",
                repoFullName = "minx-ai/nebula-notes",
                platform = "Multiplatform",
                status = BuildStatus.READY,
                fileCount = 28,
                branch = "main",
                updatedAt = "1h ago",
                keyFiles = listOf("App.kt", "NoteStore.kt", "EditorPane.kt"),
                screens = listOf(
                    PreviewScreenSpec(
                        id = "notes",
                        title = "Quick Capture",
                        subtitle = "Instant encrypted notes synced across devices.",
                        highlightChip = "Offline First",
                        cards = listOf(
                            "Daily Log" to "Structured markdown timeline with pinned tasks.",
                            "Smart Search" to "Fuzzy matching across titles, tags, and snippets."
                        )
                    )
                )
            ),
            ProjectEntry(
                id = "pulse-dashboard",
                name = "Pulse Metrics",
                description = "Real-time desktop & web analytics board with glowing alert states.",
                repoFullName = "minx-ai/pulse-metrics",
                platform = "Web",
                status = BuildStatus.BUILDING,
                fileCount = 19,
                branch = "dev",
                updatedAt = "15m ago",
                keyFiles = listOf("index.html", "metrics.ts", "theme.css"),
                screens = listOf(
                    PreviewScreenSpec(
                        id = "overview",
                        title = "Live Telemetry",
                        subtitle = "Streaming build latency and runtime diagnostics.",
                        highlightChip = "Streaming",
                        cards = listOf(
                            "Latency P95" to "118ms average across recent deployments.",
                            "Error Budget" to "99.94% healthy runs over the last 7 days."
                        )
                    )
                )
            )
        )
    }
}

object GlassUiKit {

    fun dp(context: Context, value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics).toInt()

    fun dpF(context: Context, value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics)

    fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    fun glassCard(
        context: Context,
        radiusDp: Float = 18f,
        strokeColor: Int = Color.argb(54, 255, 255, 255),
        topColor: Int = Color.argb(202, 17, 25, 48),
        bottomColor: Int = Color.argb(220, 9, 13, 28)
    ): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.TOP_BOTTOM,
        intArrayOf(topColor, bottomColor)
    ).apply {
        cornerRadius = dpF(context, radiusDp)
        setStroke(dp(context, 1f).coerceAtLeast(1), strokeColor)
    }

    fun accentGradient(
        context: Context,
        accent: AccentPreset,
        radiusDp: Float = 14f,
        alpha: Int = 235
    ): GradientDrawable = GradientDrawable(
        GradientDrawable.Orientation.LEFT_RIGHT,
        intArrayOf(
            withAlpha(accent.primaryColor, alpha),
            withAlpha(accent.secondaryColor, alpha)
        )
    ).apply {
        cornerRadius = dpF(context, radiusDp)
    }

    fun pill(
        context: Context,
        fillColor: Int,
        strokeColor: Int,
        strokeWidthDp: Float = 1f,
        radiusDp: Float = 99f
    ): GradientDrawable = GradientDrawable().apply {
        cornerRadius = dpF(context, radiusDp)
        setColor(fillColor)
        setStroke(dp(context, strokeWidthDp).coerceAtLeast(1), strokeColor)
    }

    fun ripple(
        context: Context,
        content: Drawable,
        rippleColor: Int = Color.argb(65, 255, 255, 255),
        radiusDp: Float = 14f
    ): RippleDrawable {
        val mask = GradientDrawable().apply {
            cornerRadius = dpF(context, radiusDp)
            setColor(Color.WHITE)
        }
        return RippleDrawable(ColorStateList.valueOf(rippleColor), content, mask)
    }

    fun text(
        context: Context,
        value: String,
        sizeSp: Float = 14f,
        color: Int = Color.WHITE,
        bold: Boolean = false,
        maxLines: Int = Int.MAX_VALUE
    ): TextView = TextView(context).apply {
        text = value
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        setTextColor(color)
        typeface = if (bold) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
        this.maxLines = maxLines
        includeFontPadding = false
    }

    fun chip(
        context: Context,
        label: String,
        textColor: Int,
        bgColor: Int,
        strokeColor: Int = withAlpha(textColor, 95)
    ): TextView = text(context, label, sizeSp = 11f, color = textColor, bold = true).apply {
        gravity = Gravity.CENTER
        background = pill(context, bgColor, strokeColor)
        setPadding(dp(context, 10f), dp(context, 5f), dp(context, 10f), dp(context, 5f))
    }

    fun actionButton(
        context: Context,
        label: String,
        accent: AccentPreset,
        primary: Boolean = false,
        onClick: () -> Unit
    ): TextView = text(
        context,
        label,
        sizeSp = 12.5f,
        color = if (primary) Color.parseColor("#040812") else Color.WHITE,
        bold = true
    ).apply {
        gravity = Gravity.CENTER
        val bg = if (primary) {
            accentGradient(context, accent, radiusDp = 12f)
        } else {
            pill(
                context,
                Color.argb(46, 255, 255, 255),
                withAlpha(accent.primaryColor, 95),
                radiusDp = 12f
            )
        }
        background = ripple(context, bg, withAlpha(accent.primaryColor, 85), radiusDp = 12f)
        setPadding(dp(context, 14f), dp(context, 10f), dp(context, 14f), dp(context, 10f))
        setOnClickListener { onClick() }
        attachPressScale(this)
    }

    fun attachPressScale(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90L).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(140L).start()
            }
            false
        }
    }
}
