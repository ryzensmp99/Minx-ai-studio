package com.minxaistudio.app.glass

import android.annotation.SuppressLint
import android.app.Activity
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
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.math.abs

class StudioGlassOverlay(private val activity: Activity) {

    private val prefs = LiquidGlassPrefs(activity)
    private var ambientView: AnimatedBackdropView? = null
    private var floatingDock: LinearLayout? = null
    private var sheetDialog: Dialog? = null

    private enum class StudioTab(val title: String) {
        PROJECTS("Projects"),
        LIVE("Live"),
        SETTINGS("Settings")
    }

    private var activeTab: StudioTab = StudioTab.PROJECTS
    private var searchQuery: String = ""
    private var selectedPlatformFilter: String = "All"

    fun attach() {
        val root = activity.findViewById<ViewGroup>(android.R.id.content) ?: return

        val ambient = AnimatedBackdropView(activity, isAmbientOverlay = true).apply {
            configure(prefs.accentPreset, prefs.backdropStyle, prefs.animationIntensity)
            visibility = if (prefs.ambientOverlayEnabled) View.VISIBLE else View.GONE
        }
        ambientView = ambient
        root.addView(
            ambient,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )

        val dock = buildFloatingDock()
        floatingDock = dock
        root.addView(
            dock,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.END or Gravity.CENTER_VERTICAL
            ).apply {
                rightMargin = GlassUiKit.dp(activity, 12f)
            }
        )

        ViewCompat.setOnApplyWindowInsetsListener(root) { _, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val lp = dock.layoutParams as? FrameLayout.LayoutParams
            if (lp != null) {
                lp.rightMargin = bars.right + GlassUiKit.dp(activity, 12f)
                dock.layoutParams = lp
            }
            insets
        }
    }

    fun refresh() {
        ambientView?.apply {
            configure(prefs.accentPreset, prefs.backdropStyle, prefs.animationIntensity)
            visibility = if (prefs.ambientOverlayEnabled) View.VISIBLE else View.GONE
        }
        floatingDock?.let { styleFloatingDock(it) }
    }

    fun detach() {
        sheetDialog?.dismiss()
        sheetDialog = null
        val root = activity.findViewById<ViewGroup>(android.R.id.content) ?: return
        ambientView?.let { root.removeView(it) }
        floatingDock?.let { root.removeView(it) }
        ambientView = null
        floatingDock = null
    }

    private fun styleFloatingDock(dock: LinearLayout) {
        val accent = prefs.accentPreset
        dock.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.argb(212, 16, 24, 48),
                Color.argb(226, 8, 12, 26)
            )
        ).apply {
            cornerRadius = GlassUiKit.dpF(activity, 999f)
            setStroke(
                GlassUiKit.dp(activity, 1.3f).coerceAtLeast(1),
                GlassUiKit.withAlpha(accent.primaryColor, 175)
            )
        }
        dock.elevation = GlassUiKit.dpF(activity, 10f)
        val dot = dock.findViewWithTag<View>("dock_dot")
        dot?.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(accent.primaryColor)
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildFloatingDock(): LinearLayout {
        val dock = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                GlassUiKit.dp(activity, 12f),
                GlassUiKit.dp(activity, 9f),
                GlassUiKit.dp(activity, 12f),
                GlassUiKit.dp(activity, 9f)
            )
        }
        val dot = View(activity).apply {
            tag = "dock_dot"
            layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(activity, 8f), GlassUiKit.dp(activity, 8f))
        }
        dock.addView(dot)
        dock.addView(GlassUiKit.spaceH(activity, 7f))
        dock.addView(GlassUiKit.label(activity, "Glass Hub", 11.5f, GlassUiKit.TEXT_PRIMARY, bold = true))
        styleFloatingDock(dock)

        var downRawY = 0f
        var startTransY = 0f
        var dragged = false
        dock.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downRawY = event.rawY
                    startTransY = v.translationY
                    dragged = false
                    v.animate().scaleX(0.95f).scaleY(0.95f).setDuration(80).start()
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = event.rawY - downRawY
                    if (abs(dy) > GlassUiKit.dpF(activity, 6f)) {
                        dragged = true
                    }
                    if (dragged) {
                        val half = activity.resources.displayMetrics.heightPixels * 0.36f
                        v.translationY = (startTransY + dy).coerceIn(-half, half)
                    }
                    true
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start()
                    if (!dragged && event.actionMasked == MotionEvent.ACTION_UP) {
                        openStudioSheet(activeTab)
                    }
                    true
                }
                else -> false
            }
        }
        return dock
    }

    fun openStudioSheet(initialTab: StudioTab = StudioTab.PROJECTS) {
        activeTab = initialTab
        sheetDialog?.dismiss()

        val d = Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(true)
            setCanceledOnTouchOutside(true)
        }
        sheetDialog = d

        val root = FrameLayout(activity).apply {
            setBackgroundColor(Color.argb(165, 2, 4, 12))
            setOnClickListener { d.dismiss() }
        }

        val sheetBackdrop = AnimatedBackdropView(activity, isAmbientOverlay = false)
        val sheetHost = FrameLayout(activity).apply {
            clipChildren = true
            clipToOutline = true
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (activity.resources.displayMetrics.heightPixels * 0.90f).toInt(),
                Gravity.BOTTOM
            )
            setOnClickListener { }
            isClickable = true
        }

        val sheetBody = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }
        sheetHost.addView(
            sheetBackdrop,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )
        sheetHost.addView(
            sheetBody,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        )

        fun applySheetChrome() {
            val accent = prefs.accentPreset
            sheetHost.background = GradientDrawable().apply {
                val r = GlassUiKit.dpF(activity, 28f)
                cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
                setColor(Color.parseColor("#FF060916"))
                setStroke(GlassUiKit.dp(activity, 1.3f).coerceAtLeast(1), GlassUiKit.withAlpha(accent.primaryColor, 118))
            }
            sheetBackdrop.configure(accent, prefs.backdropStyle, prefs.animationIntensity)
            refresh()
        }

        val headerContainer = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        val tabBarContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(GlassUiKit.dp(activity, 16f), 0, GlassUiKit.dp(activity, 16f), GlassUiKit.dp(activity, 10f))
        }
        val pageContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 4f),
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 28f)
            )
        }
        val scrollView = ScrollView(activity).apply {
            isVerticalScrollBarEnabled = false
            addView(
                pageContainer,
                FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            )
        }

        lateinit var renderAll: () -> Unit

        fun renderHeader() {
            headerContainer.removeAllViews()
            val accent = prefs.accentPreset
            val handleRow = LinearLayout(activity).apply {
                gravity = Gravity.CENTER
                setPadding(0, GlassUiKit.dp(activity, 10f), 0, GlassUiKit.dp(activity, 6f))
            }
            handleRow.addView(View(activity).apply {
                layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(activity, 46f), GlassUiKit.dp(activity, 4f))
                background = GradientDrawable().apply {
                    cornerRadius = GlassUiKit.dpF(activity, 99f)
                    setColor(Color.argb(105, 255, 255, 255))
                }
            })
            headerContainer.addView(handleRow)

            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(GlassUiKit.dp(activity, 18f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 18f), GlassUiKit.dp(activity, 12f))
            }
            val left = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            left.addView(GlassUiKit.label(activity, "Minx AI Studio", 20f, GlassUiKit.TEXT_PRIMARY, bold = true))
            left.addView(GlassUiKit.label(activity, "Liquid Glass • ${prefs.backdropStyle.label} • ${prefs.accentPreset.label}", 11.5f, accent.primaryColor))
            row.addView(left)

            val closeBtn = GlassUiKit.label(activity, "Done", 12f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
                gravity = Gravity.CENTER
                background = GlassUiKit.ghostButtonDrawable(activity, 12f)
                setPadding(GlassUiKit.dp(activity, 14f), GlassUiKit.dp(activity, 8f), GlassUiKit.dp(activity, 14f), GlassUiKit.dp(activity, 8f))
                setOnClickListener { d.dismiss() }
            }
            GlassUiKit.attachPressFeedback(closeBtn)
            row.addView(closeBtn)
            headerContainer.addView(row)
        }

        fun renderTabs() {
            tabBarContainer.removeAllViews()
            val accent = prefs.accentPreset
            val bar = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                background = GlassUiKit.glassCardDrawable(activity, accent, radiusDp = 16f, fillAlpha = 28, strokeAlpha = 60)
                setPadding(GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 4f))
            }
            StudioTab.entries.forEach { tab ->
                val selected = tab == activeTab
                val btn = GlassUiKit.label(
                    activity,
                    tab.title,
                    12.5f,
                    if (selected) Color.parseColor("#04101A") else GlassUiKit.TEXT_SECONDARY,
                    bold = true
                ).apply {
                    gravity = Gravity.CENTER
                    setPadding(0, GlassUiKit.dp(activity, 10f), 0, GlassUiKit.dp(activity, 10f))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    if (selected) {
                        background = GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 12f, solid = true)
                    }
                    setOnClickListener {
                        if (activeTab != tab) {
                            activeTab = tab
                            scrollView.scrollTo(0, 0)
                            renderAll()
                        }
                    }
                }
                bar.addView(btn)
            }
            tabBarContainer.addView(bar)
        }

        renderAll = {
            applySheetChrome()
            renderHeader()
            renderTabs()
            pageContainer.removeAllViews()
            val diagnostics = prefs.inspectStorageDiagnostics()
            when (activeTab) {
                StudioTab.PROJECTS -> renderProjectsTab(pageContainer, diagnostics, d) { renderAll() }
                StudioTab.LIVE -> renderLiveTab(pageContainer, diagnostics)
                StudioTab.SETTINGS -> renderSettingsTab(pageContainer, diagnostics) { renderAll() }
            }
        }

        sheetBody.addView(headerContainer)
        sheetBody.addView(tabBarContainer)
        sheetBody.addView(scrollView, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))

        root.addView(sheetHost)
        d.setContentView(root)
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
            statusBarColor = Color.TRANSPARENT
            navigationBarColor = Color.TRANSPARENT
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                attributes = attributes.apply {
                    layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }

        renderAll()
        sheetHost.translationY = GlassUiKit.dpF(activity, 560f)
        sheetHost.alpha = 0f
        d.show()
        sheetHost.animate()
            .translationY(0f)
            .alpha(1f)
            .setDuration(280)
            .setInterpolator(DecelerateInterpolator(1.7f))
            .start()
    }

    private fun renderProjectsTab(
        container: LinearLayout,
        diagnostics: DetectedDiagnostics,
        dialog: Dialog,
        onChanged: () -> Unit
    ) {
        val accent = prefs.accentPreset
        val allProjects = prefs.loadProjects(diagnostics)

        val searchCard = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = GlassUiKit.glassCardDrawable(activity, accent, radiusDp = 16f, fillAlpha = 28, strokeAlpha = 64)
            setPadding(GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 8f), GlassUiKit.dp(activity, 4f))
        }
        val searchInput = EditText(activity).apply {
            hint = "Search projects, repos, platforms..."
            setHintTextColor(GlassUiKit.TEXT_MUTED)
            setTextColor(GlassUiKit.TEXT_PRIMARY)
            textSize = 13f
            background = null
            setSingleLine(true)
            setText(searchQuery)
            setSelection(text.length)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setPadding(GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 10f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 10f))
        }
        searchCard.addView(searchInput)

        val addBtn = GlassUiKit.label(activity, "+ Add", 11.5f, Color.parseColor("#04101A"), bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 7f), GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 7f))
            background = GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 11f, solid = true)
            setOnClickListener { showAddProjectDialog(onChanged) }
        }
        GlassUiKit.attachPressFeedback(addBtn)
        searchCard.addView(addBtn)
        container.addView(searchCard)
        container.addView(GlassUiKit.spaceV(activity, 10f))

        val listContainer = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        val filterRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val platforms = listOf("All", "Android", "Desktop", "Multiplatform", "Web")

        fun populateList() {
            listContainer.removeAllViews()
            val q = searchQuery.trim().lowercase()
            val filtered = allProjects.filter { p ->
                val matchesQuery = q.isEmpty() ||
                    p.name.lowercase().contains(q) ||
                    p.repoFullName.lowercase().contains(q) ||
                    p.platform.lowercase().contains(q) ||
                    p.status.label.lowercase().contains(q)
                val matchesPlatform = selectedPlatformFilter == "All" ||
                    p.platform.lowercase().contains(selectedPlatformFilter.lowercase())
                matchesQuery && matchesPlatform
            }

            val countLabel = GlassUiKit.label(
                activity,
                "${filtered.size} project${if (filtered.size == 1) "" else "s"} ready",
                11.5f,
                GlassUiKit.TEXT_MUTED,
                bold = true
            )
            listContainer.addView(countLabel)
            listContainer.addView(GlassUiKit.spaceV(activity, 8f))

            if (filtered.isEmpty()) {
                val emptyCard = LinearLayout(activity).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = GlassUiKit.glassCardDrawable(activity, accent, radiusDp = 18f, fillAlpha = 24, strokeAlpha = 50)
                    setPadding(GlassUiKit.dp(activity, 20f), GlassUiKit.dp(activity, 26f), GlassUiKit.dp(activity, 20f), GlassUiKit.dp(activity, 26f))
                }
                emptyCard.addView(GlassUiKit.label(activity, "No matching projects", 15f, GlassUiKit.TEXT_PRIMARY, bold = true))
                emptyCard.addView(GlassUiKit.spaceV(activity, 6f))
                emptyCard.addView(GlassUiKit.label(activity, "Try another search or tap + Add to pin a repo.", 12f, GlassUiKit.TEXT_MUTED))
                listContainer.addView(emptyCard)
                return
            }

            filtered.forEach { project ->
                listContainer.addView(buildProjectCard(project, accent, dialog, onChanged))
                listContainer.addView(GlassUiKit.spaceV(activity, 12f))
            }
        }

        platforms.forEachIndexed { idx, plat ->
            val active = plat == selectedPlatformFilter
            val chip = GlassUiKit.label(
                activity,
                plat,
                11f,
                if (active) accent.primaryColor else GlassUiKit.TEXT_SECONDARY,
                bold = active
            ).apply {
                setPadding(GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 6f), GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 6f))
                background = if (active) {
                    GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 999f, solid = false)
                } else {
                    GlassUiKit.ghostButtonDrawable(activity, 999f)
                }
                setOnClickListener {
                    selectedPlatformFilter = plat
                    onChanged()
                }
            }
            GlassUiKit.attachPressFeedback(chip)
            filterRow.addView(chip)
            if (idx < platforms.lastIndex) filterRow.addView(GlassUiKit.spaceH(activity, 7f))
        }
        container.addView(HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            addView(filterRow)
        })
        container.addView(GlassUiKit.spaceV(activity, 10f))

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString() ?: ""
                populateList()
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        populateList()
        container.addView(listContainer)
    }

    private fun buildProjectCard(
        project: ProjectEntry,
        accent: AccentPreset,
        dialog: Dialog,
        onChanged: () -> Unit
    ): LinearLayout {
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCardDrawable(
                activity,
                accent,
                radiusDp = 22f,
                fillAlpha = 32,
                strokeAlpha = 70,
                highlightAccentBorder = project.id == "minx_ai_studio_core"
            )
            setPadding(GlassUiKit.dp(activity, 15f), GlassUiKit.dp(activity, 15f), GlassUiKit.dp(activity, 15f), GlassUiKit.dp(activity, 15f))
        }

        val topRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topRow.addView(
            GlassUiKit.pill(
                activity,
                project.repoFullName,
                GlassUiKit.TEXT_PRIMARY,
                Color.argb(38, 255, 255, 255),
                Color.argb(72, 255, 255, 255)
            )
        )
        topRow.addView(View(activity).apply { layoutParams = LinearLayout.LayoutParams(0, 1, 1f) })
        topRow.addView(
            GlassUiKit.pill(
                activity,
                "● ${project.status.label}",
                project.status.color,
                project.status.bgColor,
                GlassUiKit.withAlpha(project.status.color, 120)
            )
        )
        card.addView(topRow)
        card.addView(GlassUiKit.spaceV(activity, 10f))

        val titleRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        titleRow.addView(
            GlassUiKit.label(activity, project.name, 17.5f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        )
        if (project.id.startsWith("custom_")) {
            val removeBtn = GlassUiKit.label(activity, "Remove", 10.5f, Color.parseColor("#FB7185"), bold = true).apply {
                setPadding(GlassUiKit.dp(activity, 8f), GlassUiKit.dp(activity, 3f), GlassUiKit.dp(activity, 8f), GlassUiKit.dp(activity, 3f))
                setOnClickListener {
                    prefs.removeCustomProject(project.id)
                    onChanged()
                }
            }
            titleRow.addView(removeBtn)
        }
        card.addView(titleRow)
        card.addView(GlassUiKit.spaceV(activity, 4f))
        card.addView(GlassUiKit.label(activity, project.description, 12f, GlassUiKit.TEXT_SECONDARY))
        card.addView(GlassUiKit.spaceV(activity, 10f))

        val metaRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        metaRow.addView(
            GlassUiKit.pill(
                activity,
                project.platform,
                accent.primaryColor,
                GlassUiKit.withAlpha(accent.primaryColor, 32),
                GlassUiKit.withAlpha(accent.primaryColor, 95)
            )
        )
        metaRow.addView(GlassUiKit.spaceH(activity, 6f))
        metaRow.addView(
            GlassUiKit.pill(
                activity,
                "${project.fileCount} files",
                GlassUiKit.TEXT_SECONDARY,
                Color.argb(24, 255, 255, 255)
            )
        )
        metaRow.addView(GlassUiKit.spaceH(activity, 6f))
        metaRow.addView(
            GlassUiKit.pill(
                activity,
                "${project.branch} • ${project.updatedAt}",
                GlassUiKit.TEXT_MUTED,
                Color.argb(18, 255, 255, 255)
            )
        )
        card.addView(metaRow)
        card.addView(GlassUiKit.spaceV(activity, 12f))

        val actionsRow1 = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        val openBuildBtn = quickActionButton("Open in Build", accent, glowing = false) {
            copyText("Project", project.repoFullName)
            Toast.makeText(activity, "Copied ${project.repoFullName} • Switch to Build tab", Toast.LENGTH_SHORT).show()
            dialog.dismiss()
        }
        val liveLogsBtn = quickActionButton("Live Logs", accent, glowing = false) {
            openUrl(project.actionsUrl())
        }
        actionsRow1.addView(openBuildBtn)
        actionsRow1.addView(GlassUiKit.spaceH(activity, 8f))
        actionsRow1.addView(liveLogsBtn)
        card.addView(actionsRow1)
        card.addView(GlassUiKit.spaceV(activity, 8f))

        val actionsRow2 = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        val githubBtn = quickActionButton("GitHub", accent, glowing = false) {
            openUrl(project.githubUrl())
        }
        val previewBtn = quickActionButton("Preview UI", accent, glowing = true) {
            InAppPreviewSheet(activity, project, prefs).show()
        }
        actionsRow2.addView(githubBtn)
        actionsRow2.addView(GlassUiKit.spaceH(activity, 8f))
        actionsRow2.addView(previewBtn)
        card.addView(actionsRow2)

        return card
    }

    private fun quickActionButton(
        title: String,
        accent: AccentPreset,
        glowing: Boolean,
        onClick: () -> Unit
    ): TextView {
        val btn = GlassUiKit.label(
            activity,
            title,
            12f,
            if (glowing) Color.parseColor("#04101A") else GlassUiKit.TEXT_PRIMARY,
            bold = true
        ).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(activity, 10f), 0, GlassUiKit.dp(activity, 10f))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            background = if (glowing) {
                GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 12f, solid = true)
            } else {
                GlassUiKit.ghostButtonDrawable(activity, 12f)
            }
            setOnClickListener { onClick() }
        }
        GlassUiKit.attachPressFeedback(btn)
        return btn
    }

    private fun renderLiveTab(container: LinearLayout, diagnostics: DetectedDiagnostics) {
        val accent = prefs.accentPreset
        val primary = prefs.buildPrimaryStudioProject()

        val hero = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCardDrawable(activity, accent, radiusDp = 22f, fillAlpha = 36, strokeAlpha = 92, highlightAccentBorder = true)
            setPadding(GlassUiKit.dp(activity, 16f), GlassUiKit.dp(activity, 18f), GlassUiKit.dp(activity, 16f), GlassUiKit.dp(activity, 18f))
        }
        val badgeRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        badgeRow.addView(GlassUiKit.pill(activity, "● BUILD COMPLETED", Color.parseColor("#34D399"), Color.parseColor("#2C10B981"), Color.parseColor("#7010B981")))
        badgeRow.addView(GlassUiKit.spaceH(activity, 8f))
        badgeRow.addView(GlassUiKit.pill(activity, "SIGNED APK", accent.primaryColor, GlassUiKit.withAlpha(accent.primaryColor, 34)))
        hero.addView(badgeRow)
        hero.addView(GlassUiKit.spaceV(activity, 12f))
        hero.addView(GlassUiKit.label(activity, "Minx AI Studio is Ready", 19f, GlassUiKit.TEXT_PRIMARY, bold = true))
        hero.addView(GlassUiKit.spaceV(activity, 4f))
        hero.addView(GlassUiKit.label(activity, "Inspect your app's screens in interactive Phone & Desktop frames or jump straight to GitHub Actions logs.", 12.5f, GlassUiKit.TEXT_SECONDARY))
        hero.addView(GlassUiKit.spaceV(activity, 16f))

        val previewCta = GlassUiKit.label(activity, "✨  Preview UI", 14.5f, Color.parseColor("#04101A"), bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(activity, 13f), 0, GlassUiKit.dp(activity, 13f))
            background = GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 15f, solid = true)
            elevation = GlassUiKit.dpF(activity, 8f)
            setOnClickListener { InAppPreviewSheet(activity, primary, prefs).show() }
        }
        GlassUiKit.attachPressFeedback(previewCta)
        hero.addView(previewCta)
        hero.addView(GlassUiKit.spaceV(activity, 10f))

        val actionsBtn = GlassUiKit.label(activity, "Open GitHub Actions", 12.5f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(activity, 11f), 0, GlassUiKit.dp(activity, 11f))
            background = GlassUiKit.ghostButtonDrawable(activity, 13f)
            setOnClickListener { openUrl(primary.actionsUrl()) }
        }
        GlassUiKit.attachPressFeedback(actionsBtn)
        hero.addView(actionsBtn)
        container.addView(hero)
        container.addView(GlassUiKit.spaceV(activity, 14f))

        val statusCard = settingsSectionCard("Pipeline Summary", "Signing & storage checks", accent)
        statusCard.addView(infoRow("Repository", primary.repoFullName, accent.primaryColor))
        statusCard.addView(infoRow("Minification", "Disabled (Safe Signing)", Color.parseColor("#34D399")))
        statusCard.addView(infoRow("GitHub Token", diagnostics.githubTokenLabel, if (diagnostics.githubTokenConnected) Color.parseColor("#34D399") else GlassUiKit.TEXT_MUTED))
        statusCard.addView(infoRow("Gemini Keys", if (diagnostics.geminiKeyCount > 0) "${diagnostics.geminiKeyCount} key(s) detected" else "Managed in Studio", accent.primaryColor))
        container.addView(statusCard)
    }

    private fun renderSettingsTab(
        container: LinearLayout,
        diagnostics: DetectedDiagnostics,
        onChanged: () -> Unit
    ) {
        val accent = prefs.accentPreset

        val accentSection = settingsSectionCard("Theme Accent Color", "Updates glass borders, glow, and buttons live", accent)
        val swatchGrid = LinearLayout(activity).apply { orientation = LinearLayout.VERTICAL }
        AccentPreset.entries.chunked(2).forEach { pair ->
            val row = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
            pair.forEachIndexed { idx, preset ->
                val selected = preset == accent
                val card = LinearLayout(activity).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                    setPadding(GlassUiKit.dp(activity, 11f), GlassUiKit.dp(activity, 10f), GlassUiKit.dp(activity, 11f), GlassUiKit.dp(activity, 10f))
                    background = if (selected) {
                        GlassUiKit.glowButtonDrawable(activity, preset, radiusDp = 13f, solid = false)
                    } else {
                        GlassUiKit.ghostButtonDrawable(activity, 13f)
                    }
                    setOnClickListener {
                        prefs.accentPreset = preset
                        onChanged()
                    }
                }
                card.addView(View(activity).apply {
                    layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(activity, 16f), GlassUiKit.dp(activity, 16f))
                    background = GradientDrawable(
                        GradientDrawable.Orientation.TL_BR,
                        intArrayOf(preset.primaryColor, preset.secondaryColor)
                    ).apply { shape = GradientDrawable.OVAL }
                })
                card.addView(GlassUiKit.spaceH(activity, 8f))
                card.addView(GlassUiKit.label(activity, preset.label, 11.5f, if (selected) GlassUiKit.TEXT_PRIMARY else GlassUiKit.TEXT_SECONDARY, bold = selected))
                GlassUiKit.attachPressFeedback(card)
                row.addView(card)
                if (idx == 0) row.addView(GlassUiKit.spaceH(activity, 8f))
            }
            swatchGrid.addView(row)
            swatchGrid.addView(GlassUiKit.spaceV(activity, 8f))
        }
        accentSection.addView(swatchGrid)
        container.addView(accentSection)
        container.addView(GlassUiKit.spaceV(activity, 12f))

        val bgSection = settingsSectionCard("Animated Background Style", "Snow, Stars, Aurora, Particles, or Static", accent)
        BackdropStyle.entries.forEach { style ->
            val active = style == prefs.backdropStyle
            val item = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 10f), GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 10f))
                background = if (active) {
                    GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 13f, solid = false)
                } else {
                    GlassUiKit.ghostButtonDrawable(activity, 13f)
                }
                setOnClickListener {
                    prefs.backdropStyle = style
                    onChanged()
                }
            }
            val glyph = GlassUiKit.label(activity, style.symbol, 15f, if (active) accent.primaryColor else GlassUiKit.TEXT_MUTED, bold = true).apply {
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(GlassUiKit.dp(activity, 28f), GlassUiKit.dp(activity, 28f))
                background = GradientDrawable().apply {
                    cornerRadius = GlassUiKit.dpF(activity, 8f)
                    setColor(if (active) GlassUiKit.withAlpha(accent.primaryColor, 40) else Color.argb(24, 255, 255, 255))
                }
            }
            item.addView(glyph)
            item.addView(GlassUiKit.spaceH(activity, 10f))
            val textCol = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
            textCol.addView(GlassUiKit.label(activity, style.label, 12.5f, GlassUiKit.TEXT_PRIMARY, bold = true))
            textCol.addView(GlassUiKit.label(activity, style.subtitle, 10.5f, GlassUiKit.TEXT_MUTED))
            item.addView(textCol)
            if (active) {
                item.addView(GlassUiKit.pill(activity, "Active", Color.parseColor("#04101A"), accent.primaryColor))
            }
            GlassUiKit.attachPressFeedback(item)
            bgSection.addView(item)
            bgSection.addView(GlassUiKit.spaceV(activity, 7f))
        }
        container.addView(bgSection)
        container.addView(GlassUiKit.spaceV(activity, 12f))

        val intensitySection = settingsSectionCard("Animation Intensity", "Control motion density, speed, and battery usage", accent)
        val segBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            background = GradientDrawable().apply {
                cornerRadius = GlassUiKit.dpF(activity, 14f)
                setColor(Color.argb(24, 255, 255, 255))
                setStroke(GlassUiKit.dp(activity, 1f).coerceAtLeast(1), Color.argb(46, 255, 255, 255))
            }
            setPadding(GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 4f), GlassUiKit.dp(activity, 4f))
        }
        AnimationIntensity.entries.forEach { level ->
            val active = level == prefs.animationIntensity
            val btn = GlassUiKit.label(
                activity,
                level.label,
                12f,
                if (active) Color.parseColor("#04101A") else GlassUiKit.TEXT_SECONDARY,
                bold = true
            ).apply {
                gravity = Gravity.CENTER
                setPadding(0, GlassUiKit.dp(activity, 9f), 0, GlassUiKit.dp(activity, 9f))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                if (active) background = GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 10f, solid = true)
                setOnClickListener {
                    prefs.animationIntensity = level
                    onChanged()
                }
            }
            segBar.addView(btn)
        }
        intensitySection.addView(segBar)
        intensitySection.addView(GlassUiKit.spaceV(activity, 10f))

        val ambientToggle = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 10f), GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 10f))
            background = GlassUiKit.ghostButtonDrawable(activity, 13f)
            setOnClickListener {
                prefs.ambientOverlayEnabled = !prefs.ambientOverlayEnabled
                onChanged()
            }
        }
        ambientToggle.addView(
            GlassUiKit.label(activity, "Subtle ambient glow on main screen", 12f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        )
        ambientToggle.addView(
            GlassUiKit.pill(
                activity,
                if (prefs.ambientOverlayEnabled) "ON" else "OFF",
                if (prefs.ambientOverlayEnabled) Color.parseColor("#04101A") else GlassUiKit.TEXT_MUTED,
                if (prefs.ambientOverlayEnabled) accent.primaryColor else Color.argb(38, 255, 255, 255)
            )
        )
        intensitySection.addView(ambientToggle)
        container.addView(intensitySection)
        container.addView(GlassUiKit.spaceV(activity, 12f))

        val geminiSection = settingsSectionCard("Gemini API Keys & Model Fallback", "Tap any model to promote it to primary", accent)
        geminiSection.addView(
            infoRow(
                "API Keys",
                if (diagnostics.geminiKeyCount > 0) "${diagnostics.geminiKeyCount} active key(s) detected" else "Configured inside main Settings",
                if (diagnostics.geminiKeyCount > 0) Color.parseColor("#34D399") else GlassUiKit.TEXT_SECONDARY
            )
        )
        geminiSection.addView(GlassUiKit.spaceV(activity, 6f))
        val chain = prefs.modelFallbackChain
        chain.forEachIndexed { idx, model ->
            val primary = idx == 0
            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(GlassUiKit.dp(activity, 11f), GlassUiKit.dp(activity, 9f), GlassUiKit.dp(activity, 11f), GlassUiKit.dp(activity, 9f))
                background = if (primary) {
                    GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 12f, solid = false)
                } else {
                    GlassUiKit.ghostButtonDrawable(activity, 12f)
                }
                setOnClickListener {
                    val updated = listOf(model) + chain.filterNot { it == model }
                    prefs.modelFallbackChain = updated
                    Toast.makeText(activity, "Primary model set to $model", Toast.LENGTH_SHORT).show()
                    onChanged()
                }
            }
            row.addView(
                GlassUiKit.label(activity, "${idx + 1}. $model", 12f, GlassUiKit.TEXT_PRIMARY, bold = primary).apply {
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                }
            )
            row.addView(
                GlassUiKit.pill(
                    activity,
                    if (primary) "Primary" else "Fallback",
                    if (primary) accent.primaryColor else GlassUiKit.TEXT_MUTED,
                    if (primary) GlassUiKit.withAlpha(accent.primaryColor, 34) else Color.argb(24, 255, 255, 255)
                )
            )
            geminiSection.addView(row)
            geminiSection.addView(GlassUiKit.spaceV(activity, 6f))
        }
        container.addView(geminiSection)
        container.addView(GlassUiKit.spaceV(activity, 12f))

        val ghSection = settingsSectionCard("GitHub Token Status", "Read-only connection diagnostics", accent)
        ghSection.addView(
            infoRow(
                "Token Status",
                diagnostics.githubTokenLabel,
                if (diagnostics.githubTokenConnected) Color.parseColor("#34D399") else Color.parseColor("#FBBF24")
            )
        )
        ghSection.addView(infoRow("Default Repo", "ryzensmp99/Minx-AI-Studio", accent.primaryColor))
        ghSection.addView(infoRow("Prefs Scanned", "${diagnostics.scannedPrefsCount} store(s)", GlassUiKit.TEXT_SECONDARY))
        ghSection.addView(GlassUiKit.spaceV(activity, 8f))
        val ghRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        ghRow.addView(quickActionButton("Open Repo", accent, glowing = false) {
            openUrl("https://github.com/ryzensmp99/Minx-AI-Studio")
        })
        ghRow.addView(GlassUiKit.spaceH(activity, 8f))
        ghRow.addView(quickActionButton("Open Actions", accent, glowing = false) {
            openUrl("https://github.com/ryzensmp99/Minx-AI-Studio/actions")
        })
        ghSection.addView(ghRow)
        container.addView(ghSection)
        container.addView(GlassUiKit.spaceV(activity, 12f))

        val (versionName, versionCode) = readVersionInfo()
        val aboutSection = settingsSectionCard("About & Version", "Package, build & APK signing info", accent)
        aboutSection.addView(infoRow("App", "Minx AI Studio", GlassUiKit.TEXT_PRIMARY))
        aboutSection.addView(infoRow("Package", activity.packageName, GlassUiKit.TEXT_SECONDARY))
        aboutSection.addView(infoRow("Version", "$versionName (build $versionCode)", accent.primaryColor))
        aboutSection.addView(infoRow("Signing", "Preserved (no minify/shrink)", Color.parseColor("#34D399")))
        aboutSection.addView(GlassUiKit.spaceV(activity, 10f))
        val previewSelf = quickActionButton("✨  Preview UI", accent, glowing = true) {
            InAppPreviewSheet(activity, prefs.buildPrimaryStudioProject(), prefs).show()
        }
        aboutSection.addView(previewSelf)
        container.addView(aboutSection)
    }

    private fun settingsSectionCard(title: String, subtitle: String, accent: AccentPreset): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCardDrawable(activity, accent, radiusDp = 20f, fillAlpha = 28, strokeAlpha = 60)
            setPadding(GlassUiKit.dp(activity, 15f), GlassUiKit.dp(activity, 14f), GlassUiKit.dp(activity, 15f), GlassUiKit.dp(activity, 14f))
            addView(GlassUiKit.label(activity, title, 15f, GlassUiKit.TEXT_PRIMARY, bold = true))
            addView(GlassUiKit.label(activity, subtitle, 11f, GlassUiKit.TEXT_MUTED))
            addView(GlassUiKit.spaceV(activity, 10f))
        }
    }

    private fun infoRow(key: String, value: String, valueColor: Int): LinearLayout {
        return LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, GlassUiKit.dp(activity, 5f), 0, GlassUiKit.dp(activity, 5f))
            addView(GlassUiKit.label(activity, key, 12f, GlassUiKit.TEXT_SECONDARY).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(GlassUiKit.label(activity, value, 11.5f, valueColor, bold = true))
        }
    }

    private fun showAddProjectDialog(onAdded: () -> Unit) {
        val accent = prefs.accentPreset
        val d = Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCanceledOnTouchOutside(true)
        }
        val root = FrameLayout(activity).apply {
            setBackgroundColor(Color.argb(175, 2, 4, 12))
            setOnClickListener { d.dismiss() }
        }
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.parseColor("#F4101830"), Color.parseColor("#F8070B18"))
            ).apply {
                cornerRadius = GlassUiKit.dpF(activity, 24f)
                setStroke(GlassUiKit.dp(activity, 1.3f).coerceAtLeast(1), GlassUiKit.withAlpha(accent.primaryColor, 145))
            }
            setPadding(GlassUiKit.dp(activity, 18f), GlassUiKit.dp(activity, 18f), GlassUiKit.dp(activity, 18f), GlassUiKit.dp(activity, 18f))
            layoutParams = FrameLayout.LayoutParams(
                (activity.resources.displayMetrics.widthPixels * 0.90f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
            setOnClickListener { }
            isClickable = true
        }
        card.addView(GlassUiKit.label(activity, "Add Project Card", 17f, GlassUiKit.TEXT_PRIMARY, bold = true))
        card.addView(GlassUiKit.label(activity, "Pin a repository to your Liquid Glass Projects hub", 11.5f, GlassUiKit.TEXT_MUTED))
        card.addView(GlassUiKit.spaceV(activity, 12f))

        fun field(hintText: String, number: Boolean = false): EditText = EditText(activity).apply {
            hint = hintText
            setHintTextColor(GlassUiKit.TEXT_MUTED)
            setTextColor(GlassUiKit.TEXT_PRIMARY)
            textSize = 13f
            setSingleLine(true)
            if (number) inputType = InputType.TYPE_CLASS_NUMBER
            background = GlassUiKit.ghostButtonDrawable(activity, 12f)
            setPadding(GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 10f), GlassUiKit.dp(activity, 12f), GlassUiKit.dp(activity, 10f))
        }

        val nameInput = field("Project name (e.g. Nova Weather)")
        val repoInput = field("GitHub repo (owner/repo)")
        val filesInput = field("File count (e.g. 24)", number = true)

        var selectedPlatform = "Android"
        val platformRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        val platformChoices = listOf("Android", "Desktop", "Web")
        val platformViews = mutableListOf<TextView>()
        platformChoices.forEachIndexed { idx, plat ->
            val tv = GlassUiKit.label(activity, plat, 11.5f, GlassUiKit.TEXT_PRIMARY, bold = true).apply {
                gravity = Gravity.CENTER
                setPadding(0, GlassUiKit.dp(activity, 8f), 0, GlassUiKit.dp(activity, 8f))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    selectedPlatform = plat
                    platformViews.forEachIndexed { vIdx, view ->
                        val active = platformChoices[vIdx] == selectedPlatform
                        view.background = if (active) {
                            GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 10f, solid = false)
                        } else {
                            GlassUiKit.ghostButtonDrawable(activity, 10f)
                        }
                    }
                }
            }
            tv.background = if (plat == selectedPlatform) {
                GlassUiKit.glowButtonDrawable(activity, accent, radiusDp = 10f, solid = false)
            } else {
                GlassUiKit.ghostButtonDrawable(activity, 10f)
            }
            platformViews.add(tv)
            platformRow.addView(tv)
            if (idx < platformChoices.lastIndex) platformRow.addView(GlassUiKit.spaceH(activity, 6f))
        }

        card.addView(nameInput)
        card.addView(GlassUiKit.spaceV(activity, 8f))
        card.addView(repoInput)
        card.addView(GlassUiKit.spaceV(activity, 8f))
        card.addView(filesInput)
        card.addView(GlassUiKit.spaceV(activity, 10f))
        card.addView(platformRow)
        card.addView(GlassUiKit.spaceV(activity, 14f))

        val btnRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        btnRow.addView(quickActionButton("Cancel", accent, glowing = false) { d.dismiss() })
        btnRow.addView(GlassUiKit.spaceH(activity, 8f))
        btnRow.addView(quickActionButton("Pin Project", accent, glowing = true) {
            val name = nameInput.text?.toString()?.trim().orEmpty()
            val repo = repoInput.text?.toString()?.trim().orEmpty()
            val count = filesInput.text?.toString()?.toIntOrNull() ?: 24
            if (name.isEmpty() && repo.isEmpty()) {
                Toast.makeText(activity, "Enter a project name or repo", Toast.LENGTH_SHORT).show()
            } else {
                prefs.addCustomProject(name, repo, selectedPlatform, count)
                d.dismiss()
                onAdded()
            }
        })
        card.addView(btnRow)

        root.addView(card)
        d.setContentView(root)
        d.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
        }
        d.show()
    }

    private fun openUrl(url: String) {
        try {
            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        } catch (_: Throwable) {
            Toast.makeText(activity, "Unable to open URL", Toast.LENGTH_SHORT).show()
        }
    }

    private fun copyText(label: String, text: String) {
        val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun readVersionInfo(): Pair<String, Long> {
        return try {
            val info = activity.packageManager.getPackageInfo(activity.packageName, 0)
            val vName = info.versionName ?: "2.0"
            val vCode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                info.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                info.versionCode.toLong()
            }
            vName to vCode
        } catch (_: Throwable) {
            "2.0" to 1L
        }
    }
}
