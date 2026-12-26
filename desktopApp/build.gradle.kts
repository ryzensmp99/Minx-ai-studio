import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.jetbrainsCompose)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    jvmToolchain(17)
}

dependencies {
    implementation(project(":shared"))
    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutines.swing)
}

compose.desktop {
    application {
        mainClass = "com.minxaistudio.app.desktop.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Exe, TargetFormat.Msi, TargetFormat.Deb, TargetFormat.Dmg)
            packageName = "Minx AI Studio"
            packageVersion = "1.0.0"
            description = "Minx AI Studio - Autonomous KMP, Android & Desktop Build IDE"
            vendor = "Minx AI Studio"

            windows {
                menuGroup = "Minx AI Studio"
                upgradeUuid = "8a6f2f9e-5d31-4b2c-9a14-6c4d8e2f109a"
            }
        }
    }
}
