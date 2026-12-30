package com.nobet.isg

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

    @Test fun `vakalar var ve simgeler tanimli`() {
        assertEquals(10, vakalar.size)
        vakalar.forEach { v -> v.gruplar.forEach { assertTrue("${v.id} ${it.simge}", com.nobet.arayuz.simgeVar(it.simge)) } }
    }

    @Test fun `zararli islemler nedenini soyler`() = vakalar.forEach { v ->
        v.islemler.filter { it.zarar != null }.forEach { i ->
            assertTrue("${v.id} ${i.id} aciklamasi yok", (i.zararAciklama ?: "").length > 15)
        }
    }

    @Test fun `sahne ve bolgeler icerikle uyusur`() = vakalar.forEach { v ->
        val sahne = IsgNobeti.sahneler[v.sahne]
        assertNotNull("${v.id} sahnesi yok", sahne)
        val bolgeler = sahne!!.bolgeler.map { it.id }.toSet()
        assertEquals(v.id, emptySet<String>(), v.islemler.mapNotNull { it.bolge }.toSet() - bolgeler)
    }

    private val egitim = com.nobet.veri.egitimCoz(File("src/main/assets/egitim.json").readText())!!

    @Test fun `her karenin ve dersin gorseli var`() {
        val g = com.nobet.arayuz.Gorseller.oku()
        assertEquals((vakalar.map { it.sahne } + egitim.avlar.map { it.id }).toSet(), g.keys)
        val kareler = g.flatMap { (id, s) -> s.kareler.keys.map { "$id-$it" } } + "yol"
        val dosyalar = File("src/main/assets/gorsel").listFiles()!!.filter { it.extension == "webp" }.map { it.nameWithoutExtension }
        assertEquals(kareler.sorted(), dosyalar.filterNot { it.startsWith("ders-") }.sorted())
        assertEquals("olmayan ders görseli", emptySet<String>(), egitim.dersler.flatMap { d -> d.sayfalar.mapNotNull { it.gorsel } + d.gorsel }.toSet() - dosyalar.toSet())
        dosyalar.forEach { ad -> assertNotNull("$ad açılmıyor", android.graphics.BitmapFactory.decodeFile("src/main/assets/gorsel/$ad.webp")) }
        g.forEach { (id, s) -> s.kareler.values.first().bolgeler.forEach { (b, r) -> assertTrue("$id $b", r[2] - r[0] >= 48 && r[3] - r[1] >= 48) } }
    }

    @Test fun `avdaki tehlikeler resimdeki bolgelerle ayni ve ekranda`() = egitim.avlar.forEach { a ->
        val b = com.nobet.arayuz.Gorseller.oku().getValue(a.id).kareler.getValue("kotu").bolgeler
        assertEquals(a.id, a.tehlikeler.map { it.id }.toSet(), b.keys)
        b.forEach { (id, r) -> assertTrue("${a.id} $id ekran dışında: $r", r[0] >= 0 && r[1] >= 0 && r[2] <= 360 && r[3] <= 560) }
    }

    @Test fun `mevzuattaki butun konular ders olarak var`() {
        assertEquals(emptyList<String>(), egitim.hatalar())
        // Eğitim yönetmeliği Ek-1: 4 genel, 5 sağlık, 12 teknik konu. Dördüncü bölüm işe özgü risklerdir.
        assertEquals(listOf(4, 5, 12, 4), egitim.bolumler.map { it.dersler.size })
        assertTrue(egitim.bolumler.all { com.nobet.arayuz.simgeVar(it.simge) })
        egitim.dersler.forEach { assertEquals(it.id, 2, it.ara.size); assertEquals(it.id, 2, it.sinav.size) }
        assertEquals("her vakanın ön dersi var", vakalar.map { it.id }.toSet(), egitim.vakaDersleri.filterValues { it.isNotEmpty() }.keys)
    }

    @Test fun `dogru sik uzunlugundan anlasilmaz`() {
        val hepsi = egitim.dersler.flatMap { it.ara + it.sinav }
        val enUzun = hepsi.count { s -> s.dogru.length > s.yanlislar.maxOf { it.length } }
        assertTrue("${hepsi.size} sorunun $enUzun tanesinde doğru şık en uzun", enUzun <= 35)
    }

    @Test fun `bozuk dosya cokertmez`() {
        assertTrue(vakaCoz("x", "{bozuk") is VakaGirdisi.Bozuk)
        assertTrue(vakaCoz("x", "{}") is VakaGirdisi.Bozuk)
    }
}
