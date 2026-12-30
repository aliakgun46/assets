package com.nobet.isg

import android.app.Application
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ApplicationProvider
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.nobet.arayuz.Ekran
import com.nobet.arayuz.OyunVM
import com.nobet.motor.*
import com.nobet.veri.Ilerleme
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@OptIn(com.github.takahirom.roborazzi.ExperimentalRoborazziApi::class)
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = "w390dp-h844dp-xhdpi")
class EkranTest {
    /** Ekran açılmadan önce kayıtları sil; testler birbirini etkilemesin. */
    @get:Rule(order = 0) val temizlik = object : ExternalResource() {
        override fun before() {
            ApplicationProvider.getApplicationContext<Application>().getSharedPreferences("ilerleme", 0).edit().clear().commit()
        }
    }
    @get:Rule(order = 1) val r = createAndroidComposeRule<MainActivity>()
    private val vm get() = ViewModelProvider(r.activity)[OyunVM::class.java]

    private fun cek(ad: String) { r.waitForIdle(); captureScreenRoboImage("build/ekranlar/$ad.png") }
    private fun ilerle(n: Int) { r.runOnUiThread { repeat(n) { vm.tik() } }; r.waitForIdle() }
    private fun yap(vararg id: String) { id.forEach { i -> r.runOnUiThread { vm.islem(i) }; assertNull("$i: ${vm.mesaj}", vm.mesaj); while (vm.durum!!.surenler.isNotEmpty()) ilerle(1) } }

    @Test fun `butun sahneler cizilir`() {
        r.onNodeWithText("Anladım").performClick()
        vm.vakalar.forEach { g ->
            val v = vm.vakaBul(g.id)!!
            r.runOnUiThread { vm.zorluk = Zorluk.KOLAY; vm.yolaCik(v, v.malzemeler.filter { it.onerilen }.map { it.id }.toSet()); vm.ulastin() }
            cek("s-${v.id}-1")
            repeat(400) {
                val o = vm.oyun!!
                val s = o.siradaki().islem
                if (s != null && o.engel(s.id) == null) r.runOnUiThread { vm.islem(s.id) }
                else if (s == null && o.durum.surenler.isEmpty() && !o.bekleyenAdim) return@repeat
                else if (o.durum.sure < 330) r.runOnUiThread { vm.tik() }
            }
            cek("s-${v.id}-2"); Thread.sleep(750); ilerle(1); cek("s-${v.id}-2") // kare geçişi bitsin; test ortamında animasyon saati durur
            r.runOnUiThread { vm.anaya() }
        }
    }

    private fun dersiBitir(id: String) {
        val e = vm.egitim!!
        r.runOnUiThread { e.dersAc(e.egitim.ders(id)!!) }
        while (vm.ekran == Ekran.DersOku) r.runOnUiThread { e.araSoru?.let { e.araCevapla(it.soru.dogru) }; e.dersIleri() }
    }
    private fun sinaviCoz(dogru: Int) {
        val e = vm.egitim!!
        e.sinav!!.sorular.forEachIndexed { i, s -> r.runOnUiThread { e.sinavGit(i); e.sinavCevapla(if (i < dogru) s.soru.soru.dogru else s.soru.soru.yanlislar[0]) } }
        r.runOnUiThread { e.sinavBitir() }
    }

    @Test fun `seviye testi ders kilit ve vaka`() {
        r.onNodeWithText("Anladım").performClick(); cek("01-ana")
        val e = vm.egitim!!
        r.onNodeWithText("Seviye testine başla").performScrollTo().performClick(); cek("02-seviye")
        sinaviCoz(20); cek("03-seviye-sonu"); assertEquals(80, e.seviyeNotu); assertEquals(5, e.zayif.size); assertTrue(e.siradaki!!.id in e.zayif)
        val v = vm.vakaBul("makine_el")!!
        r.runOnUiThread { vm.anaya() }; r.runOnUiThread { vm.vakaAc(v) }; assertEquals(Ekran.Kilitli(v), vm.ekran); cek("04-kilitli")
        r.runOnUiThread { e.derslerAc() }; cek("05-dersler")
        r.runOnUiThread { e.dersAc(e.egitim.ders("is_ekipmani")!!) }; cek("06-ders")
        val d = e.ders!!; repeat(d.sayfalar.size) { r.runOnUiThread { e.dersIleri() } }
        r.onNodeWithText(d.ara[0].yanlislar[0]).performScrollTo().performClick(); cek("07-ara-yanlis")
        r.runOnUiThread { e.dersIleri() }; assertNotNull("yanlış cevapla geçilmez", e.araSoru)
        r.onNodeWithText(d.ara[0].dogru).performScrollTo().performClick(); cek("08-ara-dogru")
        dersiBitir("is_ekipmani"); dersiBitir("ilkyardim"); cek("09-ders-bitti")
        assertEquals(listOf("makine_el"), (vm.ekran as Ekran.DersBitti).acilanVakalar)
        r.runOnUiThread { vm.anaya() }; cek("10-ana"); r.runOnUiThread { vm.vakaAc(v) }; cek("11-brifing"); assertTrue(vm.ekran is Ekran.Brifing)
        r.runOnUiThread { vm.zorluk = Zorluk.KOLAY; vm.yolaCik(v, v.malzemeler.filter { it.onerilen }.map { it.id }.toSet()) }; cek("12-yol")
        r.runOnUiThread { vm.ulastin() }; cek("13-oyun")
        while (vm.oyun!!.durum.son == Son.SURUYOR && vm.oyun!!.durum.sure < 600) {
            val o = vm.oyun!!; val s = o.siradaki().islem
            if (s != null && o.engel(s.id) == null) r.runOnUiThread { vm.islem(s.id) }
            else if (s == null && o.durum.surenler.isEmpty() && !o.bekleyenAdim && o.teslimEngeli() == null) break
            r.runOnUiThread { vm.tik() }
        }
        cek("14-oyun-son"); r.runOnUiThread { vm.teslimEt("dogru") }; cek("15-sonuc"); assertTrue(vm.ilerleme.enIyi("makine_el")!! >= 90)
    }

    @Test fun `son sinav derslerden sonra acilir ve uc basarisizlik dersleri geri acar`() {
        r.onNodeWithText("Anladım").performClick()
        val e = vm.egitim!!
        r.runOnUiThread { e.sinavAc(SinavTuru.SON) }; assertNull("dersler bitmeden sınav açılmaz", e.sinav)
        e.egitim.dersler.forEach { dersiBitir(it.id) }; assertTrue(e.sinavAcik)
        r.runOnUiThread { vm.anaya() }; cek("20-ana-sinav")
        repeat(3) { r.runOnUiThread { e.sinavAc(SinavTuru.SON) }; sinaviCoz(14); if (it == 0) cek("21-kaldi") }
        assertEquals(56, e.sinavNotu); assertFalse(e.sinavAcik); cek("22-dersler-yeniden")
        e.egitim.dersler.forEach { dersiBitir(it.id) }
        r.runOnUiThread { e.sinavAc(SinavTuru.SON) }; sinaviCoz(15); assertTrue(e.gecti); cek("23-gecti")
    }

    @Test fun `tehlike avlari oynanir`() {
        r.onNodeWithText("Anladım").performClick()
        val e = vm.egitim!!
        r.runOnUiThread { e.avlarAc() }; cek("30-avlar")
        e.egitim.avlar.forEach { a ->
            r.runOnUiThread { e.avAc(a) }; cek("31-${a.id}-0")
            r.runOnUiThread { e.avIpucuVer() }; cek("31-${a.id}-1-ipucu")
            a.tehlikeler.forEachIndexed { i, t ->
                r.runOnUiThread { e.avDokun(t.id) }; if (i == 0) cek("31-${a.id}-2-soru")
                r.runOnUiThread { e.avOnlem(t.onlem) }
            }
            cek("31-${a.id}-3-bitti"); assertEquals(a.id, 100, e.avPuani(a.id))
        }
    }

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.5f) fun `kucuk ekran ve buyuk yazi`() {
        r.onNodeWithText("Anladım").performClick(); cek("40-kucuk-ana")
        val e = vm.egitim!!
        r.runOnUiThread { e.dersAc(e.egitim.ders("yangin")!!) }; cek("41-kucuk-ders")
        r.runOnUiThread { e.sinavAc(SinavTuru.SEVIYE) }; cek("42-kucuk-sinav")
        r.runOnUiThread { e.avAc(e.egitim.avlar[2]) }; cek("43-kucuk-av")
        val v = vm.vakaBul("boya_yangini")!!
        r.runOnUiThread { vm.zorluk = Zorluk.KOLAY; vm.yolaCik(v, emptySet()); vm.ulastin() }; cek("44-kucuk-oyun")
    }
}
