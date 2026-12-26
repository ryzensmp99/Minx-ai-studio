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
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.Window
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
            cornerRadius = GlassUiKit.dpF(activity, 20f)
            setStroke(
                GlassUiKit.dp(activity, 1.2f).coerceAtLeast(1),
                GlassUiKit.withAlpha(accent.primaryColor, 120)
            )
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun buildFloatingDock(): LinearLayout {
        val dock = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            elevation = GlassUiKit.dpF(activity, 10f)
            setPadding(
                GlassUiKit.dp(activity, 7f),
                GlassUiKit.dp(activity, 8f),
                GlassUiKit.dp(activity, 7f),
                GlassUiKit.dp(activity, 8f)
            )
        }
        styleFloatingDock(dock)

        val items = listOf(
            Triple("P", StudioTab.PROJECTS, "Projects"),
            Triple("L", StudioTab.LIVE, "Live Preview"),
            Triple("S", StudioTab.SETTINGS, "Glass Settings")
        )

        val touchSlop = ViewConfiguration.get(activity).scaledTouchSlop
        var startRawX = 0f
        var startRawY = 0f
        var startTx = 0f
        var startTy = 0f
        var dragging = false

        items.forEachIndexed { index, (glyph, tab, _) ->
            val btn = GlassUiKit.text(activity, glyph, sizeSp = 12f, color = Color.WHITE, bold = true).apply {
                gravity = Gravity.CENTER
                background = GlassUiKit.pill(
                    activity,
                    Color.argb(38, 255, 255, 255),
                    GlassUiKit.withAlpha(prefs.accentPreset.primaryColor, 95)
                )
                layoutParams = LinearLayout.LayoutParams(
                    GlassUiKit.dp(activity, 34f),
                    GlassUiKit.dp(activity, 34f)
                ).apply {
                    if (index > 0) topMargin = GlassUiKit.dp(activity, 6f)
                }
                setOnClickListener { openStudioSheet(tab) }
            }
            dock.addView(btn)
        }

        dock.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    startRawX = event.rawX
                    startRawY = event.rawY
                    startTx = v.translationX
                    startTy = v.translationY
                    dragging = false
                    false
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - startRawX
                    val dy = event.rawY - startRawY
                    if (dragging || abs(dx) > touchSlop || abs(dy) > touchSlop) {
                        dragging = true
                        v.translationX = startTx + dx
                        v.translationY = startTy + dy
                        true
                    } else {
                        false
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> dragging
                else -> false
            }
        }
        return dock
    }

    private fun openStudioSheet(initialTab: StudioTab = activeTab) {
        activeTab = initialTab
        sheetDialog?.dismiss()

        val accent = prefs.accentPreset
        val d = Dialog(activity, android.R.style.Theme_Translucent_NoTitleBar).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setCancelable(true)
            setCanceledOnTouchOutside(true)
        }
        sheetDialog = d

        val root = FrameLayout(activity).apply {
            setBackgroundColor(Color.argb(175, 2, 4, 12))
            setOnClickListener { d.dismiss() }
        }

        val sheetBg = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.parseColor("#F00A1024"),
                Color.parseColor("#F7050812")
            )
        ).apply {
            val r = GlassUiKit.dpF(activity, 26f)
            cornerRadii = floatArrayOf(r, r, r, r, 0f, 0f, 0f, 0f)
            setStroke(
                GlassUiKit.dp(activity, 1.2f).coerceAtLeast(1),
                GlassUiKit.withAlpha(accent.primaryColor, 115)
            )
        }

        val backdrop = AnimatedBackdropView(activity, isAmbientOverlay = true).apply {
            configure(accent, prefs.backdropStyle, prefs.animationIntensity)
        }

        val sheetHost = FrameLayout(activity).apply {
            background = sheetBg
            clipChildren = true
            clipToOutline = true
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                (activity.resources.displayMetrics.heightPixels * 0.86f).toInt(),
                Gravity.BOTTOM
            )
            setOnClickListener { }
            isClickable = true
            translationY = GlassUiKit.dpF(activity, 340f)
            alpha = 0f
        }
        sheetHost.addView(
            backdrop,
            FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

        val container = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        sheetHost.addView(container)

        val handleRow = LinearLayout(activity).apply {
            gravity = Gravity.CENTER
            setPadding(0, GlassUiKit.dp(activity, 10f), 0, GlassUiKit.dp(activity, 6f))
        }
        handleRow.addView(View(activity).apply {
            background = GlassUiKit.pill(activity, Color.argb(95, 255, 255, 255), Color.TRANSPARENT)
            layoutParams = LinearLayout.LayoutParams(
                GlassUiKit.dp(activity, 44f),
                GlassUiKit.dp(activity, 4f)
            )
        })
        container.addView(handleRow)

        val header = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(
                GlassUiKit.dp(activity, 18f),
                GlassUiKit.dp(activity, 4f),
                GlassUiKit.dp(activity, 18f),
                GlassUiKit.dp(activity, 10f)
            )
        }
        header.addView(
            GlassUiKit.text(activity, "Minx Studio Glass", sizeSp = 19f, color = Color.WHITE, bold = true).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        )
        header.addView(
            GlassUiKit.text(activity, "Close", sizeSp = 12f, color = Color.WHITE, bold = true).apply {
                background = GlassUiKit.pill(
                    activity,
                    Color.argb(44, 255, 255, 255),
                    Color.argb(72, 255, 255, 255)
                )
                setPadding(
                    GlassUiKit.dp(activity, 14f),
                    GlassUiKit.dp(activity, 7f),
                    GlassUiKit.dp(activity, 14f),
                    GlassUiKit.dp(activity, 7f)
                )
                setOnClickListener { d.dismiss() }
            }
        )
        container.addView(header)

        val tabBar = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(
                GlassUiKit.dp(activity, 16f),
                0,
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 12f)
            )
        }
        val bodyHolder = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(
                GlassUiKit.dp(activity, 16f),
                0,
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 20f)
            )
        }

        lateinit var renderContent: () -> Unit

        fun renderTabs() {
            tabBar.removeAllViews()
            val currentAccent = prefs.accentPreset
            StudioTab.entries.forEachIndexed { idx, tab ->
                val selected = tab == activeTab
                val chip = GlassUiKit.text(
                    activity,
                    tab.title,
                    sizeSp = 12.5f,
                    color = if (selected) Color.parseColor("#040812") else Color.WHITE,
                    bold = true
                ).apply {
                    gravity = Gravity.CENTER
                    background = if (selected) {
                        GlassUiKit.accentGradient(activity, currentAccent, radiusDp = 12f)
                    } else {
                        GlassUiKit.pill(
                            activity,
                            Color.argb(34, 255, 255, 255),
                            Color.argb(62, 255, 255, 255),
                            radiusDp = 12f
                        )
                    }
                    setPadding(0, GlassUiKit.dp(activity, 9f), 0, GlassUiKit.dp(activity, 9f))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        if (idx > 0) leftMargin = GlassUiKit.dp(activity, 8f)
                    }
                    setOnClickListener {
                        activeTab = tab
                        renderTabs()
                        renderContent()
                    }
                }
                tabBar.addView(chip)
            }
        }

        renderContent = {
            bodyHolder.removeAllViews()
            backdrop.configure(prefs.accentPreset, prefs.backdropStyle, prefs.animationIntensity)
            when (activeTab) {
                StudioTab.PROJECTS -> renderProjectsTab(bodyHolder, ::openProjectPreview)
                StudioTab.LIVE -> renderLiveTab(bodyHolder, ::openProjectPreview)
                StudioTab.SETTINGS -> renderSettingsTab(bodyHolder) {
                    refresh()
                    renderTabs()
                    renderContent()
                }
            }
        }

        renderTabs()
        renderContent()

        container.addView(tabBar)
        container.addView(
            ScrollView(activity).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    0,
                    1f
                )
                addView(bodyHolder)
            }
        )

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
            .setDuration(250L)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }

    private fun openProjectPreview(project: ProjectEntry) {
        InAppPreviewSheet(activity, project, prefs).show()
    }

    private fun renderProjectsTab(
        container: LinearLayout,
        onPreview: (ProjectEntry) -> Unit
    ) {
        val accent = prefs.accentPreset
        val listContainer = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
        }

        val searchInput = EditText(activity).apply {
            hint = "Search projects..."
            setHintTextColor(Color.argb(135, 210, 224, 255))
            setTextColor(Color.WHITE)
            textSize = 13.5f
            inputType = InputType.TYPE_CLASS_TEXT
            setText(searchQuery)
            background = GlassUiKit.pill(
                activity,
                Color.argb(38, 255, 255, 255),
                GlassUiKit.withAlpha(accent.primaryColor, 90),
                radiusDp = 12f
            )
            setPadding(
                GlassUiKit.dp(activity, 14f),
                GlassUiKit.dp(activity, 10f),
                GlassUiKit.dp(activity, 14f),
                GlassUiKit.dp(activity, 10f)
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = GlassUiKit.dp(activity, 10f) }
        }
        container.addView(searchInput)

        val platforms = listOf("All", "Android", "Multiplatform", "Web")
        val filterScroll = HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 0, 0, GlassUiKit.dp(activity, 12f))
        }
        val filterRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }

        fun populateList() {
            listContainer.removeAllViews()
            val filtered = prefs.loadProjects().filter { p ->
                val matchesPlatform = selectedPlatformFilter == "All" ||
                    p.platform.equals(selectedPlatformFilter, ignoreCase = true)
                val matchesQuery = searchQuery.isBlank() ||
                    p.name.contains(searchQuery, ignoreCase = true) ||
                    p.description.contains(searchQuery, ignoreCase = true)
                matchesPlatform && matchesQuery
            }
            if (filtered.isEmpty()) {
                listContainer.addView(
                    GlassUiKit.text(
                        activity,
                        "No projects match your filter.",
                        sizeSp = 13f,
                        color = Color.argb(170, 210, 224, 255)
                    ).apply { setPadding(0, GlassUiKit.dp(activity, 16f), 0, 0) }
                )
                return
            }
            filtered.forEach { project ->
                listContainer.addView(buildProjectCard(project, onPreview))
            }
        }

        fun renderFilters() {
            filterRow.removeAllViews()
            platforms.forEach { platform ->
                val selected = platform == selectedPlatformFilter
                val chip = GlassUiKit.chip(
                    activity,
                    platform,
                    if (selected) Color.parseColor("#040812") else Color.WHITE,
                    if (selected) accent.primaryColor else Color.argb(34, 255, 255, 255),
                    if (selected) accent.primaryColor else Color.argb(66, 255, 255, 255)
                ).apply {
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { rightMargin = GlassUiKit.dp(activity, 8f) }
                    setOnClickListener {
                        selectedPlatformFilter = platform
                        renderFilters()
                        populateList()
                    }
                }
                filterRow.addView(chip)
            }
        }

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s?.toString().orEmpty()
                populateList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        filterScroll.addView(filterRow)
        container.addView(filterScroll)
        container.addView(listContainer)
        renderFilters()
        populateList()
    }

    private fun buildProjectCard(
        project: ProjectEntry,
        onPreview: (ProjectEntry) -> Unit
    ): View {
        val accent = prefs.accentPreset
        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCard(activity, radiusDp = 16f)
            setPadding(
                GlassUiKit.dp(activity, 14f),
                GlassUiKit.dp(activity, 14f),
                GlassUiKit.dp(activity, 14f),
                GlassUiKit.dp(activity, 14f)
            )
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = GlassUiKit.dp(activity, 12f) }
        }

        val topRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        topRow.addView(
            GlassUiKit.text(activity, project.name, sizeSp = 15.5f, color = Color.WHITE, bold = true).apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            }
        )
        topRow.addView(
            GlassUiKit.chip(activity, project.status.label, project.status.color, project.status.bgColor)
        )
        card.addView(topRow)

        card.addView(
            GlassUiKit.text(
                activity,
                project.description,
                sizeSp = 12.5f,
                color = Color.argb(190, 214, 226, 255)
            ).apply {
                setPadding(0, GlassUiKit.dp(activity, 6f), 0, GlassUiKit.dp(activity, 10f))
            }
        )

        val meta = GlassUiKit.text(
            activity,
            "${project.platform}  |  ${project.branch}  |  ${project.fileCount} files  |  ${project.updatedAt}",
            sizeSp = 11f,
            color = Color.argb(165, 196, 214, 248)
        )
        card.addView(meta)

        val actions = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = GlassUiKit.dp(activity, 12f) }
        }
        actions.addView(
            GlassUiKit.actionButton(activity, "Preview", accent, primary = true) {
                onPreview(project)
            }.apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    rightMargin = GlassUiKit.dp(activity, 8f)
                }
            }
        )
        actions.addView(
            GlassUiKit.actionButton(activity, "Copy URL", accent, primary = false) {
                val cm = activity.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("Repo URL", project.githubUrl()))
                Toast.makeText(activity, "Copied ${project.repoFullName}", Toast.LENGTH_SHORT).show()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    rightMargin = GlassUiKit.dp(activity, 8f)
                }
            }
        )
        actions.addView(
            GlassUiKit.actionButton(activity, "GitHub", accent, primary = false) {
                runCatching {
                    activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(project.githubUrl())))
                }.onFailure {
                    Toast.makeText(activity, "No browser available", Toast.LENGTH_SHORT).show()
                }
            }
        )
        card.addView(actions)
        return card
    }

    private fun renderLiveTab(
        container: LinearLayout,
        onPreview: (ProjectEntry) -> Unit
    ) {
        val accent = prefs.accentPreset
        val projects = prefs.loadProjects()
        val primary = projects.firstOrNull()
        if (primary == null) {
            container.addView(
                GlassUiKit.text(activity, "No active preview available.", sizeSp = 13.5f, color = Color.WHITE)
            )
            return
        }

        val card = LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            background = GlassUiKit.glassCard(
                activity,
                radiusDp = 18f,
                strokeColor = GlassUiKit.withAlpha(accent.primaryColor, 110)
            )
            setPadding(
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 16f),
                GlassUiKit.dp(activity, 16f)
            )
        }
        card.addView(GlassUiKit.text(activity, "Live Glass Preview", sizeSp = 16f, color = Color.WHITE, bold = true))
        card.addView(
            GlassUiKit.text(
                activity,
                "Inspect ${primary.name} in an interactive mobile or desktop glass frame.",
                sizeSp = 12.5f,
                color = Color.argb(190, 214, 226, 255)
            ).apply { setPadding(0, GlassUiKit.dp(activity, 6f), 0, GlassUiKit.dp(activity, 14f)) }
        )
        card.addView(
            GlassUiKit.actionButton(activity, "Open ${primary.name}", accent, primary = true) {
                onPreview(primary)
            }
        )
        container.addView(card)
    }

    private fun renderSettingsTab(container: LinearLayout, onChanged: () -> Unit) {
        val accent = prefs.accentPreset

        container.addView(
            GlassUiKit.text(activity, "Accent Preset", sizeSp = 13.5f, color = Color.WHITE, bold = true).apply {
                setPadding(0, 0, 0, GlassUiKit.dp(activity, 8f))
            }
        )
        val accentScroll = HorizontalScrollView(activity).apply {
            isHorizontalScrollBarEnabled = false
            setPadding(0, 0, 0, GlassUiKit.dp(activity, 16f))
        }
        val accentRow = LinearLayout(activity).apply { orientation = LinearLayout.HORIZONTAL }
        AccentPreset.entries.forEach { preset ->
            val selected = preset == accent
            val chip = GlassUiKit.chip(
                activity,
                preset.label,
                if (selected) Color.parseColor("#040812") else Color.WHITE,
                if (selected) preset.primaryColor else GlassUiKit.withAlpha(preset.primaryColor, 34),
                preset.primaryColor
            ).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = GlassUiKit.dp(activity, 8f) }
                setOnClickListener {
                    prefs.accentPreset = preset
                    onChanged()
                }
            }
            accentRow.addView(chip)
        }
        accentScroll.addView(accentRow)
        container.addView(accentScroll)

        container.addView(
            GlassUiKit.text(activity, "Backdrop Style", sizeSp = 13.5f, color = Color.WHITE, bold = true).apply {
                setPadding(0, 0, 0, GlassUiKit.dp(activity, 8f))
            }
        )
        BackdropStyle.entries.forEach { style ->
            val selected = style == prefs.backdropStyle
            val row = LinearLayout(activity).apply {
                orientation = LinearLayout.VERTICAL
                background = if (selected) {
                    GlassUiKit.glassCard(
                        activity,
                        radiusDp = 14f,
                        strokeColor = accent.primaryColor,
                        topColor = GlassUiKit.withAlpha(accent.primaryColor, 48),
                        bottomColor = Color.argb(215, 10, 16, 34)
                    )
                } else {
                    GlassUiKit.glassCard(activity, radiusDp = 14f)
                }
                setPadding(
                    GlassUiKit.dp(activity, 14f),
                    GlassUiKit.dp(activity, 10f),
                    GlassUiKit.dp(activity, 14f),
                    GlassUiKit.dp(activity, 10f)
                )
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = GlassUiKit.dp(activity, 8f) }
                setOnClickListener {
                    prefs.backdropStyle = style
                    onChanged()
                }
            }
            row.addView(
                GlassUiKit.text(activity, "${style.symbol}  ${style.label}", sizeSp = 13.5f, color = Color.WHITE, bold = true)
            )
            row.addView(
                GlassUiKit.text(activity, style.subtitle, sizeSp = 11.5f, color = Color.argb(180, 210, 224, 255)).apply {
                    setPadding(0, GlassUiKit.dp(activity, 3f), 0, 0)
                }
            )
            container.addView(row)
        }

        container.addView(
            GlassUiKit.text(activity, "Animation Intensity", sizeSp = 13.5f, color = Color.WHITE, bold = true).apply {
                setPadding(0, GlassUiKit.dp(activity, 10f), 0, GlassUiKit.dp(activity, 8f))
            }
        )
        val intensityRow = LinearLayout(activity).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, 0, 0, GlassUiKit.dp(activity, 16f))
        }
        AnimationIntensity.entries.forEachIndexed { idx, level ->
            val selected = level == prefs.animationIntensity
            val btn = GlassUiKit.text(
                activity,
                level.label,
                sizeSp = 12f,
                color = if (selected) Color.parseColor("#040812") else Color.WHITE,
                bold = true
            ).apply {
                gravity = Gravity.CENTER
                background = if (selected) {
                    GlassUiKit.accentGradient(activity, accent, radiusDp = 12f)
                } else {
                    GlassUiKit.pill(activity, Color.argb(34, 255, 255, 255), Color.argb(66, 255, 255, 255), radiusDp = 12f)
                }
                setPadding(0, GlassUiKit.dp(activity, 9f), 0, GlassUiKit.dp(activity, 9f))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) leftMargin = GlassUiKit.dp(activity, 8f)
                }
                setOnClickListener {
                    prefs.animationIntensity = level
                    onChanged()
                }
            }
            intensityRow.addView(btn)
        }
        container.addView(intensityRow)

        val toggleLabel = if (prefs.ambientOverlayEnabled) "Disable Ambient Overlay" else "Enable Ambient Overlay"
        container.addView(
            GlassUiKit.actionButton(activity, toggleLabel, accent, primary = true) {
                prefs.ambientOverlayEnabled = !prefs.ambientOverlayEnabled
                onChanged()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = GlassUiKit.dp(activity, 10f) }
            }
        )
        container.addView(
            GlassUiKit.actionButton(activity, "Reset Glass Defaults", accent, primary = false) {
                prefs.resetDefaults()
                onChanged()
            }.apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        )
    }
}
