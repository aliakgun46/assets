package com.nobet.motor

import org.junit.Assert.*
import org.junit.Test

class GelisimTest {
    @Test fun `rutbe esikleri yuzde yirmide bir acilir`() {
        assertEquals(listOf(0, 0, 1, 1, 2, 3, 4, 4), listOf(0, 199, 200, 399, 400, 600, 800, 1000).map { rutbe(it, 10) })
        assertEquals(200, sonrakiRutbePuani(0, 10)); assertEquals(800, sonrakiRutbePuani(3, 10)); assertNull(sonrakiRutbePuani(4, 10))
        assertEquals(0, rutbe(0, 0))
    }

    @Test fun `gunun vakasi ayni gun ayni, art arda farkli ve hepsi gelir`() {
        val v = (1..10).map { "v$it" }
        assertEquals(gununVakasi(v, 20_815), gununVakasi(v.reversed(), 20_815))
        val yil = (20_000L..21_000L).map { gununVakasi(v, it)!! }
        yil.zipWithNext().forEach { (a, b) -> assertNotEquals(a, b) }
        yil.drop(0).chunked(10).dropLast(1).forEach { assertEquals(10, it.toSet().size) }
        assertNull(gununVakasi(emptyList(), 1)); assertEquals("a", gununVakasi(listOf("a"), -3))
    }

    @Test fun `seri art arda gunlerde uzar, atlaninca kopar`() {
        var s = Seri()
        assertEquals(0, s.gecerli(10)); assertFalse(s.bugunBitti(10))
        s = s.isle(10).isle(10).isle(11).isle(12)
        assertEquals(3, s.uzunluk); assertTrue(s.bugunBitti(12)); assertEquals(3, s.gecerli(13)); assertEquals(0, s.gecerli(14))
        assertSame(s, s.isle(5))
        s = s.isle(15)
        assertEquals(1, s.uzunluk); assertEquals(3, s.enUzun)
    }

    @Test fun `rozetler hedefe ulasinca kazanilir`() {
        assertEquals(emptyList<String>(), Rozetler.filter { it.kazanildi(Basari()) }.map { it.id })
        assertEquals(12, Rozetler.map { it.id }.toSet().size)
        val v = (1..10).map { "v$it" }.toSet()
        val tam = Basari(v.associateWith { 100 }, 10, v, v, v, v, v, Seri(1, 7, 7), 60, 60)
        assertTrue(Rozetler.all { it.kazanildi(tam) })
        assertFalse(Rozetler.first { it.id == "butun" }.kazanildi(tam.copy(biten = v - "v1")))
    }

    @Test fun `kutuphane aramasi turkce harfleri tanir`() {
        val m = Madde("a", "İnme", "Yüzde kayma", listOf(MaddeBlogu("Adımlar", listOf("Işık refleksi"))), kaynak = "k")
        assertTrue(m.icerir("inme")); assertTrue(m.icerir("IŞIK yüz")); assertFalse(m.icerir("astım"))
        assertEquals(2, Kutuphane(1, listOf(KutuphaneBolumu("b", "B", "kalp", listOf(m, m.copy(bloklar = listOf(MaddeBlogu("T", listOf("tek"), BlokTuru.TABLO))))))).hatalar().size)
    }
}
