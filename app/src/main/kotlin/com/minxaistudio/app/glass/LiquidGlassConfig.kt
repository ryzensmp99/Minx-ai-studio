package com.minxaistudio.app.glass

import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.LayerDrawable
import android.graphics.drawable.RippleDrawable
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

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
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) || it.label.equals(name, ignoreCase = true) } ?: READY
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
    fun actionsUrl(): String = "https://github.com/$repoFullName/actions"
}

data class DetectedDiagnostics(
    val githubTokenConnected: Boolean,
    val githubTokenLabel: String,
    val geminiKeyCount: Int,
    val detectedRepos: List<String>,
    val scannedPrefsCount: Int
)

class LiquidGlassPrefs(private val context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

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
        get() = prefs.getBoolean(KEY_AMBIENT_OVERLAY, true)
        set(value) = prefs.edit().putBoolean(KEY_AMBIENT_OVERLAY, value).apply()

    var modelFallbackChain: List<String>
        get() {
            val raw = prefs.getString(KEY_MODEL_CHAIN, null)
            if (raw.isNullOrBlank()) return DEFAULT_MODELS
            return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { DEFAULT_MODELS }
        }
        set(value) = prefs.edit().putString(KEY_MODEL_CHAIN, value.joinToString(",")).apply()

    fun loadProjects(diagnostics: DetectedDiagnostics): List<ProjectEntry> {
        val custom = loadCustomProjects()
        val defaults = mutableListOf(buildPrimaryStudioProject())
        val existingRepos = (defaults + custom).map { it.repoFullName.lowercase() }.toMutableSet()

        val discovered = diagnostics.detectedRepos
            .filter { existingRepos.add(it.lowercase()) }
            .take(8)
            .mapIndexed { idx, repo ->
                val shortName = repo.substringAfter("/").replace('-', ' ').replace('_', ' ')
                    .split(" ").filter { it.isNotBlank() }
                    .joinToString(" ") { word -> word.replaceFirstChar { it.uppercaseChar() } }
                    .ifBlank { repo }
                ProjectEntry(
                    id = "discovered_$idx",
                    name = shortName,
                    description = "Synced repository detected from Minx AI Studio workspace storage.",
                    repoFullName = repo,
                    platform = "Android",
                    status = BuildStatus.READY,
                    fileCount = 18 + (idx * 3),
                    branch = "main",
                    updatedAt = "Synced",
                    keyFiles = listOf(
                        "app/build.gradle.kts",
                        "app/src/main/AndroidManifest.xml",
                        "app/src/main/kotlin/MainActivity.kt",
                        ".github/workflows/build.yml"
                    ),
                    screens = buildGenericScreens(shortName, repo)
                )
            }

        return defaults + custom + discovered
    }

    fun addCustomProject(name: String, repo: String, platform: String, fileCount: Int): ProjectEntry {
        val cleanRepo = repo.trim().removePrefix("https://github.com/").removeSuffix("/")
            .ifBlank { "ryzensmp99/${name.trim().replace(" ", "-")}" }
        val entry = ProjectEntry(
            id = "custom_${System.currentTimeMillis()}",
            name = name.trim().ifBlank { cleanRepo.substringAfter("/") },
            description = "Pinned project in your Liquid Glass workspace with quick actions and UI preview.",
            repoFullName = cleanRepo,
            platform = platform,
            status = BuildStatus.READY,
            fileCount = fileCount.coerceAtLeast(1),
            branch = "main",
            updatedAt = "Just now",
            keyFiles = when (platform.lowercase()) {
                "desktop" -> listOf(
                    "build.gradle.kts",
                    "desktop/src/main/kotlin/Main.kt",
                    "shared/src/commonMain/kotlin/App.kt",
                    ".github/workflows/build-all.yml"
                )
                "web" -> listOf(
                    "index.html",
                    "src/App.tsx",
                    "src/styles/glass.css",
                    "package.json"
                )
                else -> listOf(
                    "app/build.gradle.kts",
                    "app/src/main/AndroidManifest.xml",
                    "app/src/main/kotlin/MainActivity.kt",
                    ".github/workflows/build.yml"
                )
            },
            screens = buildGenericScreens(name.trim().ifBlank { cleanRepo }, cleanRepo)
        )
        val list = loadCustomProjects().toMutableList()
        list.add(0, entry)
        saveCustomProjects(list)
        return entry
    }

    fun removeCustomProject(id: String) {
        val list = loadCustomProjects().filterNot { it.id == id }
        saveCustomProjects(list)
    }

    private fun loadCustomProjects(): List<ProjectEntry> {
        val raw = prefs.getString(KEY_CUSTOM_PROJECTS, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val name = obj.optString("name", "Project")
                    val repo = obj.optString("repo", "ryzensmp99/Minx-AI-Studio")
                    val platform = obj.optString("platform", "Android")
                    val files = obj.optInt("fileCount", 16)
                    val status = BuildStatus.fromName(obj.optString("status", "READY"))
                    val keyFilesArr = obj.optJSONArray("keyFiles")
                    val keyFiles = if (keyFilesArr != null) {
                        List(keyFilesArr.length()) { idx -> keyFilesArr.optString(idx) }.filter { it.isNotBlank() }
                    } else {
                        listOf("app/build.gradle.kts", "app/src/main/AndroidManifest.xml")
                    }
                    add(
                        ProjectEntry(
                            id = obj.optString("id", "custom_$i"),
                            name = name,
                            description = obj.optString("description", "Pinned Liquid Glass project."),
                            repoFullName = repo,
                            platform = platform,
                            status = status,
                            fileCount = files,
                            branch = obj.optString("branch", "main"),
                            updatedAt = obj.optString("updatedAt", "Saved"),
                            keyFiles = keyFiles,
                            screens = buildGenericScreens(name, repo)
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun saveCustomProjects(projects: List<ProjectEntry>) {
        val arr = JSONArray()
        projects.forEach { p ->
            val obj = JSONObject()
            obj.put("id", p.id)
            obj.put("name", p.name)
            obj.put("description", p.description)
            obj.put("repo", p.repoFullName)
            obj.put("platform", p.platform)
            obj.put("status", p.status.name)
            obj.put("fileCount", p.fileCount)
            obj.put("branch", p.branch)
            obj.put("updatedAt", p.updatedAt)
            obj.put("keyFiles", JSONArray(p.keyFiles))
            arr.put(obj)
        }
        prefs.edit().putString(KEY_CUSTOM_PROJECTS, arr.toString()).apply()
    }

    fun inspectStorageDiagnostics(): DetectedDiagnostics {
        var githubConnected = false
        var githubHint = "Configure in Studio"
        val geminiKeys = mutableSetOf<String>()
        val repos = linkedSetOf<String>()
        var scanned = 0

        val repoRegex = Regex("^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$")
        val aiZaRegex = Regex("AIza[0-9A-Za-z_\\-]{20,}")
        val ghTokenRegex = Regex("(ghp_|gho_|ghu_|ghs_|github_pat_)[0-9A-Za-z_]{16,}")

        try {
            val prefsDir = File(context.applicationInfo.dataDir, "shared_prefs")
            if (prefsDir.exists() && prefsDir.isDirectory) {
                val files = prefsDir.listFiles { f -> f.isFile && f.name.endsWith(".xml") } ?: emptyArray()
                for (file in files) {
                    val prefName = file.name.removeSuffix(".xml")
                    if (prefName == PREFS_NAME) continue
                    scanned++
                    val otherPrefs = try {
                        context.getSharedPreferences(prefName, Context.MODE_PRIVATE)
                    } catch (_: Throwable) {
                        continue
                    }
                    val entries = try {
                        otherPrefs.all
                    } catch (_: Throwable) {
                        continue
                    }
                    for ((key, rawValue) in entries) {
                        val k = key.lowercase()
                        val v = rawValue?.toString() ?: continue
                        if (v.isBlank()) continue

                        if (!githubConnected && (ghTokenRegex.containsMatchIn(v) ||
                                ((k.contains("github") || k.contains("gh_")) && k.contains("token") && v.length >= 16))
                        ) {
                            githubConnected = true
                            val tail = if (v.length >= 4) v.takeLast(4) else "ok"
                            githubHint = "Connected (••••$tail)"
                        }

                        aiZaRegex.findAll(v).forEach { match ->
                            geminiKeys.add(match.value.takeLast(6))
                        }
                        if (geminiKeys.isEmpty() && k.contains("gemini") && k.contains("key") && v.length >= 20) {
                            geminiKeys.add(v.takeLast(6))
                        }

                        val trimmed = v.trim()
                        if (repoRegex.matches(trimmed) &&
                            !trimmed.startsWith("http") &&
                            !trimmed.contains("//") &&
                            !trimmed.endsWith(".xml") &&
                            !trimmed.endsWith(".kt") &&
                            trimmed.length in 5..80
                        ) {
                            repos.add(trimmed)
                        }
                    }
                }
            }
        } catch (_: Throwable) {
        }

        return DetectedDiagnostics(
            githubTokenConnected = githubConnected,
            githubTokenLabel = githubHint,
            geminiKeyCount = geminiKeys.size,
            detectedRepos = repos.toList(),
            scannedPrefsCount = scanned
        )
    }

    fun buildPrimaryStudioProject(): ProjectEntry = ProjectEntry(
        id = "minx_ai_studio_core",
        name = "Minx AI Studio",
        description = "Liquid Glass AI app studio with GitHub CI/CD builds, multi-model Gemini fallback, and in-app preview.",
        repoFullName = "ryzensmp99/Minx-AI-Studio",
        platform = "Android + Desktop",
        status = BuildStatus.SUCCESS,
        fileCount = 31,
        branch = "main",
        updatedAt = "Active",
        keyFiles = listOf(
            "app/build.gradle.kts",
            "app/src/main/kotlin/com/minxaistudio/app/MainActivity.kt",
            "app/src/main/kotlin/com/minxaistudio/app/glass/LiquidGlassConfig.kt",
            "app/src/main/kotlin/com/minxaistudio/app/glass/AnimatedBackdropView.kt",
            "app/src/main/kotlin/com/minxaistudio/app/glass/InAppPreviewSheet.kt",
            "app/src/main/kotlin/com/minxaistudio/app/glass/StudioGlassOverlay.kt",
            ".github/workflows/build-all.yml",
            ".github/workflows/build.yml"
        ),
        screens = listOf(
            PreviewScreenSpec(
                id = "projects",
                title = "Projects",
                subtitle = "Glassmorphic Repo Hub",
                highlightChip = "Search & Quick Actions",
                cards = listOf(
                    "Minx AI Studio" to "Android + Desktop • 31 files • Success",
                    "Quick Actions" to "Open in Build • Live Logs • GitHub • Preview"
                )
            ),
            PreviewScreenSpec(
                id = "live",
                title = "Live Build",
                subtitle = "CI Pipeline & Logs",
                highlightChip = "Green Check Ready",
                cards = listOf(
                    "GitHub Actions" to "assembleRelease • Signed APK verified",
                    "In-App Preview" to "Glowing Preview UI sheet unlocked"
                )
            ),
            PreviewScreenSpec(
                id = "settings",
                title = "Settings",
                subtitle = "Liquid Glass Customizer",
                highlightChip = "5 Animated Backdrops",
                cards = listOf(
                    "Appearance" to "Accent Color • Snow / Stars / Aurora / Particles",
                    "AI & GitHub" to "Gemini Fallback Chain • Token Status"
                )
            ),
            PreviewScreenSpec(
                id = "preview",
                title = "Preview UI",
                subtitle = "Phone & Desktop Mockup",
                highlightChip = "Interactive Sheet",
                cards = listOf(
                    "Device Frames" to "Switch cleanly between Phone & Desktop views",
                    "File Summary" to "Module breakdown & build status pill"
                )
            )
        )
    )

    private fun buildGenericScreens(name: String, repo: String): List<PreviewScreenSpec> = listOf(
        PreviewScreenSpec(
            id = "home",
            title = "Home",
            subtitle = name,
            highlightChip = repo,
            cards = listOf(
                "Hero Glass Card" to "Primary action CTA & live status header",
                "Quick Summary" to "Recent activity & cloud sync state"
            )
        ),
        PreviewScreenSpec(
            id = "feed",
            title = "Workspace",
            subtitle = "Core Features",
            highlightChip = "Interactive View",
            cards = listOf(
                "Module Cards" to "Organized glass list with search filter",
                "Actions" to "Open, share, and inspect details"
            )
        ),
        PreviewScreenSpec(
            id = "settings",
            title = "Settings",
            subtitle = "Theme & Config",
            highlightChip = "Liquid Glass",
            cards = listOf(
                "Accent & Motion" to "Adaptive colors & smooth transitions",
                "About" to "Version info & diagnostics"
            )
        )
    )

    companion object {
        private const val PREFS_NAME = "minx_liquid_glass_prefs"
        private const val KEY_ACCENT = "accent_preset"
        private const val KEY_BACKDROP = "backdrop_style"
        private const val KEY_INTENSITY = "animation_intensity"
        private const val KEY_AMBIENT_OVERLAY = "ambient_overlay_enabled"
        private const val KEY_MODEL_CHAIN = "gemini_model_chain"
        private const val KEY_CUSTOM_PROJECTS = "custom_projects_json"

        val DEFAULT_MODELS = listOf(
            "gemini-2.5-pro",
            "gemini-2.5-flash",
            "gemini-2.0-flash",
            "gemini-1.5-flash"
        )
    }
}

object GlassUiKit {

    val TEXT_PRIMARY = Color.parseColor("#F8FAFC")
    val TEXT_SECONDARY = Color.parseColor("#B8C4DC")
    val TEXT_MUTED = Color.parseColor("#7B8AA8")
    val SHEET_BG_TOP = Color.parseColor("#E80A1022")
    val SHEET_BG_BOTTOM = Color.parseColor("#F205070F")

    fun dp(context: Context, value: Float): Int =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics).toInt()

    fun dpF(context: Context, value: Float): Float =
        TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, context.resources.displayMetrics)

    fun withAlpha(color: Int, alpha: Int): Int =
        Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))

    fun glassCardDrawable(
        context: Context,
        accent: AccentPreset,
        radiusDp: Float = 20f,
        fillAlpha: Int = 30,
        strokeAlpha: Int = 72,
        highlightAccentBorder: Boolean = false
    ): LayerDrawable {
        val radius = dpF(context, radiusDp)
        val base = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(
                Color.argb(fillAlpha + 14, 255, 255, 255),
                Color.argb(fillAlpha, 18, 28, 56),
                Color.argb(fillAlpha + 8, 9, 13, 28)
            )
        ).apply {
            cornerRadius = radius
            val borderColor = if (highlightAccentBorder) {
                withAlpha(accent.primaryColor, (strokeAlpha + 70).coerceAtMost(210))
            } else {
                Color.argb(strokeAlpha, 210, 228, 255)
            }
            setStroke(dp(context, 1f).coerceAtLeast(1), borderColor)
        }

        val sheen = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(
                Color.argb(38, 255, 255, 255),
                Color.argb(0, 255, 255, 255)
            )
        ).apply {
            cornerRadius = radius
        }

        return LayerDrawable(arrayOf(base, sheen)).apply {
            setLayerInset(1, dp(context, 1f), dp(context, 1f), dp(context, 1f), dp(context, 18f))
        }
    }

    fun glowButtonDrawable(
        context: Context,
        accent: AccentPreset,
        radiusDp: Float = 14f,
        solid: Boolean = true
    ): RippleDrawable {
        val radius = dpF(context, radiusDp)
        val bg = if (solid) {
            GradientDrawable(
                GradientDrawable.Orientation.LR,
                intArrayOf(accent.primaryColor, accent.secondaryColor)
            ).apply {
                cornerRadius = radius
                setStroke(dp(context, 1f).coerceAtLeast(1), Color.argb(120, 255, 255, 255))
            }
        } else {
            GradientDrawable().apply {
                cornerRadius = radius
                setColor(withAlpha(accent.primaryColor, 34))
                setStroke(dp(context, 1f).coerceAtLeast(1), withAlpha(accent.primaryColor, 135))
            }
        }
        val mask = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.WHITE)
        }
        return RippleDrawable(ColorStateList.valueOf(Color.argb(66, 255, 255, 255)), bg, mask)
    }

    fun ghostButtonDrawable(context: Context, radiusDp: Float = 12f): RippleDrawable {
        val radius = dpF(context, radiusDp)
        val bg = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.argb(26, 255, 255, 255))
            setStroke(dp(context, 1f).coerceAtLeast(1), Color.argb(58, 255, 255, 255))
        }
        val mask = GradientDrawable().apply {
            cornerRadius = radius
            setColor(Color.WHITE)
        }
        return RippleDrawable(ColorStateList.valueOf(Color.argb(46, 255, 255, 255)), bg, mask)
    }

    fun pill(context: Context, text: String, textColor: Int, bgColor: Int, borderColor: Int? = null): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(textColor)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 10.5f)
            typeface = Typeface.create("sans-serif-medium", Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(context, 9f), dp(context, 3.5f), dp(context, 9f), dp(context, 3.5f))
            background = GradientDrawable().apply {
                cornerRadius = dpF(context, 999f)
                setColor(bgColor)
                if (borderColor != null) {
                    setStroke(dp(context, 1f).coerceAtLeast(1), borderColor)
                }
            }
            maxLines = 1
        }
    }

    fun label(context: Context, text: String, sizeSp: Float, color: Int, bold: Boolean = false): TextView {
        return TextView(context).apply {
            this.text = text
            setTextColor(color)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
            typeface = if (bold) {
                Typeface.create("sans-serif-medium", Typeface.BOLD)
            } else {
                Typeface.create("sans-serif", Typeface.NORMAL)
            }
        }
    }

    fun spaceH(context: Context, widthDp: Float): View =
        View(context).apply { layoutParams = LinearLayout.LayoutParams(dp(context, widthDp), 1) }

    fun spaceV(context: Context, heightDp: Float): View =
        View(context).apply { layoutParams = LinearLayout.LayoutParams(1, dp(context, heightDp)) }

    fun attachPressFeedback(view: View) {
        view.setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> v.animate().scaleX(0.96f).scaleY(0.96f).setDuration(90).start()
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> v.animate().scaleX(1f).scaleY(1f).setDuration(140).start()
            }
            false
        }
    }

    fun matchWrap(topDp: Float = 0f, bottomDp: Float = 0f): LinearLayout.LayoutParams =
        LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = 0
            bottomMargin = 0
            if (topDp != 0f || bottomDp != 0f) {
                setMargins(0, topDp.toInt(), 0, bottomDp.toInt())
            }
        }
}
