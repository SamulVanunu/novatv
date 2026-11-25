plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
}

// Pro kilidinin kararı burada yaşar: Play Billing'e bağımlılık yok.
// Satın alma ayrıntısı bir `BillingBackend`'e devredilir; kapılar yalnız
// `Entitlements.pro` okur. Böylece GitHub kanalı ve birim testleri aynı
// arayüzü kullanır.
android {
    namespace = "dev.anon.novatv.core.entitlement"
    compileSdk = 36

    defaultConfig {
        minSdk = 23
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
