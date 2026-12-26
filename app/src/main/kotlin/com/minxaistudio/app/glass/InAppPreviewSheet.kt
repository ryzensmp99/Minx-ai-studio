package com.minxaistudio.app.glass

import android.app.Dialog
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class InAppPreviewSheet(
    private val context: Context,
    private val project: ProjectEntry,
    private val prefs: LiquidGlassPrefs
) {
    private var dialog: Dialog? = null
    private var isDesktopMode: Boolean = false
    private var selectedScreenIndex: Int = 0

    fun show() {
        val accent = prefs.accentPreset
        val d = Dialog(context, android.R.style.Theme_Translucent_NoTitleBar).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(true)
            setCanceledOnTouchOutside(true)
        }
        dialog = d

        val root = FrameLayout(context).apply {
            setBackgroundColor(Color.argb(175, 2, 4, 12))
            setOnClickListener { d.dismiss() }
        }

        val sheetContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(
                    Color.parseColor("#F00B1126"),
                    Color.parseColor("#F7050812")
                )
            ).apply {
                val r = GlassUiKit.dpF(context, 28f)
                cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
                setStroke(GlassUiKit.dp(context, 1.2f).coerceAtLeast(1), GlassUiKit.withAlpha(accent.primaryColor, 110))
            }
            setOnClickListener { }
            isClickable = true
            translationY = GlassUiKit.dpF(context, 420f)
            alpha = 0f
        }

        val backdrop = AnimatedBackdropView(context, isAmbientOverlay = true).apply {
            configure(accent, prefs.backdropStyle, prefs.animationIntensity)
        }

        val sheetHost = FrameLayout(context).apply {
            background = sheetContainer.background
            clipChildren = true
            clipToOutline = true
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (context.resources.displayMetrics.heightPixels * 0.88f).toInt(),
                Gravity.BOTTOM
            )
            setOnClickListener { }
            isClickable = true
        }
        sheetHost.addView(
            backdrop,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        sheetContainer.background = null
        sheetContainer.translationY = 0f
        sheetContainer.alpha = 1f
        sheetHost.addView(
            sheetContainer,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )

        val handleRow = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(context, 10f), 0, GlassUiKit.dp(context, 4f))
        }
        handleRow.addView(View(context).apply {
            background = GradientDrawable().apply {
                cornerRadius = GlassUiKit.dpF(context, 99f)
                setColor(Color.argb(95, 255, 255, 255))
            }
            layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 44f), GlassUiKit.dp(context, 4f))
        })
        sheetContainer.addView(handleRow)

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                GlassUiKit.dp(context, 18f),
                GlassUiKit.dp(context, 8f),
                GlassUiKit.dp(context, 18f),
                GlassUiKit.dp(context, 10f)
            )
        }

        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val badgeRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        badgeRow.addView(
            GlassUiKit.pill(
                context,
                "PREVIEW UI",
                Color.parseColor("#04101A"),
                accent.primaryColor
            )
        )
        badgeRow.addView(GlassUiKit.spaceH(context, 6f))
        badgeRow.addView(
            GlassUiKit.pill(
                context,
                project.status.label,
                project.status.color,
                project.status.bgColor,
                GlassUiKit.withAlpha(project.status.color, 110)
            )
        )
        titleCol.addView(badgeRow)
        titleCol.addView(GlassUiKit.spaceV(context, 6f))
        titleCol.addView(GlassUiKit.label(context, project.name, 19f, GlassUiKit.TEXT_PRIMARY, bold = true))
        titleCol.addView(GlassUiKit.label(context, project.repoFullName, 11.5f, GlassUiKit.TEXT_MUTED))
        header.addView(titleCol)

        val closeBtn = GlassUiKit.label(context, "X", 13f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
            gravity = Gravity.CENTER
            background = GlassUiKit.ghostButtonDrawable(context, 12f)
            layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 36f), GlassUiKit.dp(context, 36f))
            setOnClickListener { d.dismiss() }
        }
        GlassUiKit.attachPressFeedback(closeBtn)
        header.addView(closeBtn)
        sheetContainer.addView(header)

        val contentHost = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                GlassUiKit.dp(context, 18f),
                GlassUiKit.dp(context, 2f),
                GlassUiKit.dp(context, 18f),
                GlassUiKit.dp(context, 24f)
            )
        }

        fun rebuildBody() {
            contentHost.removeAllViews()
            contentHost.addView(buildModeToggle(accent) { desktop ->
                isDesktopMode = desktop
                rebuildBody()
            })
            contentHost.addView(GlassUiKit.spaceV(context, 12f))
            contentHost.addView(buildScreenSelector(accent) { index ->
                selectedScreenIndex = index
                rebuildBody()
            })
            contentHost.addView(GlassUiKit.spaceV(context, 12f))
            contentHost.addView(buildDeviceMockup(accent))
            contentHost.addView(GlassUiKit.spaceV(context, 14f))
            contentHost.addView(buildFileSummaryCard(accent))
            contentHost.addView(GlassUiKit.spaceV(context, 14f))
            contentHost.addView(buildFooterActions(accent))
        }

        rebuildBody()

        val scroll = ScrollView(context).apply {
            isVerticalScrollBarEnabled = false
            addView(
                contentHost,
                FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            )
        }
        sheetContainer.addView(
            scroll,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
        )

        root.addView(sheetHost)
        d.setContentView(root)

        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            statusBarColor = Color.TRANSPARENT
            navigationBarColor = Color.TRANSPARENT
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                attributes = attributes.apply {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }

        sheetHost.translationY = GlassUiKit.dpF(context, 520f)
        sheetHost.alpha = 0f
        d.show()
        sheetHost.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(280)
            .setInterpolator(DecelerateInterpolator(1.7f))
            .start()
    }

    private fun buildModeToggle(accent: AccentPreset, onSelect: (Boolean) -> Unit): LinearLayout {
        val bar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 14f, fillAlpha = 26, strokeAlpha = 58)
            setPadding(GlassUiKit.dp(context, 4f), GlassUiKit.dp(context, 4f), GlassUiKit.dp(context, 4f), GlassUiKit.dp(context, 4f))
        }

        fun tab(title: String, active: Boolean, desktop: Boolean): TextView {
            return GlassUiKit.label(
                context,
                title,
                12f,
                if (active) Color.parseColor("#04101A") else GlassUiKit.TEXT_SECONDARY,
                bold = true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, GlassUiKit.dp(context, 9f), 0, GlassUiKit.dp(context, 9f))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                if (active) {
                    background = GlassUiKit.glowButtonDrawable(context, accent, radiusDp = 10f, solid = true)
                }
                setOnClickListener { if (isDesktopMode != desktop) onSelect(desktop) }
            }
        }

        bar.addView(tab("Phone Mockup", !isDesktopMode, false))
        bar.addView(tab("Desktop Mockup", isDesktopMode, true))
        return bar
    }

    private fun buildScreenSelector(accent: AccentPreset, onSelect: (Int) -> Unit): HorizontalScrollView {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        project.screens.forEachIndexed { idx, spec ->
            val active = idx == selectedScreenIndex
            val chip = GlassUiKit.label(
                context,
                spec.title,
                11.5f,
                if (active) GlassUiKit.TEXT_PRIMARY else GlassUiKit.TEXT_MUTED,
                bold = active
            ).apply {
                setPadding(GlassUiKit.dp(context, 13f), GlassUiKit.dp(context, 7f), GlassUiKit.dp(context, 13f), GlassUiKit.dp(context, 7f))
                background = if (active) {
                    GlassUiKit.glowButtonDrawable(context, accent, radiusDp = 999f, solid = false)
                } else {
                    GlassUiKit.ghostButtonDrawable(context, 999f)
                }
                setOnClickListener { onSelect(idx) }
            }
            GlassUiKit.attachPressFeedback(chip)
            row.addView(chip)
            if (idx < project.screens.lastIndex) row.addView(GlassUiKit.spaceH(context, 8f))
        }
        return HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
            addView(row)
        }
    }

    private fun buildDeviceMockup(accent: AccentPreset): View {
        val screen = project.screens.getOrElse(selectedScreenIndex) { project.screens.first() }
        return if (isDesktopMode) buildDesktopFrame(accent, screen) else buildPhoneFrame(accent, screen)
    }

    private fun buildPhoneFrame(accent: AccentPreset, screen: PreviewScreenSpec): View {
        val wrapper = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            orientation = LinearLayout.VERTICAL
        }

        val phone = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 236f), ViewGroup.LayoutParams.WRAP_CONTENT)
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#FF101830"),
                    Color.parseColor("#FF070A16")
                )
            ).apply {
                cornerRadius = GlassUiKit.dpF(context, 30f)
                setStroke(GlassUiKit.dp(context, 2.2f).coerceAtLeast(2), GlassUiKit.withAlpha(accent.primaryColor, 155))
            }
            setPadding(
                GlassUiKit.dp(context, 12f),
                GlassUiKit.dp(context, 10f),
                GlassUiKit.dp(context, 12f),
                GlassUiKit.dp(context, 10f)
            )
        }

        val notchRow = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, GlassUiKit.dp(context, 10f))
        }
        notchRow.addView(View(context).apply {
            layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 62f), GlassUiKit.dp(context, 13f))
            background = GradientDrawable().apply {
                cornerRadius = GlassUiKit.dpF(context, 99f)
                setColor(Color.parseColor("#FF03040A"))
                setStroke(GlassUiKit.dp(context, 0.8f).coerceAtLeast(1), Color.argb(60, 255, 255, 255))
            }
        })
        phone.addView(notchRow)

        val viewport = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 20f, fillAlpha = 36, strokeAlpha = 70, highlightAccentBorder = true)
            setPadding(GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 14f), GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 14f))
        }

        viewport.addView(
            GlassUiKit.pill(
                context,
                screen.highlightChip,
                accent.primaryColor,
                GlassUiKit.withAlpha(accent.primaryColor, 34),
                GlassUiKit.withAlpha(accent.primaryColor, 95)
            )
        )
        viewport.addView(GlassUiKit.spaceV(context, 8f))
        viewport.addView(GlassUiKit.label(context, screen.title, 17f, GlassUiKit.TEXT_PRIMARY, bold = true))
        viewport.addView(GlassUiKit.label(context, screen.subtitle, 11f, GlassUiKit.TEXT_SECONDARY))
        viewport.addView(GlassUiKit.spaceV(context, 10f))

        screen.cards.forEach { (heading, body) ->
            val mini = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 12f, fillAlpha = 28, strokeAlpha = 50)
                setPadding(GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 8f), GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 8f))
            }
            mini.addView(GlassUiKit.label(context, heading, 11.5f, GlassUiKit.TEXT_PRIMARY, bold = true))
            mini.addView(GlassUiKit.label(context, body, 9.8f, GlassUiKit.TEXT_MUTED))
            viewport.addView(mini)
            viewport.addView(GlassUiKit.spaceV(context, 7f))
        }

        val cta = GlassUiKit.label(context, "Run Action", 11f, Color.parseColor("#04101A"), bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(context, 8f), 0, GlassUiKit.dp(context, 8f))
            background = GlassUiKit.glowButtonDrawable(context, accent, radiusDp = 10f, solid = true)
        }
        viewport.addView(cta)
        phone.addView(viewport)

        val bottomNav = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(context, 10f), 0, GlassUiKit.dp(context, 4f))
        }
        project.screens.forEachIndexed { idx, s ->
            val active = idx == selectedScreenIndex
            val dot = GlassUiKit.label(context, s.title.take(1), 9.5f, if (active) accent.primaryColor else GlassUiKit.TEXT_MUTED, bold = true).apply {
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 28f), GlassUiKit.dp(context, 22f)).apply {
                    leftMargin = GlassUiKit.dp(context, 4f)
                    rightMargin = GlassUiKit.dp(context, 4f)
                }
                background = if (active) {
                    GradientDrawable().apply {
                        cornerRadius = GlassUiKit.dpF(context, 99f)
                        setColor(GlassUiKit.withAlpha(accent.primaryColor, 46))
                    }
                } else null
                setOnClickListener {
                    selectedScreenIndex = idx
                }
            }
            bottomNav.addView(dot)
        }
        phone.addView(bottomNav)
        wrapper.addView(phone)
        return wrapper
    }

    private fun buildDesktopFrame(accent: AccentPreset, screen: PreviewScreenSpec): View {
        val frame = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(
                    Color.parseColor("#FF101830"),
                    Color.parseColor("#FF070A16")
                )
            ).apply {
                cornerRadius = GlassUiKit.dpF(context, 18f)
                setStroke(GlassUiKit.dp(context, 1.8f).coerceAtLeast(2), GlassUiKit.withAlpha(accent.primaryColor, 145))
            }
        }

        val titleBar = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 9f), GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 9f))
            background = GradientDrawable().apply {
                val r = GlassUiKit.dpF(context, 18f)
                cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
                setColor(Color.argb(45, 255, 255, 255))
            }
        }
        listOf("#FF5F56", "#FFBD2E", "#27C93F").forEach { hex ->
            titleBar.addView(View(context).apply {
                layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 9f), GlassUiKit.dp(context, 9f)).apply {
                    rightMargin = GlassUiKit.dp(context, 6f)
                }
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor(hex))
                }
            })
        }
        val urlBar = GlassUiKit.label(context, "minx://preview/${project.repoFullName}/${screen.id}", 9.8f, GlassUiKit.TEXT_SECONDARY).apply {
            setPadding(GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 3f), GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 3f))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                leftMargin = GlassUiKit.dp(context, 6f)
            }
            background = GradientDrawable().apply {
                cornerRadius = GlassUiKit.dpF(context, 99f)
                setColor(Color.argb(30, 255, 255, 255))
            }
            maxLines = 1
        }
        titleBar.addView(urlBar)
        frame.addView(titleBar)

        val body = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 12f))
        }

        val sidebar = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 86f), ViewGroup.LayoutParams.WRAP_CONTENT)
            setPadding(GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 6f))
            background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 12f, fillAlpha = 22, strokeAlpha = 45)
        }
        project.screens.forEachIndexed { idx, s ->
            val active = idx == selectedScreenIndex
            val item = GlassUiKit.label(context, s.title, 10f, if (active) accent.primaryColor else GlassUiKit.TEXT_MUTED, bold = active).apply {
                setPadding(GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 6f))
                if (active) {
                    background = GradientDrawable().apply {
                        cornerRadius = GlassUiKit.dpF(context, 8f)
                        setColor(GlassUiKit.withAlpha(accent.primaryColor, 36))
                    }
                }
            }
            sidebar.addView(item)
        }
        body.addView(sidebar)
        body.addView(GlassUiKit.spaceH(context, 10f))

        val mainPane = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 12f, fillAlpha = 30, strokeAlpha = 62, highlightAccentBorder = true)
            setPadding(GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 10f), GlassUiKit.dp(context, 12f), GlassUiKit.dp(context, 10f))
        }
        mainPane.addView(GlassUiKit.label(context, screen.title, 14f, GlassUiKit.TEXT_PRIMARY, bold = true))
        mainPane.addView(GlassUiKit.label(context, screen.subtitle, 10.5f, accent.primaryColor))
        mainPane.addView(GlassUiKit.spaceV(context, 8f))
        screen.cards.forEach { (heading, desc) ->
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 10f, fillAlpha = 24, strokeAlpha = 45)
                setPadding(GlassUiKit.dp(context, 9f), GlassUiKit.dp(context, 7f), GlassUiKit.dp(context, 9f), GlassUiKit.dp(context, 7f))
            }
            card.addView(GlassUiKit.label(context, heading, 10.5f, GlassUiKit.TEXT_PRIMARY, bold = true))
            card.addView(GlassUiKit.label(context, desc, 9.5f, GlassUiKit.TEXT_MUTED))
            mainPane.addView(card)
            mainPane.addView(GlassUiKit.spaceV(context, 6f))
        }
        body.addView(mainPane)
        frame.addView(body)
        return frame
    }

    private fun buildFileSummaryCard(accent: AccentPreset): LinearLayout {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCardDrawable(context, accent, radiusDp = 18f, fillAlpha = 28, strokeAlpha = 60)
            setPadding(GlassUiKit.dp(context, 14f), GlassUiKit.dp(context, 14f), GlassUiKit.dp(context, 14f), GlassUiKit.dp(context, 14f))
        }

        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topRow.addView(
            GlassUiKit.label(context, "File Summary", 14f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        )
        topRow.addView(
            GlassUiKit.pill(
                context,
                "${project.fileCount} files • ${project.platform}",
                accent.primaryColor,
                GlassUiKit.withAlpha(accent.primaryColor, 34),
                GlassUiKit.withAlpha(accent.primaryColor, 95)
            )
        )
        card.addView(topRow)
        card.addView(GlassUiKit.spaceV(context, 8f))
        card.addView(GlassUiKit.label(context, project.description, 11.5f, GlassUiKit.TEXT_SECONDARY))
        card.addView(GlassUiKit.spaceV(context, 10f))

        project.keyFiles.forEach { filePath ->
            val ext = filePath.substringAfterLast(".", "file").uppercase()
            val extColor = when (ext) {
                "KT" -> Color.parseColor("#38BDF8")
                "KTS" -> Color.parseColor("#34D399")
                "YML", "YAML" -> Color.parseColor("#C084FC")
                "XML" -> Color.parseColor("#FBBF24")
                else -> accent.primaryColor
            }
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(GlassUiKit.dp(context, 8f), GlassUiKit.dp(context, 6f), GlassUiKit.dp(context, 8f), GlassUiKit.dp(context, 6f))
                background = GradientDrawable().apply {
                    cornerRadius = GlassUiKit.dpF(context, 10f)
                    setColor(Color.argb(18, 255, 255, 255))
                }
            }
            row.addView(GlassUiKit.pill(context, ext, extColor, GlassUiKit.withAlpha(extColor, 32)))
            row.addView(GlassUiKit.spaceH(context, 8f))
            row.addView(GlassUiKit.label(context, filePath, 10.5f, GlassUiKit.TEXT_SECONDARY).apply {
                maxLines = 1
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            card.addView(row)
            card.addView(GlassUiKit.spaceV(context, 5f))
        }
        return card
    }

    private fun buildFooterActions(accent: AccentPreset): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val githubBtn = GlassUiKit.label(context, "Open GitHub", 12.5f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(context, 12f), 0, GlassUiKit.dp(context, 12f))
            background = GlassUiKit.ghostButtonDrawable(context, 14f)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(project.githubUrl())))
                } catch (_: Throwable) {
                    Toast.makeText(context, "Could not open browser", Toast.LENGTH_SHORT).show()
                }
            }
        }
        val copyBtn = GlassUiKit.label(context, "Copy Summary", 12.5f, Color.parseColor("#04101A"), bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(context, 12f), 0, GlassUiKit.dp(context, 12f))
            background = GlassUiKit.glowButtonDrawable(context, accent, radiusDp = 14f, solid = true)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener {
                val summary = "${project.name} (${project.repoFullName}) • ${project.platform} • ${project.fileCount} files • ${project.status.label}"
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Minx Preview", summary))
                Toast.makeText(context, "Preview summary copied", Toast.LENGTH_SHORT).show()
            }
        }
        GlassUiKit.attachPressFeedback(githubBtn)
        GlassUiKit.attachPressFeedback(copyBtn)
        row.addView(githubBtn)
        row.addView(GlassUiKit.spaceH(context, 10f))
        row.addView(copyBtn)
        return row
    }
}
