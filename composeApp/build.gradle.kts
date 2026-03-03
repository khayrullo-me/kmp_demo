import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.kotlinMultiplatform)
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

kotlin {
    androidTarget {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_11)
        }
    }

    listOf(
        iosArm64(),
        iosSimulatorArm64()
    ).forEach { iosTarget ->
        iosTarget.binaries.framework {
            baseName = "ComposeApp"
            isStatic = true
            // Koin iOS ga export qilinadi
            export(libs.koin.core)
        }
    }

    sourceSets {

        // ══════════════════════════════════════════════════════════════════════
        // commonMain — Android + iOS uchun umumiy kod
        // ══════════════════════════════════════════════════════════════════════
        commonMain.dependencies {
            // Compose UI
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.material3)
            implementation(compose.ui)
            implementation(compose.components.resources)
            implementation(compose.components.uiToolingPreview)
            // Material Icons Extended (CheckCircle, Fingerprint va h.k.)
            implementation(libs.compose.material.icons)

            // Lifecycle
            implementation(libs.lifecycle.viewmodel.compose)
            implementation(libs.lifecycle.runtime.compose)

            // Koin — api() bilan iOS ga ham ko'rinadi
            api(libs.koin.core)
            implementation(libs.koin.core.coroutines)
            implementation(libs.koin.compose)             // koinInject(), koinViewModel()
            implementation(libs.koin.compose.viewmodel)   // viewModel() KMP uchun

            // Coroutines
            implementation(libs.coroutines.core)
        }

        // ══════════════════════════════════════════════════════════════════════
        // androidMain — faqat Android uchun
        // ══════════════════════════════════════════════════════════════════════
        androidMain.dependencies {
            // Compose
            implementation(libs.compose.ui.tooling.preview)
            implementation(libs.androidx.activity.compose)

            // Navigation
            implementation(libs.androidx.navigation.compose)
            implementation(libs.androidx.navigation.runtime)

            // Biometric (Android only — expect/actual uchun)
            implementation(libs.androidx.biometric)
            implementation(libs.androidx.fragment.ktx)   // FragmentActivity uchun

            // Koin Android
            implementation(libs.koin.android)
            implementation(libs.koin.android.compat)

            // Coroutines
            implementation(libs.coroutines.android)
        }

        // ══════════════════════════════════════════════════════════════════════
        // iosMain — faqat iOS uchun
        // (koin-core commonMain orqali yetib keladi, qo'shimcha shart emas)
        // ══════════════════════════════════════════════════════════════════════

        commonTest.dependencies {
            implementation(libs.kotlin.test)
        }
    }
}

android {
    namespace   = "uz.mrkhayrullo.demo"
    compileSdk  = libs.versions.android.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "uz.mrkhayrullo.demo"
        minSdk        = libs.versions.android.minSdk.get().toInt()
        targetSdk     = libs.versions.android.targetSdk.get().toInt()
        versionCode   = 1
        versionName   = "1.0"
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    // Android Studio Preview uchun
    debugImplementation(libs.compose.ui.tooling)
}