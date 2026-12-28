package com.nobet.motor

import org.junit.Assert.*
import org.junit.Test

class OyunTest {
    private fun m(s: String) = listOf(KosulluMetin(metin = s))
    private fun i(id: String, sure: Int = 5, sira: Int? = null, kosul: Kosul = Kosul(), malzeme: String? = null) =
        Islem(id, id, "g", sure, kosul = kosul, malzeme = malzeme, sonuc = m(id), zorunlu = sira != null, sira = sira,
            gerekce = "çünkü", etki = Etki(ekle = listOf("o_$id")))

    private val vaka = Vaka(
        "t", 1, "T", "K", "", "", "", "", "", 50.0, 2, 60, 2, "girdi",
        listOf(DegisimKurali(saniyede = 0.5)),
        listOf(Grup("g", "G", "x", Taraf.SOL)), listOf(Malzeme("mlz", "M")),
        listOf(Olcum("n", "Nabız", canli = true, degerler = listOf(KosulluMetin(Kosul(barAlt = 40), "130"), KosulluMetin(metin = "100")))),
        listOf(
            i("guvenlik", 2).copy(disarida = true, guvenlik = true, kosul = Kosul(hicbiri = listOf("girdi"))),
            i("gir", 1).copy(disarida = true, oner = true, etki = Etki(ekle = listOf("girdi"))),
            i("a", sira = 1), i("b", sira = 2), i("c"),
            i("olc", 1).copy(olcumler = listOf("n")),
            i("kosullu", kosul = Kosul(hepsi = listOf("o_a"))),
            i("malzemeli", malzeme = "mlz"),
            i("kotu").copy(zarar = Kosul(), zararAciklama = "zararlı", zararEtki = Etki(bar = -5.0)),
        ),
        listOf(Olay("e", Kosul(sureMin = 3), 0.5, "olay", Etki(bar = -1.0))),
        Teslim("?", "", secenekler = listOf(TeslimSecenegi("d", "D", true, ""), TeslimSecenegi("y", "Y", false, ""))), "",
    )
    private fun oyun(z: Zorluk = Zorluk.ORTA, canta: Set<String> = setOf("mlz"), v: Vaka = vaka, t: Long = 1) = Oyun(v, z, canta, t)
    private fun Oyun.ilerle(n: Int) = repeat(n) { tik() }
    private fun Oyun.gir() = apply { baslat("gir"); tik() }
    private val olaysiz = vaka.copy(olaylar = emptyList())

    @Test fun `ornek vaka gecerli`() = assertEquals(emptyList<String>(), vaka.hatalar())

    @Test fun `bar zorluga gore duser`() {
        listOf(Zorluk.KOLAY to 46.5, Zorluk.ORTA to 45.0, Zorluk.ZOR to 43.0).forEach { (z, b) ->
            assertEquals(b, oyun(z, v = olaysiz).apply { ilerle(10) }.durum.bar, 1e-6)
        }
    }

    @Test fun `iyilesme hizi zorlukla carpilmaz`() {
        val v = olaysiz.copy(degisim = listOf(DegisimKurali(saniyede = -1.0)))
        assertEquals(60.0, oyun(Zorluk.ZOR, v = v).apply { ilerle(10) }.durum.bar, 1e-6)
    }

    @Test fun `bar sifirlaninca kaybedilir ve puan 40i gecmez`() {
        val o = oyun(v = olaysiz).apply { ilerle(500) }
        assertEquals(Son.KAYIP, o.durum.son)
        assertEquals(100, o.durum.sure)
        assertTrue(o.puanla().toplam <= 40)
        assertTrue(o.baslat("a") is Baslatma.Olmadi)
    }

    @Test fun `ekip sinirini ve cift dokunmayi reddeder`() {
        val o = oyun().gir()
        assertTrue(o.baslat("a") is Baslatma.Basladi)
        assertTrue(o.baslat("a") is Baslatma.Olmadi)
        assertTrue(o.baslat("b") is Baslatma.Basladi)
        assertEquals(Baslatma.Olmadi("Boşta ekip üyesi yok."), o.baslat("c"))
        o.ilerle(5)
        assertTrue(o.baslat("c") is Baslatma.Basladi)
        assertTrue(o.baslat("a") is Baslatma.Olmadi)
    }

    @Test fun `yaklasmadan ve kosulsuz islem yapilmaz`() {
        val o = oyun()
        assertTrue(o.baslat("a") is Baslatma.Olmadi)
        o.gir()
        assertTrue(o.baslat("kosullu") is Baslatma.Olmadi)
        o.baslat("a"); o.ilerle(5)
        assertTrue(o.baslat("kosullu") is Baslatma.Basladi)
    }

    @Test fun `eksik malzeme sureyi uzatir`() {
        assertEquals(Baslatma.Basladi(5, false), oyun().gir().baslat("malzemeli"))
        assertEquals(Baslatma.Basladi(50, true), oyun(canta = emptySet()).gir().baslat("malzemeli"))
    }

    @Test fun `canli olcum bagliyken guncellenir`() {
        val o = oyun(v = olaysiz).gir()
        assertNull(o.durum.olculen["n"])
        o.baslat("olc"); o.tik()
        assertEquals("100", o.durum.olculen["n"])
        o.ilerle(25)
        assertEquals("130", o.durum.olculen["n"])
    }

    @Test fun `olay en cok bir kez ve tohuma bagli`() {
        val sonuc = (1L..40L).map { t -> oyun(t = t).apply { ilerle(20) }.durum.satirlar.count { it.tur == KayitTuru.OLAY } }
        assertEquals(setOf(0, 1), sonuc.toSet())
        assertEquals(sonuc, (1L..40L).map { t -> oyun(t = t).apply { ilerle(20) }.durum.satirlar.count { it.tur == KayitTuru.OLAY } })
    }

    private fun tam(ek: Oyun.() -> Unit = {}) = oyun(v = olaysiz).apply {
        baslat("guvenlik"); ilerle(2); gir(); baslat("a"); ilerle(5); baslat("b"); ilerle(5); ek(); teslimEt("d")
    }

    @Test fun `kusursuz oyun 100 alir`() = assertEquals(100, tam().puanla().toplam)

    @Test fun `zararli islem 10 puan goturur`() {
        val p = tam { baslat("kotu"); ilerle(5) }.puanla()
        assertEquals(90, p.toplam); assertEquals("zararlı", p.zararlar.single().aciklama)
    }

    @Test fun `ipucu ortada 3 puan ve 3 hak`() {
        assertEquals(94, tam { ipucu(); ipucu() }.puanla().toplam)
        val o = oyun().apply { repeat(3) { assertNotNull(ipucu()) } }
        assertNull(o.ipucu())
        assertNull(oyun(Zorluk.ZOR).ipucu())
    }

    @Test fun `ters sira puan kaybettirir`() {
        val o = oyun(v = olaysiz).apply { baslat("guvenlik"); ilerle(2); gir(); baslat("b"); ilerle(1); baslat("a"); ilerle(5); teslimEt("d") }
        assertEquals(85, o.puanla().toplam)
    }

    @Test fun `hicbir sey yapmadan teslim dusuk puan alir`() {
        val o = oyun().gir().apply { assertTrue(teslimEt("d")) }
        assertTrue(o.puanla().toplam < 40)
    }

    @Test fun `suren islem varken teslim olmaz`() {
        val o = oyun().gir(); o.baslat("a")
        assertFalse(o.teslimEt("d"))
    }

    @Test fun `kayit ayni durumu geri getirir`() {
        val o = oyun(t = 7).gir().apply { baslat("a"); ilerle(2); ipucu(); baslat("b"); ilerle(2) }
        val k = VakaJson.decodeFromString<Kayit>(VakaJson.encodeToString(Kayit.serializer(), o.kayit()))
        val y = Oyun.surdur(vaka, k)!!
        assertEquals(o.durum, y.durum)
        o.ilerle(10); y.ilerle(10)
        assertEquals(o.durum, y.durum)
        assertNull(Oyun.surdur(vaka.copy(surum = 2), k))
    }

    @Test fun `ipucu siradaki dogru adimi soyler`() {
        val o = oyun()
        assertEquals("guvenlik", o.siradaki().islem!!.id)
        o.gir()
        assertEquals("a", o.siradaki().islem!!.id)
    }

    @Test fun `baslangic olgusu ilk andan gecerli`() {
        val v = olaysiz.copy(baslangicOlgulari = listOf("bas"), degisim = listOf(DegisimKurali(Kosul(gecen = mapOf("bas" to 0)), 1.0)))
        assertEquals(emptyList<String>(), v.hatalar())
        assertEquals(49.0, oyun(v = v).apply { tik() }.durum.bar, 1e-6)
    }

    @Test fun `teslim kapaliyken ipucu teslimi onermez`() {
        val v = olaysiz.copy(baslangicOlgulari = listOf("bas"), islemler = olaysiz.islemler.map { it.copy(zorunlu = false) },
            teslim = olaysiz.teslim.copy(kosul = Kosul(hicbiri = listOf("bas"))))
        assertFalse(oyun(v = v).gir().siradaki().metin.contains("teslim"))
    }

    @Test fun `ipucu yapilmis adimi tekrar onermez`() {
        val o = oyun(v = olaysiz.copy(islemler = olaysiz.islemler.map { if (it.id == "a") it.copy(tekrar = 5) else it })).gir()
        o.baslat("a"); o.ilerle(5)
        assertEquals("b", o.siradaki().islem!!.id)
    }

    @Test fun `yerine gecen islem zorunlu adimi tamamlar`() {
        val v = olaysiz.copy(islemler = olaysiz.islemler + i("b2").copy(yerine = "b"))
        val o = oyun(v = v).apply { baslat("guvenlik"); ilerle(2); gir(); baslat("a"); ilerle(5); baslat("b2"); ilerle(5) }
        assertFalse(o.bekleyenAdim)
        assertTrue(o.teslimEt("d"))
        assertEquals(100, o.puanla().toplam)
    }

    @Test fun `hatali icerik yakalanir`() {
        val v = vaka.copy(islemler = vaka.islemler + i("z", kosul = Kosul(hepsi = listOf("yok"))).copy(grup = "yok"))
        assertEquals(2, v.hatalar().size)
    }
}
