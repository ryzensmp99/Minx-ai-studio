import org.gradle.api.file.FileTreeElement
import org.gradle.api.specs.Spec
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidLibrary)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_17)
        }
    }

    sourceSets {
        val commonMain by getting {
            kotlin.exclude(Spec<FileTreeElement> { element ->
                val file = element.file
                file.isFile &&
                    file.extension == "kt" &&
                    file.name != "MinxThemePreset.kt" &&
                    file.path.replace('\\', '/').contains("/com/minxaistudio/app/") &&
                    file.readText().let { src ->
                        Regex("""package\s+com\.minxaistudio\.app\.theme\b""").containsMatchIn(src) &&
                            (Regex("""enum\s+class\s+MinxThemePreset\b""").containsMatchIn(src) ||
                                Regex("""fun\s+MinxStudioTheme\s*\(""").containsMatchIn(src) ||
                                Regex("""object\s+MinxNeonTheme\b""").containsMatchIn(src) ||
                                Regex("""data\s+class\s+NeonPalette\b""").containsMatchIn(src) ||
                                Regex("""val\s+LocalNeonPalette\b""").containsMatchIn(src))
                    }
            })
            dependencies {
                implementation(compose.runtime)
                implementation(compose.foundation)
                implementation(compose.material3)
                implementation(compose.ui)
                implementation(compose.animation)
                implementation(compose.materialIconsExtended)
                implementation(libs.kotlinx.coroutines.core)
            }
        }

        val androidMain by getting {
            dependencies {
                implementation(libs.androidx.core.ktx)
                implementation(libs.androidx.activity.compose)
            }
        }

        val desktopMain by getting {
            dependencies {
                implementation(compose.desktop.currentOs)
                implementation(libs.kotlinx.coroutines.swing)
            }
        }
    }
}

android {
    namespace = "com.minxaistudio.app.shared"
    compileSdk = 35

    defaultConfig {
        minSdk = 26
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
