plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

// Versionsnummer kommt aus GitHub Actions (-PversionCode=...). Lokal: 1.
val ciVersionCode = (project.findProperty("versionCode") as String?)?.toIntOrNull() ?: 1
val ciVersionName = (project.findProperty("versionName") as String?) ?: "0.0.$ciVersionCode-lokal"

android {
    namespace = "ch.privat.budget"
    // Neue Compose-Bibliotheken verlangen Android 37.1 zum Kompilieren (ändert nichts am Verhalten der App, das steuert targetSdk)
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        // NIE ÄNDERN: sonst lässt sich die App nicht mehr über die alte Version installieren.
        applicationId = "ch.privat.budget"
        minSdk = 26
        targetSdk = 35
        versionCode = ciVersionCode
        versionName = ciVersionName
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            val ksPath = System.getenv("KEYSTORE_PATH")
            if (!ksPath.isNullOrBlank()) {
                storeFile = file(ksPath)
                storePassword = System.getenv("KEYSTORE_PASSWORD")
                keyAlias = System.getenv("KEY_ALIAS")
                keyPassword = System.getenv("KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            if (!System.getenv("KEYSTORE_PATH").isNullOrBlank()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp {
    // Datenbank-Schema wird versioniert, damit Migrationen geprüft werden können.
    arg("room.schemaLocation", "$projectDir/schemas")
}

// Robolectric (Migrationstest) lädt sein Android-Paket sonst erst während des Tests aus dem Internet,
// ohne Wiederholung und ohne Cache. Darum lädt Gradle es vorher (mit Cache) und der Test läuft offline.
// Version muss zu Robolectric passen (DefaultSdkProvider: SDK 35 = 15-robolectric-14663667-2, gleich wie targetSdk, PREINSTRUMENTED_VERSION 7).
val robolectricSdk: Configuration = configurations.create("robolectricSdk")
val robolectricDir = layout.buildDirectory.dir("robolectric-jars").get().asFile
val prepareRobolectric = tasks.register<Copy>("prepareRobolectric") {
    from(robolectricSdk)
    into(robolectricDir)
    doLast { println("Robolectric-Pakete: " + robolectricDir.listFiles()?.joinToString { it.name }) }
}
tasks.withType<Test>().configureEach {
    setForkEvery(1); maxParallelForks = 4; maxHeapSize = "2500m"; ignoreFailures = true
    dependsOn(prepareRobolectric)
    systemProperty("robolectric.offline", "true")
    systemProperty("robolectric.dependency.dir", robolectricDir.absolutePath)
    testLogging {
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
        events("failed")
    }
}

dependencies {
    robolectricSdk("org.robolectric:android-all-instrumented:15-robolectric-14663667-2-i7")
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.fragment)
    implementation(libs.androidx.work.runtime.ktx)
    ksp(libs.androidx.room.compiler)
    debugImplementation(libs.androidx.ui.tooling)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.androidx.work.testing)
    // Ganze Abläufe in der echten App testen (F21), läuft mit Robolectric ohne Handy
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.test.manifest)
}

// Room schreibt das Schema (app/schemas) aus beiden KSP-Läufen. Parallel liest der eine eine halb geschriebene Datei
// (so geschehen bei DB-Version 11: «Expected colon, but had EOF»). Darum nacheinander.
tasks.matching { it.name == "kspReleaseKotlin" }.configureEach { mustRunAfter("kspDebugKotlin") }
