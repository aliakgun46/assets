package com.nobet.ambulans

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

    private fun oyunaGir(z: Zorluk = Zorluk.KOLAY) {
        if (!vm.uyariGoruldu) r.onNodeWithText("Anladım").performClick()
        r.runOnUiThread {
            val v = vm.vakaBul("ari_sokmasi")!!
            vm.zorluk = z; vm.yolaCik(v, v.malzemeler.filter { it.onerilen }.map { it.id }.toSet()); vm.ulastin()
        }
        r.waitForIdle()
    }

    @Test fun `uyaridan sonuca tam akis`() {
        cek("00-uyari")
        r.onNodeWithText("Anladım").performClick()
        cek("01-ana")
        r.onAllNodesWithText("Piknikte arı sokması")[0].performClick()
        cek("02-anons")
        r.onNodeWithText("Yola çık").performClick()
        r.waitForIdle()
        if (vm.ekran == Ekran.Yol) { cek("03-yol"); r.runOnUiThread { vm.ulastin() } }
        cek("04-varis")
        r.onNodeWithText("Olay yeri").performClick()
        cek("05-olay-yeri-menusu")
        r.onNodeWithText("Eldiven, maske ve gözlük tak").performClick()
        ilerle(8)
        yap("cevre", "yaklas", "birincil", "adrenalin")
        yap("oksijen", "bacak", "monitor", "tansiyon", "igne", "damar")
        r.runOnUiThread { vm.islem("sivi"); vm.islem("ses") }; ilerle(6)
        cek("07-mudahale")
        while (vm.durum!!.surenler.isNotEmpty()) ilerle(1)
        yap("nebul", "oyku")
        cek("08-toparladi")
    }

    @Test fun `ilac menusu ve ipucu`() {
        oyunaGir()
        yap("kkd", "cevre", "yaklas")
        r.runOnUiThread { vm.ipucuAl() }; cek("15-ipucu")
        assertFalse(vm.saatIsliyor)
        r.onNodeWithText("Tamam").performClick()
        assertTrue(vm.saatIsliyor)
        r.onNodeWithText("İlaç").performClick(); cek("06-ilac-menusu")
        r.onNodeWithText("Adrenalin 0,5 mg kas içine, uyluk dış yan").performClick()
        r.waitForIdle()
        assertEquals("adrenalin", vm.durum!!.surenler.single().islem.id)
    }

    /** Her sahne başlangıçta ve müdahale ortasında çizilir. */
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
            cek("s-${v.id}-2")
            r.runOnUiThread { vm.anaya() }
        }
    }

    @Test fun `soru bankasi turu`() {
        r.onNodeWithText("Anladım").performClick()
        r.onNodeWithText("Soru bankası").performScrollTo(); cek("20-ana-soru")
        r.onNodeWithText("Soru bankası").performClick(); cek("21-sorular")
        r.onNodeWithText("Kalp ve dolaşım").performClick()
        r.onNodeWithText("Sonraki soru").assertIsNotEnabled(); cek("22-soru")
        repeat(10) { n ->
            val s = vm.tur!!.simdiki
            r.onNodeWithText(if (n < 2) s.soru.yanlislar[0] else s.soru.dogru).performScrollTo().performClick()
            r.onNodeWithText(s.soru.aciklama).assertExists()
            if (n == 0) cek("23-yanlis"); if (n == 2) cek("24-dogru")
            r.onNodeWithText(if (n == 9) "Sonucu gör" else "Sonraki soru").performClick()
        }
        assertEquals(Ekran.TurSonu, vm.ekran); cek("25-tur-sonu")
        val kayit = Ilerleme(r.activity)
        assertEquals(8, kayit.dogruSorular.size); assertEquals(2, kayit.yanlisSorular.size)
        // Yanlışlar bilinince listeden düşer.
        r.onNodeWithText("Konular").performClick(); cek("26-sorular-ilerleme")
        r.onNodeWithText("Yanlışlarım").performClick()
        assertEquals(kayit.yanlisSorular, vm.tur!!.sorular.map { it.soru.id }.toSet())
        repeat(2) { n -> r.onNodeWithText(vm.tur!!.simdiki.soru.dogru).performScrollTo().performClick(); r.onNodeWithText(if (n == 1) "Sonucu gör" else "Sonraki soru").performClick() }
        assertTrue(kayit.yanlisSorular.isEmpty())
        r.onNodeWithText("Yeni tur").performClick()
        assertEquals(Ekran.Sorular, vm.ekran)
        r.onNodeWithText("Karışık 10 soru").performClick()
        r.waitForIdle(); assertEquals(Ekran.Soru, vm.ekran)
        r.runOnUiThread { r.activity.onBackPressedDispatcher.onBackPressed() }; r.waitForIdle()
        assertEquals(Ekran.Sorular, vm.ekran)
    }

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.5f) fun `soru kucuk ekranda buyuk yaziyla`() {
        r.onNodeWithText("Anladım").performClick()
        r.runOnUiThread { vm.turBaslat("travma") }; cek("27-soru-kucuk")
        r.runOnUiThread { vm.soruCevapla(vm.tur!!.simdiki.soru.yanlislar[0]) }; cek("28-soru-kucuk-yanlis")
    }

    @Test fun `ana ekran oynanan vakalari gosterir`() {
        r.onNodeWithText("Anladım").performClick()
        r.runOnUiThread { vm.ilerleme.puanKaydet("ari_sokmasi", 92); vm.ilerleme.puanKaydet("minibus_triyaj", 48); vm.vakaAc(vm.vakaBul("astim_atagi")!!); }
        r.waitForIdle(); r.runOnUiThread { vm.anaya() }
        cek("16-ana-liste")
        r.onNodeWithText("Minibüs kazası, beş yaralı").performScrollTo(); cek("17-ana-liste-alt")
    }

    @Test fun `teslim ve sonuc`() {
        oyunaGir()
        yap("kkd", "cevre", "yaklas", "birincil", "adrenalin", "bacak", "oksijen", "damar", "sivi", "tansiyon", "monitor", "oyku")
        r.onNodeWithText("Hastaneye naklet").performClick(); cek("09-on-tani")
        r.onNodeWithText("Anafilaktik şok").performClick(); cek("10-sonuc")
        assertTrue((vm.ekran as Ekran.Sonuc).puan.toplam >= 85)
        assertNull(vm.yarimKalan)
    }

    @Test fun `arrest ekrani`() {
        oyunaGir(Zorluk.ORTA)
        yap("yaklas", "monitor")
        while (!vm.durum!!.var_("arrest")) ilerle(1)
        yap("kpr"); cek("11-canlandirma")
        while (vm.durum!!.son == Son.SURUYOR) ilerle(1)
        cek("12-kayip")
        assertFalse((vm.ekran as Ekran.Sonuc).rekor)
    }

    @Test fun `arka planda ve duraklatinca saat durur, sonra ayni yerden surer`() {
        oyunaGir()
        yap("kkd")
        assertTrue(vm.saatIsliyor)
        val once = vm.durum
        r.activityRule.scenario.moveToState(Lifecycle.State.CREATED)
        assertFalse(vm.saatIsliyor)
        val kayit = Ilerleme(ApplicationProvider.getApplicationContext()).yarimKalan!!
        // Süreç ölmüş gibi yeni bir model kur.
        val yeni = OyunVM(ApplicationProvider.getApplicationContext<Application>())
        assertEquals(kayit, yeni.yarimKalan)
        yeni.devamEt()
        assertEquals(once, yeni.durum)
        assertTrue(yeni.duraklatildi)
    }

    @Test @Config(qualifiers = "w360dp-h640dp-xhdpi", fontScale = 1.3f) fun `kucuk ekran ve buyuk yazi`() {
        oyunaGir()
        yap("yaklas", "monitor")
        cek("13-kucuk-ekran")
        r.onNodeWithText("Hastaneye naklet").assertIsDisplayed()
    }

    @Test fun `canta secimi siniri asmaz`() {
        r.onNodeWithText("Anladım").performClick()
        r.runOnUiThread { vm.zorluk = Zorluk.ZOR; vm.hazirlik(vm.vakaBul("ari_sokmasi")!!) }
        listOf("Monitör ve defibrilatör", "Oksijen tüpü ve maskeler", "İlaç çantası", "Damar yolu seti", "Serumlar", "Balon maske").forEach { r.onNodeWithText(it).performScrollTo().performClick() }
        r.onNodeWithText("Atel seti").performScrollTo().assertIsNotEnabled()
        cek("14-canta")
    }
}
