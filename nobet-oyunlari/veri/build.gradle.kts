plugins { alias(libs.plugins.lib); alias(libs.plugins.kotlin.android) }
android {
    namespace = "com.nobet.veri"
    compileSdk = 36
    defaultConfig { minSdk = 26 }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies { api(project(":motor")); implementation("androidx.core:core-ktx:1.17.0") }
