plugins { alias(libs.plugins.app); alias(libs.plugins.kotlin.android); alias(libs.plugins.compose) }
android {
    namespace = "com.nobet.ambulans"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.nobet.ambulans"
        minSdk = 26
        targetSdk = 36
        versionCode = 3
        versionName = "0.3.0"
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

// Uzman onayı olmayan vaka ya da soru yayın sürümüne giremez.
val uzmanOnayiKontrol by tasks.registering {
    val vakalar = fileTree("src/main/assets/vakalar") { include("*.json") }
    val sorular = file("src/main/assets/sorular.json")
    inputs.files(vakalar, sorular)
    doLast {
        fun onaysiz(icerik: Any?): Boolean {
            val onay = (icerik as Map<*, *>)["uzmanOnayi"] as? Map<*, *>
            return listOf("ad", "unvan", "tarih").any { a -> (onay?.get(a) as? String).isNullOrBlank() }
        }
        val vaka = vakalar.files.filter { onaysiz(groovy.json.JsonSlurper().parse(it)) }.map { it.name }
        val soru = ((groovy.json.JsonSlurper().parse(sorular) as Map<*, *>)["sorular"] as List<*>).count(::onaysiz)
        val eksik = listOfNotNull(vaka.takeIf { it.isNotEmpty() }?.joinToString(prefix = "Uzman onayı olmayan vakalar: "), soru.takeIf { it > 0 }?.let { "Uzman onayı olmayan soru sayısı: $it" })
        if (eksik.isNotEmpty()) throw GradleException(eksik.joinToString("\n"))
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(uzmanOnayiKontrol) }
