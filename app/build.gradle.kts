plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

android {
    namespace = "ru.poryadok.app"
    compileSdk = 37

    defaultConfig {
        applicationId = "ru.poryadok.app"
        minSdk = 30
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-stage0-scaffold"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }

    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(project(":core:data"))
    implementation(project(":core:files"))
    implementation(project(":core:numbering"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.androidx.paging.compose)
    // Просмотр файла (ТЗ п.7.3): Coil 3 — миниатюры/полноразмерные изображения офлайн,
    // coil-video — кадры превью для видео; ExifInterface — дата съёмки в «Свойствах» (лениво).
    implementation(libs.coil.compose)
    implementation(libs.coil.video)
    implementation(libs.androidx.exifinterface)
    implementation("androidx.compose.material:material-icons-core")

    // Coil 3 — офлайн-загрузка миниатюр MediaStore (QWEN.md: Coil 3.7.0).
    // coil-network-core нужен только для типа NetworkLogger; INTERNET в манифесте нет,
    // сетевые fetchers не регистрируются — сеть физически недоступна.
    implementation(platform(libs.coil.bom))
    implementation(libs.coil.compose)
    implementation(libs.coil.network.core)

    testImplementation(libs.junit)
}
