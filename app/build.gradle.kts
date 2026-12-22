plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    namespace = "com.wizlabs.pdfmaster"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.wizlabs.pdfmaster"
        minSdk = 26
        targetSdk = 36
        versionCode = 16
        versionName = "2.2.0"
        // The 12 UI languages (handoff N11); drops the many unused library translations.
        resourceConfigurations += listOf("en", "hi", "es", "pt-rBR", "in", "ar", "ru", "tr", "vi", "fr", "de", "bn")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            // x86_64 so the app also runs on the emulator.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86_64") }
        }
        release {
            // Real phones only; Play delivers just the one each device needs from the AAB.
            ndk { abiFilters += listOf("arm64-v8a", "armeabi-v7a"); debugSymbolLevel = "FULL" }  // symbols for Play crash reports
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val ks = System.getenv("KEYSTORE_FILE")
            signingConfig = if (!ks.isNullOrBlank()) {
                signingConfigs.create("release") {
                    storeFile = file(ks)
                    storePassword = System.getenv("KEYSTORE_PASSWORD")
                    keyAlias = System.getenv("KEY_ALIAS")
                    keyPassword = System.getenv("KEY_PASSWORD")
                }
            } else {
                // Local test builds only. CI refuses to build without the real keystore secrets.
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions { jvmTarget = "17" }
    buildFeatures { compose = true; buildConfig = true }
    androidResources { generateLocaleConfig = true }

    packaging {
        resources {
            excludes += setOf(
                "META-INF/DEPENDENCIES", "META-INF/LICENSE*", "META-INF/NOTICE*",
                // Post-quantum crypto tables from BouncyCastle; PDFBox never uses them.
                "org/bouncycastle/pqc/**", "org/bouncycastle/x509/**"
            )
        }
        // Compress native libraries: much smaller download for directly shared APKs.
        jniLibs { useLegacyPackaging = false }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.02.00")
    implementation(composeBom)
    // Installs bundled baseline profiles on sideloaded installs too: faster start, smoother first scrolls.
    implementation("androidx.profileinstaller:profileinstaller:1.4.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.foundation:foundation")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.fragment:fragment:1.8.6")
    implementation("androidx.exifinterface:exifinterface:1.4.0")

    val camerax = "1.4.2"
    implementation("androidx.camera:camera-core:$camerax")
    implementation("androidx.camera:camera-camera2:$camerax")
    implementation("androidx.camera:camera-lifecycle:$camerax")
    implementation("androidx.camera:camera-view:$camerax")

    // Edge detection, perspective correction and scan filters, all on-device.
    implementation("org.opencv:opencv:4.12.0")
    // Writing PDFs (with an invisible OCR text layer) and reading text for search.
    implementation("com.tom-roush:pdfbox-android:2.0.27.0")
    // Latin text recognition from Google Play services (model downloaded once by Play, not bundled: smaller download).
    implementation("com.google.android.gms:play-services-mlkit-text-recognition:19.0.1")

    // Provided by Google Play services on the phone (nothing is bundled, the app itself stays offline):
    // the document scanner, text recognition for more scripts, and QR / barcode reading.
    implementation("com.google.android.gms:play-services-mlkit-document-scanner:16.0.0")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-devanagari:16.0.2")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-chinese:16.0.2")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-japanese:16.0.2")
    implementation("com.google.android.gms:play-services-mlkit-text-recognition-korean:16.0.2")
    implementation("com.google.android.gms:play-services-mlkit-barcode-scanning:18.3.1")
    // ModuleInstallClient: asks Play services whether those components are on the phone.
    implementation("com.google.android.gms:play-services-base:18.5.0")

    // Asks the Play Store app (over IPC, no network permission) whether a newer version exists.
    implementation("com.google.android.play:app-update-ktx:2.1.0")
    // In-App Review (Java artifact, used by com.wizlabs.update.WizReview; Play shows its own sheet).
    implementation("com.google.android.play:review:2.0.2")

    testImplementation("junit:junit:4.13.2")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}
