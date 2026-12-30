// Uzman onayı olmayan vaka, soru ya da kütüphane kartı yayın sürümüne giremez.
val uzmanOnayiKontrol by tasks.registering {
    val vakalar = fileTree("src/main/assets/vakalar") { include("*.json") }
    // Sorusu ya da kütüphanesi olmayan uygulamada dosya listesi boş kalır.
    val ekler = fileTree("src/main/assets") { include("sorular.json", "kutuphane.json", "egitim.json") }
    inputs.files(vakalar, ekler)
    doLast {
        fun onaysiz(icerik: Any?): Boolean {
            val onay = (icerik as Map<*, *>)["uzmanOnayi"] as? Map<*, *>
            return listOf("ad", "unvan", "tarih").any { a -> (onay?.get(a) as? String).isNullOrBlank() }
        }
        fun oku(ad: String) = ekler.files.find { it.name == ad }?.let { groovy.json.JsonSlurper().parse(it) as Map<*, *> }
        val vaka = vakalar.files.filter { onaysiz(groovy.json.JsonSlurper().parse(it)) }.map { it.name }
        val soru = (oku("sorular.json")?.get("sorular") as List<*>?).orEmpty().count(::onaysiz)
        val kart = (oku("kutuphane.json")?.get("bolumler") as List<*>?).orEmpty().flatMap { (it as Map<*, *>)["maddeler"] as List<*> }.count(::onaysiz)
        val egitim = oku("egitim.json")
        val ders = (egitim?.get("bolumler") as List<*>?).orEmpty().flatMap { (it as Map<*, *>)["dersler"] as List<*> }.count(::onaysiz)
        val av = (egitim?.get("avlar") as List<*>?).orEmpty().count(::onaysiz)
        val eksik = listOfNotNull(vaka.takeIf { it.isNotEmpty() }?.joinToString(prefix = "Uzman onayı olmayan vakalar: "), soru.takeIf { it > 0 }?.let { "Uzman onayı olmayan soru sayısı: $it" }, kart.takeIf { it > 0 }?.let { "Uzman onayı olmayan kütüphane kartı sayısı: $it" },
            ders.takeIf { it > 0 }?.let { "Uzman onayı olmayan ders sayısı: $it" }, av.takeIf { it > 0 }?.let { "Uzman onayı olmayan tehlike avı sayısı: $it" })
        if (eksik.isNotEmpty()) throw GradleException(eksik.joinToString("\n"))
    }
}
tasks.matching { it.name == "preReleaseBuild" }.configureEach { dependsOn(uzmanOnayiKontrol) }
