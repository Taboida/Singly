plugins {
    alias(libs.plugins.android.library)
    id("com.google.devtools.ksp")
    id("com.google.dagger.hilt.android")
    id("androidx.room")
    alias(libs.plugins.kotlin.serialization)
}

room {
    // Сюда Room будет сохранять файлы 1.json, 2.json и т.д. при сборке проекта
    schemaDirectory("$projectDir/schemas")
}

android {
    namespace = "com.singlydevs.data"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        minSdk = 28

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

}

dependencies {
    // kotlinx serialization
    implementation(libs.kotlinx.serialization.json)
    // room
    implementation(libs.androidx.room3.runtime)
    ksp(libs.androidx.room3.compiler)
    // di
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    // net
    implementation(libs.newpipeextractor)
    implementation(libs.okhttp)

    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}