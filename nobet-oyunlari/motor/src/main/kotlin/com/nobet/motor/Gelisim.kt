package com.nobet.motor

import kotlin.random.Random

const val RUTBE_SAYISI = 5

/** En iyi puanların toplamı, alınabilecek en yüksek toplamın her %20'sinde bir rütbe açar. */
fun rutbe(toplamPuan: Int, vakaSayisi: Int): Int =
    if (vakaSayisi == 0) 0 else (toplamPuan * RUTBE_SAYISI / (vakaSayisi * 100)).coerceIn(0, RUTBE_SAYISI - 1)

/** Bir sonraki rütbe için gereken toplam puan; son rütbede null. */
fun sonrakiRutbePuani(rutbe: Int, vakaSayisi: Int): Int? =
    if (rutbe >= RUTBE_SAYISI - 1) null else (rutbe + 1) * vakaSayisi * 100 / RUTBE_SAYISI

/** Her vaka bir turda bir kez gelir ve art arda iki gün aynı vaka çıkmaz. [gun], 1970'ten beri geçen yerel gündür. */
fun gununVakasi(idler: List<String>, gun: Long): String? {
    if (idler.isEmpty()) return null
    val sirali = idler.sorted()
    fun tur(n: Long) = sirali.shuffled(Random(n))
    val n = Math.floorDiv(gun, sirali.size.toLong())
    val bu = tur(n).toMutableList()
    if (bu.size > 2 && bu[0] == tur(n - 1).last()) { bu[0] = bu[1].also { bu[1] = bu[0] } }
    return bu[Math.floorMod(gun, sirali.size.toLong()).toInt()]
}

data class Seri(val sonGun: Long = Long.MIN_VALUE, val uzunluk: Int = 0, val enUzun: Int = 0) {
    /** Telefonun tarihi geri alınırsa seri değişmez. */
    fun isle(gun: Long): Seri {
        if (uzunluk > 0 && gun <= sonGun) return this
        val yeni = if (uzunluk > 0 && gun == sonGun + 1) uzunluk + 1 else 1
        return Seri(gun, yeni, maxOf(enUzun, yeni))
    }
    fun bugunBitti(gun: Long) = uzunluk > 0 && sonGun >= gun
    /** Dün oynanmadıysa seri kopmuştur. */
    fun gecerli(gun: Long) = if (uzunluk > 0 && sonGun >= gun - 1) uzunluk else 0
}

/** Rozetlerin bakabildiği her şey. Kümeler vaka kimliklerini tutar. */
data class Basari(
    val puanlar: Map<String, Int> = emptyMap(), val vakaSayisi: Int = 0,
    val biten: Set<String> = emptySet(), val temiz: Set<String> = emptySet(), val guvenli: Set<String> = emptySet(),
    val ipucusuz: Set<String> = emptySet(), val zor: Set<String> = emptySet(),
    val seri: Seri = Seri(), val dogruSoru: Int = 0, val soruSayisi: Int = 0,
) {
    val toplamPuan get() = puanlar.values.sum()
    val rutbe get() = rutbe(toplamPuan, vakaSayisi)
}

class Rozet(val id: String, val ad: String, val aciklama: String, val simge: String, val hedef: (Basari) -> Int, val deger: (Basari) -> Int) {
    constructor(id: String, ad: String, aciklama: String, simge: String, hedef: Int, deger: (Basari) -> Int) : this(id, ad, aciklama, simge, { hedef }, deger)
    fun kazanildi(b: Basari) = hedef(b).let { it > 0 && deger(b) >= it }
}

val Rozetler = listOf(
    Rozet("ilk", "İlk nöbet", "Bir vakayı tamamla", "tamam", 1) { it.biten.size },
    Rozet("guvenli", "Önce güvenlik", "3 farklı vakada olay yeri güvenliğini eksiksiz sağla", "cevre", 3) { it.guvenli.size },
    Rozet("temiz", "Zarar verme", "5 farklı vakayı zararlı müdahale yapmadan tamamla", "tamam", 5) { it.temiz.size },
    Rozet("ipucusuz", "Kendi kararım", "Orta ya da Zor seviyede ipucu almadan bir vaka tamamla", "ipucu", 1) { it.ipucusuz.size },
    Rozet("kusursuz", "Kusursuz", "Bir vakadan 100 puan al", "rozet", 1) { b -> b.puanlar.values.count { it == 100 } },
    Rozet("butun", "Tam kadro", "Bütün vakaları tamamla", "ekip", { it.vakaSayisi }) { it.biten.size },
    Rozet("zor", "Zor nöbet", "Bir vakayı Zor seviyede tamamla", "kalp", 1) { it.zor.size },
    Rozet("zor5", "Demir sinir", "5 farklı vakayı Zor seviyede tamamla", "alev", 5) { it.zor.size },
    Rozet("seri3", "Üç gün üst üste", "Günün vakasını 3 gün art arda tamamla", "takvim", 3) { it.seri.enUzun },
    Rozet("seri7", "Tam hafta", "Günün vakasını 7 gün art arda tamamla", "takvim", 7) { it.seri.enUzun },
    Rozet("soru30", "Çalışkan", "30 soruyu doğru bil", "soru", 30) { it.dogruSoru },
    Rozet("soruhepsi", "Soru ustası", "Bütün soruları doğru bil", "kitap", { it.soruSayisi }) { it.dogruSoru },
)

private val SoruRozetleri = setOf("soru30", "soruhepsi")
/** Uygulamada ulaşılabilecek rozetler: soru bankası ya da yeterli vaka yoksa ilgili rozet gösterilmez. */
fun rozetler(b: Basari): List<Rozet> = Rozetler.filter { r ->
    if (r.id in SoruRozetleri) b.soruSayisi >= r.hedef(b) && b.soruSayisi > 0
    else if (r.id in setOf("temiz", "zor5", "guvenli")) b.vakaSayisi >= r.hedef(b)
    else true
}
