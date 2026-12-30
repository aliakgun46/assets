package com.nobet.motor

import kotlin.random.Random
import org.junit.Assert.*
import org.junit.Test

class EgitimTest {
    private fun soru(m: String) = DersSorusu(m, "doğru", listOf("a", "b", "c"), "çünkü")
    private fun ders(id: String) = Ders(id, id, "özet", "g", listOf(Sayfa("b", "m")), listOf(soru("$id-ara")), listOf(soru("$id-1"), soru("$id-2")), "kaynak")
    private val dersler = (1..5).map { ders("d$it") }
    private fun tehlike(id: String) = Tehlike(id, id, "neden", "doğru", listOf("x", "y"), "açıklama", "d1")
    private val av = Av("av", "Av", "yer", listOf("t1", "t2", "t3", "t4").map(::tehlike), "kaynak")
    private val egitim = Egitim(1, listOf(DersBolumu("b", "B", "kitap", dersler)), listOf(av), mapOf("vaka" to listOf("d1")))

    @Test fun `gecerli dosyada hata yok, bozuk baglantilar yakalanir`() {
        assertEquals(emptyList<String>(), egitim.hatalar())
        assertTrue(egitim.copy(vakaDersleri = mapOf("v" to listOf("yok"))).hatalar().any { "yok" in it })
        assertTrue(egitim.copy(avlar = listOf(av.copy(tehlikeler = listOf(tehlike("t").copy(ders = "yok"))))).hatalar().isNotEmpty())
        assertTrue(egitim.copy(bolumler = listOf(DersBolumu("b", "B", "kitap", dersler + ders("d1")))).hatalar().isNotEmpty())
    }

    @Test fun `seviye testi ilk soruyu, her dersten bir kez sorar`() {
        val s = Sinav.kur(SinavTuru.SEVIYE, dersler, 3)
        assertEquals(dersler.map { "${it.id}-1" }.toSet(), s.sorular.map { it.soru.soru.soru }.toSet()); assertEquals(5, s.sorular.size)
    }

    private fun Sinav.doldur(dogru: Int) = sorular.indices.fold(this) { s, i -> s.git(i).let { it.cevapla(if (i < dogru) "doğru" else "a") } }

    @Test fun `gecme notu 60 dahil`() {
        val s = Sinav.kur(SinavTuru.SON, dersler, 1)
        assertFalse(s.bitebilir)
        s.doldur(3).let { assertTrue(it.bitebilir); assertEquals(60, it.not); assertTrue(it.gecti); assertEquals(2, it.zayifDersler.size) }
        s.doldur(2).let { assertEquals(40, it.not); assertFalse(it.gecti) }
        // 27 soruda 16 doğru 59,25 eder, geçmez.
        assertFalse(Sinav.kur(SinavTuru.SON, (1..27).map { ders("k$it") }, 1).doldur(16).gecti)
    }

    @Test fun `cevap bitene kadar degisir, listede olmayan sik sayilmaz`() {
        val s = Sinav.kur(SinavTuru.SON, dersler, 1).cevapla("a").cevapla("doğru").cevapla("uydurma")
        assertTrue(s.dogruMu(0)); assertEquals(1, s.cevaplar.size)
    }

    @Test fun `avda bulma ve onlem yarisar puandir`() {
        var d = AvDurumu.kur(av, 1)
        d = d.dokun("t1"); assertEquals("t1", d.bekleyen?.id)
        assertSame("önlem seçilmeden yeni tehlike açılmaz", d, d.dokun("t2")); assertSame(d, d.bitir())
        d = d.onlemSec("doğru").dokun("t1"); assertEquals("bulunmuş yere dokunmak ceza değil", 0, d.bosDokunus)
        d = d.dokun("t2").onlemSec("x"); assertEquals(37, d.puan)
        repeat(3) { d = d.dokun(null) }; assertEquals(37, d.puan)
        d = d.dokun(null); assertEquals(35, d.puan)
        d = d.bitir(); assertTrue(d.bitti); assertSame(d, d.dokun("t3"))
    }

    @Test fun `av puani eksiye dusmez`() { var d = AvDurumu.kur(av, 1); repeat(99) { d = d.dokun(null) }; assertEquals(0, d.puan) }
    @Test fun `siklar karisir ama eksilmez`() = assertEquals(setOf("doğru", "a", "b", "c"), soru("s").karistir(Random(1)).siklar.toSet())
}
