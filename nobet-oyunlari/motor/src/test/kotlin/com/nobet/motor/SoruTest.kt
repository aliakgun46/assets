package com.nobet.motor

import org.junit.Assert.*
import org.junit.Test

class SoruTest {
    private fun s(n: Int) = Soru("s$n", "k", "Soru $n", "d", listOf("a", "b", "c"), "neden", "kaynak")
    private val havuz = (1..30).map(::s)

    @Test fun `once yanlislar sonra gorulmeyenler gelir`() {
        val yanlis = (1..4).map { "s$it" }.toSet(); val dogru = (5..27).map { "s$it" }.toSet()
        val ids = SoruTuru.kur("t", null, havuz, dogru, yanlis, 1).sorular.map { it.soru.id }
        assertEquals(TUR_BOYU, ids.toSet().size)
        assertTrue(ids.containsAll(yanlis + setOf("s28", "s29", "s30")))
    }

    @Test fun `dogru sikkin yeri degisir ve tohumla tekrarlanir`() {
        val yerler = (1L..40L).flatMap { t -> SoruTuru.kur("t", null, havuz, emptySet(), emptySet(), t).sorular.map { it.secenekler.indexOf("d") } }
        (0..3).forEach { y -> assertTrue("yer $y", yerler.count { it == y } in 60..140) }
        assertEquals(SoruTuru.kur("t", null, havuz, emptySet(), emptySet(), 7), SoruTuru.kur("t", null, havuz, emptySet(), emptySet(), 7))
    }

    @Test fun `cevap degistirilemez ve cevapsiz gecilemez`() {
        val t = SoruTuru.kur("t", null, havuz.take(2), emptySet(), emptySet(), 1)
        assertSame(t, t.sonraki())
        assertSame(t, t.cevapla("olmayan"))
        val c = t.cevapla("a")
        assertSame(c, c.cevapla("d"))
        val son = c.sonraki().cevapla("d")
        assertTrue(son.sonSoru); assertSame(son, son.sonraki())
        assertEquals(1, son.dogruSayisi); assertEquals("a", son.yanlislar.single().second)
    }

    @Test fun `hatali soru yakalanir`() {
        val b = SoruBankasi(1, listOf(Konu("k", "K", "kalp"), Konu("bos", "B", "kalp")), listOf(s(1), s(1), s(2).copy(konu = "yok"), s(3).copy(yanlislar = listOf("a", "a", "d"))))
        assertEquals(4, b.hatalar().size)
    }
}
