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
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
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

        val sheetBg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#F00B1126"),
                Color.parseColor("#F7050812")
            )
        ).apply {
            val r = GlassUiKit.dpF(context, 28f)
            cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
            setStroke(
                GlassUiKit.dp(context, 1.2f).coerceAtLeast(1),
                GlassUiKit.withAlpha(accent.primaryColor, 110)
            )
        }

        val backdrop = AnimatedBackdropView(context, isAmbientOverlay = true).apply {
            configure(accent, prefs.backdropStyle, prefs.animationIntensity)
        }

        val sheetHost = FrameLayout(context).apply {
            background = sheetBg
            clipChildren = true
            clipToOutline = true
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (context.resources.displayMetrics.heightPixels * 0.88f).toInt(),
                Gravity.BOTTOM
            )
            setOnClickListener { }
            isClickable = true
            translationY = GlassUiKit.dpF(context, 360f)
            alpha = 0f
        }

        sheetHost.addView(
            backdrop,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        sheetHost.addView(content)

        val handleRow = LinearLayout(context).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(context, 10f), 0, GlassUiKit.dp(context, 6f))
        }
        handleRow.addView(View(context).apply {
            background = GlassUiKit.pill(
                context,
                Color.argb(95, 255, 255, 255),
                Color.TRANSPARENT
            )
            layoutParams = LinearLayout.LayoutParams(
                GlassUiKit.dp(context, 44f),
                GlassUiKit.dp(context, 4f)
            )
        })
        content.addView(handleRow)

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                GlassUiKit.dp(context, 18f),
                GlassUiKit.dp(context, 4f),
                GlassUiKit.dp(context, 18f),
                GlassUiKit.dp(context, 10f)
            )
        }
        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(
            GlassUiKit.text(context, project.name, sizeSp = 19f, color = Color.WHITE, bold = true)
        )
        titleCol.addView(
            GlassUiKit.text(
                context,
                project.repoFullName,
                sizeSp = 12f,
                color = Color.argb(175, 210, 224, 255)
            ).apply {
                setPadding(0, GlassUiKit.dp(context, 3f), 0, 0)
            }
        )
        header.addView(titleCol)

        val closeBtn = GlassUiKit.text(context, "Close", sizeSp = 12f, color = Color.WHITE, bold = true).apply {
            background = GlassUiKit.pill(
                context,
                Color.argb(44, 255, 255, 255),
                Color.argb(72, 255, 255, 255)
            )
            setPadding(
                GlassUiKit.dp(context, 14f),
                GlassUiKit.dp(context, 7f),
                GlassUiKit.dp(context, 14f),
                GlassUiKit.dp(context, 7f)
            )
            setOnClickListener { d.dismiss() }
        }
        header.addView(closeBtn)
        content.addView(header)

        val bodyHolder = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                GlassUiKit.dp(context, 16f),
                0,
                GlassUiKit.dp(context, 16f),
                GlassUiKit.dp(context, 16f)
            )
        }

        fun renderBody() {
            bodyHolder.removeAllViews()

            val badgeRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 0, 0, GlassUiKit.dp(context, 12f))
            }
            badgeRow.addView(
                GlassUiKit.chip(
                    context,
                    project.status.label,
                    project.status.color,
                    project.status.bgColor
                )
            )
            badgeRow.addView(View(context).apply {
                layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(context, 8f), 1)
            })
            badgeRow.addView(
                GlassUiKit.chip(
                    context,
                    project.platform,
                    accent.primaryColor,
                    GlassUiKit.withAlpha(accent.primaryColor, 34)
                )
            )
            badgeRow.addView(View(context).apply {
                layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
            })
            val modeBtn = GlassUiKit.text(
                context,
                if (isDesktopMode) "Desktop Frame" else "Mobile Frame",
                sizeSp = 11f,
                color = Color.WHITE,
                bold = true
            ).apply {
                background = GlassUiKit.pill(
                    context,
                    GlassUiKit.withAlpha(accent.secondaryColor, 58),
                    GlassUiKit.withAlpha(accent.secondaryColor, 145)
                )
                setPadding(
                    GlassUiKit.dp(context, 11f),
                    GlassUiKit.dp(context, 6f),
                    GlassUiKit.dp(context, 11f),
                    GlassUiKit.dp(context, 6f)
                )
                setOnClickListener {
                    isDesktopMode = !isDesktopMode
                    renderBody()
                }
            }
            badgeRow.addView(modeBtn)
            bodyHolder.addView(badgeRow)

            if (project.screens.isNotEmpty()) {
                val tabsScroll = HorizontalScrollView(context).apply {
                    isHorizontalScrollBarEnabled = false
                    setPadding(0, 0, 0, GlassUiKit.dp(context, 12f))
                }
                val tabsRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                project.screens.forEachIndexed { index, spec ->
                    val selected = index == selectedScreenIndex
                    val tab = GlassUiKit.text(
                        context,
                        spec.title,
                        sizeSp = 12f,
                        color = if (selected) Color.parseColor("#040812") else Color.WHITE,
                        bold = true
                    ).apply {
                        background = if (selected) {
                            GlassUiKit.accentGradient(context, accent, radiusDp = 99f)
                        } else {
                            GlassUiKit.pill(
                                context,
                                Color.argb(38, 255, 255, 255),
                                Color.argb(66, 255, 255, 255)
                            )
                        }
                        setPadding(
                            GlassUiKit.dp(context, 14f),
                            GlassUiKit.dp(context, 8f),
                            GlassUiKit.dp(context, 14f),
                            GlassUiKit.dp(context, 8f)
                        )
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { rightMargin = GlassUiKit.dp(context, 8f) }
                        setOnClickListener {
                            selectedScreenIndex = index
                            renderBody()
                        }
                    }
                    tabsRow.addView(tab)
                }
                tabsScroll.addView(tabsRow)
                bodyHolder.addView(tabsScroll)

                val activeSpec = project.screens[selectedScreenIndex.coerceIn(0, project.screens.lastIndex)]
                bodyHolder.addView(buildPreviewFrame(activeSpec, accent))
            } else {
                bodyHolder.addView(
                    GlassUiKit.text(
                        context,
                        project.description,
                        sizeSp = 13.5f,
                        color = Color.argb(215, 232, 240, 255)
                    )
                )
            }

            val metaCard = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = GlassUiKit.glassCard(context, radiusDp = 16f)
                setPadding(
                    GlassUiKit.dp(context, 14f),
                    GlassUiKit.dp(context, 14f),
                    GlassUiKit.dp(context, 14f),
                    GlassUiKit.dp(context, 14f)
                )
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = GlassUiKit.dp(context, 14f) }
            }
            metaCard.addView(
                GlassUiKit.text(
                    context,
                    "Branch: ${project.branch}  |  Files: ${project.fileCount}  |  Updated ${project.updatedAt}",
                    sizeSp = 11.5f,
                    color = Color.argb(190, 210, 224, 255),
                    bold = true
                )
            )
            if (project.keyFiles.isNotEmpty()) {
                val filesScroll = HorizontalScrollView(context).apply {
                    isHorizontalScrollBarEnabled = false
                    setPadding(0, GlassUiKit.dp(context, 10f), 0, 0)
                }
                val filesRow = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
                project.keyFiles.forEach { fileName ->
                    val pill = GlassUiKit.chip(
                        context,
                        fileName,
                        Color.argb(225, 225, 238, 255),
                        Color.argb(30, 255, 255, 255),
                        Color.argb(58, 255, 255, 255)
                    ).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        ).apply { rightMargin = GlassUiKit.dp(context, 6f) }
                    }
                    filesRow.addView(pill)
                }
                filesScroll.addView(filesRow)
                metaCard.addView(filesScroll)
            }
            bodyHolder.addView(metaCard)

            val actionRow = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = GlassUiKit.dp(context, 14f) }
            }
            val copyBtn = GlassUiKit.actionButton(context, "Copy URL", accent, primary = false) {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Repo URL", project.githubUrl()))
                Toast.makeText(context, "Copied repository URL", Toast.LENGTH_SHORT).show()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    rightMargin = GlassUiKit.dp(context, 8f)
                }
            }
            val openBtn = GlassUiKit.actionButton(context, "Open GitHub", accent, primary = true) {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(project.githubUrl())))
                }.onFailure {
                    Toast.makeText(context, "No browser available", Toast.LENGTH_SHORT).show()
                }
            }.apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            actionRow.addView(copyBtn)
            actionRow.addView(openBtn)
            bodyHolder.addView(actionRow)
        }

        renderBody()
        val scroll = ScrollView(context).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
            addView(bodyHolder)
        }
        content.addView(scroll)

        root.addView(sheetHost)
        d.setContentView(root)
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        d.show()

        sheetHost.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(260L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun buildPreviewFrame(spec: PreviewScreenSpec, accent: AccentPreset): View {
        val frameWrapper = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
        }
        val frame = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCard(
                context,
                radiusDp = if (isDesktopMode) 14f else 24f,
                strokeColor = GlassUiKit.withAlpha(accent.primaryColor, 105),
                topColor = Color.argb(228, 13, 21, 44),
                bottomColor = Color.argb(238, 6, 10, 24)
            )
            setPadding(
                GlassUiKit.dp(context, 16f),
                GlassUiKit.dp(context, 16f),
                GlassUiKit.dp(context, 16f),
                GlassUiKit.dp(context, 16f)
            )
            layoutParams = LinearLayout.LayoutParams(
                if (isDesktopMode) ViewGroup.LayoutParams.MATCH_PARENT
                else (context.resources.displayMetrics.widthPixels * 0.78f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val topRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topRow.addView(
            GlassUiKit.text(context, spec.title, sizeSp = 15.5f, color = Color.WHITE, bold = true).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        )
        topRow.addView(
            GlassUiKit.chip(
                context,
                spec.highlightChip,
                accent.primaryColor,
                GlassUiKit.withAlpha(accent.primaryColor, 38)
            )
        )
        frame.addView(topRow)

        if (spec.subtitle.isNotBlank()) {
            frame.addView(
                GlassUiKit.text(
                    context,
                    spec.subtitle,
                    sizeSp = 12f,
                    color = Color.argb(185, 214, 226, 255)
                ).apply {
                    setPadding(0, GlassUiKit.dp(context, 6f), 0, GlassUiKit.dp(context, 12f))
                }
            )
        }

        spec.cards.forEach { (title, body) ->
            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = GlassUiKit.pill(
                    context,
                    Color.argb(30, 255, 255, 255),
                    Color.argb(56, 255, 255, 255),
                    radiusDp = 12f
                )
                setPadding(
                    GlassUiKit.dp(context, 12f),
                    GlassUiKit.dp(context, 10f),
                    GlassUiKit.dp(context, 12f),
                    GlassUiKit.dp(context, 10f)
                )
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = GlassUiKit.dp(context, 8f) }
            }
            card.addView(GlassUiKit.text(context, title, sizeSp = 13f, color = Color.WHITE, bold = true))
            card.addView(
                GlassUiKit.text(
                    context,
                    body,
                    sizeSp = 11.5f,
                    color = Color.argb(190, 215, 226, 250)
                ).apply {
                    setPadding(0, GlassUiKit.dp(context, 4f), 0, 0)
                }
            )
            frame.addView(card)
        }

        frameWrapper.addView(frame)
        return frameWrapper
    }
}
