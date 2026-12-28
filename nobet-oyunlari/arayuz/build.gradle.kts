plugins { alias(libs.plugins.lib); alias(libs.plugins.kotlin.android); alias(libs.plugins.compose); alias(libs.plugins.serialization) }
android {
    namespace = "com.nobet.arayuz"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    api(project(":veri"))
    api(platform(libs.bom)); api(libs.ui); api(libs.material3); api(libs.activity); api(libs.viewmodel); api(libs.lifecycle)
}
