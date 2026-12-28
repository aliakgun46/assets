package com.nobet.ambulans

import com.nobet.motor.*
import com.nobet.veri.VakaGirdisi
import com.nobet.veri.vakaCoz
import java.io.File
import org.junit.Assert.*
import org.junit.Test

@org.junit.runner.RunWith(org.robolectric.RobolectricTestRunner::class)
@org.robolectric.annotation.Config(sdk = [35])
/** Her vaka dosyası için geçerli olması gereken kurallar. */
class IcerikTest {
    init { com.nobet.arayuz.Gorseller.ac = { File("src/main/assets/$it").inputStream() } }
    private val vakalar = File("src/main/assets/vakalar").listFiles()!!.filter { it.extension == "json" }.map {
        when (val g = vakaCoz(it.name, it.readText())) {
            is VakaGirdisi.Hazir -> g.vaka
            is VakaGirdisi.Bozuk -> throw AssertionError("${it.name}: ${g.neden}")
        }
    }

    private fun Oyun.ipuclariniIzle(): Oyun {
        while (durum.son == Son.SURUYOR && durum.sure < 1200) {
            while (siradaki().islem?.let { baslat(it.id) is Baslatma.Basladi } == true) Unit
            if (siradaki().islem == null && durum.surenler.isEmpty() && teslimEngeli() == null && !bekleyenAdim)
                teslimEt(vaka.teslim.secenekler.first { it.dogru }.id)
            else tik()
        }
        return this
    }

    private fun Vaka.onerilen() = malzemeler.filter { it.onerilen }.map { it.id }.toSet()

    @Test fun `dogru sira her zorlukta en az 90 alir`() = vakalar.forEach { v ->
        Zorluk.entries.forEach { z -> (1L..20L).forEach { t ->
            val o = Oyun(v, z, v.onerilen(), t).ipuclariniIzle()
            assertEquals("${v.id} $z", Son.TESLIM, o.durum.son)
            assertTrue("${v.id} $z $t: ${o.puanla()} ${o.durum.sure} sn", o.puanla().toplam >= 90)
            if (t == 1L) println("${v.id} $z ipucuyla: ${o.durum.sure} / hedef ${v.hedefSure} sn, bar ${o.durum.bar.toInt()}, puan ${o.puanla().toplam}")
        } }
    }

    @Test fun `mudahalesiz vaka kaybedilir`() = vakalar.forEach { v ->
        Zorluk.entries.forEach { z ->
            val o = Oyun(v, z, v.onerilen(), 1).apply { baslat(v.islemler.first { i -> v.girisOlgusu in i.etki.ekle }.id); repeat(1200) { tik() } }
            assertEquals("${v.id} $z", Son.KAYIP, o.durum.son)
            println("${v.id} $z müdahalesiz: ${o.durum.sure} vaka saniyesi")
        }
    }

    @Test fun `arrest dogru mudahaleyle doner`() {
        val v = vakalar.first { it.id == "ari_sokmasi" }
        Zorluk.entries.forEach { z ->
            val o = Oyun(v, z, v.onerilen(), 1)
            o.baslat("yaklas")
            while (!o.durum.var_("arrest")) o.tik()
            assertNotNull(o.teslimEngeli())
            o.ipuclariniIzle()
            assertTrue("$z", o.durum.satirlar.any { it.metin.startsWith("Nabız geri geldi") })
            assertEquals("$z", Son.TESLIM, o.durum.son)
        }
    }

    @Test fun `cevre guvenligi atlaninca ekip azalir`() {
        val v = vakalar.first { it.id == "ari_sokmasi" }
        val o = Oyun(v, Zorluk.KOLAY, v.onerilen(), 1).apply { baslat("yaklas"); repeat(7) { tik() } }
        assertEquals(1, o.durum.ekip)
    }

    @Test fun `on vaka var ve simgeler tanimli`() {
        assertEquals(10, vakalar.size)
        vakalar.forEach { v -> v.gruplar.forEach { assertTrue("${v.id} ${it.simge}", com.nobet.arayuz.simgeVar(it.simge)) } }
    }

    @Test fun `zararli islemler nedenini soyler`() = vakalar.forEach { v ->
        v.islemler.filter { it.zarar != null }.forEach { i ->
            assertTrue("${v.id} ${i.id} aciklamasi yok", (i.zararAciklama ?: "").length > 15)
        }
    }

    @Test fun `sahne ve bolgeler icerikle uyusur`() = vakalar.forEach { v ->
        val sahne = AmbulansNobeti.sahneler[v.sahne]
        assertNotNull("${v.id} sahnesi yok", sahne)
        val bolgeler = sahne!!.bolgeler.map { it.id }.toSet()
        assertEquals(v.id, emptySet<String>(), v.islemler.mapNotNull { it.bolge }.toSet() - bolgeler)
    }

    @Test fun `her karenin ve malzemenin gorseli var`() {
        val g = com.nobet.arayuz.Gorseller.oku()
        assertEquals(vakalar.map { it.sahne }.toSet(), g.keys)
        val beklenen = g.flatMap { (id, s) -> s.kareler.flatMap { (k, kare) -> listOf("$id-$k") + kare.parcalar.map { "$id-$k-${it.ad}" } } } + "yol"
        assertEquals(beklenen.sorted(), File("src/main/assets/gorsel").listFiles()!!.filter { it.extension == "webp" }.map { it.nameWithoutExtension }.sorted())
        beklenen.forEach { ad -> assertNotNull("$ad açılmıyor", android.graphics.BitmapFactory.decodeFile("src/main/assets/gorsel/$ad.webp")) }
        // Bölgeler her karede ekranda görünür ve parmakla dokunulacak kadar büyük olmalı.
        g.forEach { (id, s) -> s.kareler.values.first().bolgeler.forEach { (b, r) -> assertTrue("$id $b", r[2] - r[0] >= 48 && r[3] - r[1] >= 48) } }
    }

    @Test fun `kutuphane gecerli ve her vakaya baglanir`() {
        val k = com.nobet.veri.kutuphaneCoz(File("src/main/assets/kutuphane.json").readText())
        assertNotNull("kutuphane.json okunamadı ya da hatalı", k)
        val vakaIdleri = vakalar.map { it.id }.toSet()
        val bagli = k!!.maddeler.flatMap { it.vakalar }.toSet()
        assertEquals(vakaIdleri, bagli)
        assertEquals("her vakanın bir acil durum kartı var", vakaIdleri, k.bolumler.first { it.id == "yaklasim" }.maddeler.flatMap { it.vakalar }.toSet())
        assertTrue((k.bolumler.map { it.simge } + Rozetler.map { it.simge }).all { com.nobet.arayuz.simgeVar(it) })
        assertEquals(RUTBE_SAYISI, AmbulansNobeti.rutbeler.size)
        assertNull(com.nobet.veri.kutuphaneCoz("[]"))
    }

    @Test fun `soru bankasi tam ve gecerli`() {
        val b = com.nobet.veri.soruBankasiCoz(File("src/main/assets/sorular.json").readText())
        assertNotNull("sorular.json okunamadı ya da hatalı", b)
        assertEquals(60, b!!.sorular.size)
        b.konular.forEach { k -> assertEquals(k.id, 10, b.sorular.count { it.konu == k.id }); assertTrue(k.simge, com.nobet.arayuz.simgeVar(k.simge)) }
        // Doğru şık uzunluğundan anlaşılmasın.
        val enUzun = b.sorular.count { s -> s.dogru.length > s.yanlislar.maxOf { it.length } }
        assertTrue("$enUzun soruda doğru şık en uzun", enUzun <= 21)
        assertNull(com.nobet.veri.soruBankasiCoz("{bozuk"))
    }

    @Test fun `bozuk dosya cokertmez`() {
        assertTrue(vakaCoz("x", "{bozuk") is VakaGirdisi.Bozuk)
        assertTrue(vakaCoz("x", "{}") is VakaGirdisi.Bozuk)
    }
}
