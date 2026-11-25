plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// Pro kilidinin kararı burada yaşar: Play Billing'e bağımlılık yok.
// Satın alma ayrıntısı bir `BillingBackend`'e devredilir; kapılar yalnız
// `Entitlements.pro` okur. Böylece GitHub kanalı ve birim testleri aynı
// arayüzü kullanır. Upsell ekranı da burada: satın alma metni ve fiyatı
// kanal bilgisi taşımaz, yalnız [PurchaseState] okur.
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

    buildFeatures {
        compose = true
    }

    // Birim testleri saf JVM'de koşar (durum makinesi ve kapı kararları);
    // kaynak birleştirmeye gerek yok.
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":ui"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.foundation)
    implementation(libs.androidx.tv.material)

    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
