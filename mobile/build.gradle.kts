import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Telefon/tablet uygulaması. TV uygulamasıyla tüm grafiği ve rota gövdesini
// :app-common üzerinden paylaşır; :app modülüne bağımlılığı yoktur.
//
// Yan yükleme için release imzası: keystore.properties varsa kullanılır,
// yoksa release derlemesi imzasız kalır (ör. CI'da yalnızca derleme).
// :app ile aynı anahtar kullanılır.
val keystoreProperties = Properties().apply {
    val file = rootProject.file("keystore.properties")
    if (file.exists()) {
        file.inputStream().use { load(it) }
    }
}
val hasReleaseSigning = keystoreProperties.getProperty("storeFile").isNullOrBlank().not()

android {
    namespace = "com.zemberek.player"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.zemberek.player"
        minSdk = 23
        // Play 31.08.2026'dan sonra yeni uygulamalarda Android 16 (API 36) istiyor;
        // 35 ile yapılan gönderim reddedilir. TV (`:app`) Play'e çıkmadığı için 35'te
        // kalıyor — orada eşik API 34.
        targetSdk = 36
        versionCode = 3
        versionName = "0.2.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    // Tek kod tabanı, iki dağıtım kanalı (tasarım §5):
    //  - `play`:   Google Play AAB'si. Play Billing + Pro kapıları.
    //  - `github`: deposundan yayımladığımız APK. Kendi kendine güncelleme,
    //    Pro kapısı yok (ücretsizdir), Billing bağımlılığı derlenmez.
    // Uygulama kimliği her ikisinde aynıdır; kullanıcı hangi kanaldan kurduysa
    // oradan günceller.
    flavorDimensions += "store"
    productFlavors {
        create("play") {
            dimension = "store"
        }
        create("github") {
            dimension = "store"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":app-common"))
    // NavHost her özellik ekranını doğrudan bağlar (TV'deki NovaNavHost'un
    // aynısı); bu yüzden özellik modülleri tek tek listelemek yerine burada
    // açıkça duruyor.
    implementation(project(":ui"))
    implementation(project(":feature:live"))
    implementation(project(":feature:player"))
    implementation(project(":feature:epg"))
    implementation(project(":feature:library"))
    implementation(project(":feature:recordings"))
    implementation(project(":feature:multiwall"))
    implementation(project(":feature:playlists"))
    implementation(project(":feature:settings"))
    implementation(project(":core:model"))
    implementation(project(":core:player"))
    implementation(project(":core:epg"))
    implementation(project(":core:recording"))
    implementation(project(":core:settings"))
    implementation(project(":core:sync"))
    // Güncelleme akışı yalnız GitHub kanalında: Play sürümü kendi APK'sını
    // indirip kurmaz, bu yüzden `:core:update` o çeşniye derlenmez.
    "githubImplementation"(project(":core:update"))
    implementation(project(":core:entitlement"))

    // Play Billing yalnız Play çeşnisinde derlenir; GitHub APK'sında ne
    // bağımlılık ne de sınıf bulunur (tasarım §5, §16).
    "playImplementation"(libs.billing)

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.paging.compose)
    implementation(libs.androidx.tv.material)
    // NovaApplication, WorkManager.Configuration.Provider uygular; süper tipin
    // görünür olması için burada da gerekli.
    implementation(libs.androidx.work.runtime.ktx)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
}
