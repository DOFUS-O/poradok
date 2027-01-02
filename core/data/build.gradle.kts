plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "ru.poryadok.core.data"
    compileSdk = 37

    defaultConfig {
        minSdk = 30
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
}

dependencies {
    api(libs.androidx.room.runtime)
    api(libs.androidx.room.ktx)
    api(libs.androidx.room.paging)
    ksp(libs.androidx.room.compiler)
    api(libs.androidx.paging.runtime)
    implementation(libs.kotlinx.coroutines.android)
    // ActivityCompat.checkSelfPermission для проверки READ_MEDIA_* (perm/StoragePermissionRepository)
    implementation(libs.androidx.core.ktx)

    testImplementation(libs.junit)
    testImplementation(libs.kotlinx.coroutines.test)
    // SQLite-драйвер для JVM-теста схемы (ТЗ п.8): тесты гоняют реальный DDL,
    // который Room-процессор сгенерировал из @Entity. В APK не входит.
    testImplementation(libs.sqlite.jdbc)
}
