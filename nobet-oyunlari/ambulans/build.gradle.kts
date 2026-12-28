plugins { alias(libs.plugins.app); alias(libs.plugins.kotlin.android); alias(libs.plugins.compose) }
android {
    namespace = "com.nobet.ambulans"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.nobet.ambulans"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
    }
    buildTypes { release { isMinifyEnabled = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt")) } }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    buildFeatures { compose = true }
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all { it.systemProperty("roborazzi.test.record", "true"); it.maxHeapSize = "2g" }
    }
}
kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }
dependencies {
    implementation(project(":arayuz"))
    debugImplementation(libs.ui.test.manifest)
    testImplementation(libs.junit); testImplementation(libs.robolectric); testImplementation(libs.roborazzi); testImplementation(libs.ui.test)
}

// Uzman onayı olmayan vaka yayın sürümüne giremez.
val uzmanOnayiKontrol by tasks.registering {
    val dosyalar = fileTree("src/main/assets/vakalar") { include("*.json") }
    inputs.files(dosyalar)
    doLast {
        val onaysiz = dosyalar.files.filter {
            val onay = (groovy.json.JsonSlurper().parse(it) as Map<*, *>)["uzmanOnayi"] as? Map<*, *>
            listOf("ad", "unvan", "tarih").any { a -> (onay?.get(a) as? String).isNullOrBlank() }
        }
        if (onaysiz.isNotEmpty()) throw GradleException("Uzman onayı olmayan vakalar: " + onaysiz.joinToString { it.name })
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(uzmanOnayiKontrol) }
