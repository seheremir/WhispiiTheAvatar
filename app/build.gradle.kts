plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    // Compose plugini kaldırıldı, çünkü XML kullanıyoruz
}

android {
    namespace = "com.example.konusanavatarprojesi" // Bu satır sizin dosyanızdakiyle aynı kalmalı
    compileSdk = 35

    defaultConfig {
        applicationId = "com.example.konusanavatarprojesi"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    // 'buildFeatures { compose = true }' bloğu kaldırıldı, çünkü XML kullanıyoruz
}

dependencies {

    // -----------------------------------------------------------------
    // TEMEL ANDROIDX KÜTÜPHANELERİ (UYUMLU SÜRÜMLER)
    // -----------------------------------------------------------------
    // 'libs.' katalog sürümleri yerine sabit, uyumlu sürümleri kullanıyoruz.

    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.appcompat:appcompat:1.6.1")
    implementation("androidx.constraintlayout:constraintlayout:2.1.4")
    implementation("androidx.activity:activity-ktx:1.8.2") // 'activity-compose' yerine

    // Lifecycle (Coroutine 'lifecycleScope' için)
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")

    // -----------------------------------------------------------------
    // BİZİM PROJEMİZ İÇİN GEREKLİ KÜTÜPHANELER
    // -----------------------------------------------------------------

    // GIF ve resim yüklemek için Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")

    // ElevenLabs API'sine ağ isteği için OkHttp
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // -----------------------------------------------------------------
    // TEST KÜTÜPHANELERİ (COMPOSE OLMAYANLAR)
    // -----------------------------------------------------------------

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)

    // NOT: Compose ile ilgili tüm kütüphaneler (activity-compose, ui, material3, bom, vb.)
    // ve çakışan 'libs.' girişleri kasıtlı olarak çıkarılmıştır.
}