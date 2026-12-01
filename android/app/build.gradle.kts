// FitTrack Android : coquille WebView autour de l'app web (dossier racine du dépôt)
// Créé par : Omar Pérez | 2026-12-01 22:20
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val appVersionCode = providers.gradleProperty("appVersionCode").orNull?.toIntOrNull() ?: 1
val appVersionName = providers.gradleProperty("appVersionName").orNull ?: "1.1.0"
val webDir = layout.buildDirectory.dir("web")

// Copie index.html, manifest et icônes de la racine du dépôt dans les assets (une seule source pour web et APK)
val copyWeb by tasks.registering(Copy::class) {
    from(rootProject.projectDir.parentFile) {
        include("index.html", "manifest.json", "icon-192.png", "icon-512.png")
    }
    into(webDir.map { it.dir("www") })
}

android {
    namespace = "com.omarrpa.fittrack"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.omarrpa.fittrack"
        minSdk = 26
        targetSdk = 34
        versionCode = appVersionCode
        versionName = appVersionName
    }

    signingConfigs {
        getByName("debug") {
            storeFile = file("debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    sourceSets["main"].assets.srcDir(webDir)

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

tasks.named("preBuild") { dependsOn(copyWeb) }

dependencies {
    implementation("androidx.webkit:webkit:1.11.0")
}
