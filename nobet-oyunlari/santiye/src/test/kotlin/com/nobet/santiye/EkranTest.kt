package com.nobet.santiye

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

    @Test fun `vaka bastan sona oynanir`() {
        r.onNodeWithText("Anladım").performClick(); cek("ana")
        val v = vm.vakaBul("kazi_gocmesi")!!
        r.runOnUiThread { vm.vakaAc(v) }; cek("brifing"); r.onNodeWithText("Etkilenen").assertExists()
        r.runOnUiThread { vm.zorluk = Zorluk.KOLAY; vm.yolaCik(v, v.malzemeler.filter { it.onerilen }.map { it.id }.toSet()) }; cek("yol")
        r.runOnUiThread { vm.ulastin() }; cek("oyun-0")
        yap("durdur", "uzak", "yaklas", "ara", "konus"); cek("oyun-1")
        while (vm.oyun!!.durum.son == Son.SURUYOR && vm.oyun!!.durum.sure < 600) {
            val o = vm.oyun!!; val s = o.siradaki().islem
            if (s != null && o.engel(s.id) == null) r.runOnUiThread { vm.islem(s.id) }
            else if (s == null && o.durum.surenler.isEmpty() && !o.bekleyenAdim && o.teslimEngeli() == null) break
            r.runOnUiThread { vm.tik() }
        }
        cek("oyun-2"); r.runOnUiThread { vm.teslimEt("dogru") }; cek("sonuc")
        assertTrue(vm.ekran is Ekran.Sonuc); assertTrue(vm.ilerleme.enIyi("kazi_gocmesi")!! >= 90)
    }

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.5f) fun `kucuk ekran ve buyuk yazi`() {
        r.onNodeWithText("Anladım").performClick(); cek("kucuk-ana")
        val v = vm.vakaBul("kaynak_yangini")!!
        r.runOnUiThread { vm.zorluk = Zorluk.KOLAY; vm.yolaCik(v, emptySet()); vm.ulastin() }; cek("kucuk-oyun")
    }

    @Test fun `soru bankasi turu`() {
        r.onNodeWithText("Anladım").performClick()
        r.onNodeWithText("Soru bankası").performScrollTo(); cek("20-ana-soru")
        r.onNodeWithText("Soru bankası").performClick(); cek("21-sorular")
        r.onNodeWithText("Yüksekte çalışma").performClick(); cek("22-soru")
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
        r.onNodeWithText("Konular").performClick(); r.onNodeWithText("Yanlışlarım").performClick()
        assertEquals(kayit.yanlisSorular, vm.tur!!.sorular.map { it.soru.id }.toSet())
    }

    @Test fun `kutuphane arama madde ve vaka baglantisi`() {
        r.onNodeWithText("Anladım").performClick()
        r.onNodeWithText("Kütüphane").performScrollTo().performClick(); cek("40-kutuphane")
        r.onNodeWithText("Ara").performTextInput("KIVILCIMINDAN")
        r.onNodeWithText("Kaynak kıvılcımından yangın").assertExists(); r.onNodeWithText("Kazı göçmesi").assertDoesNotExist()
        r.runOnUiThread { vm.arama = "" }
        vm.kutuphane!!.maddeler.forEach { m -> r.runOnUiThread { vm.maddeAc(m.id) }; cek("m-${m.id}"); r.runOnUiThread { vm.kutuphaneAc() } }
        // Vaka sonunda ilgili kart önerilir.
        val v = vm.vakaBul("kaynak_yangini")!!
        r.runOnUiThread { vm.zorluk = Zorluk.KOLAY; vm.yolaCik(v, emptySet()); vm.ulastin() }
        while (vm.ekran == Ekran.Oyun) r.runOnUiThread { repeat(20) { vm.tik() } }
        r.onNodeWithText("Kaynak kıvılcımından yangın").assertExists()
        r.onNodeWithText("Kaynak ve kesmeden önce").performScrollTo(); cek("45-sonuc-kutuphane")
    }

    @Test @Config(qualifiers = "w320dp-h568dp-xhdpi", fontScale = 1.5f) fun `soru ve kart kucuk ekranda buyuk yaziyla`() {
        r.onNodeWithText("Anladım").performClick()
        r.runOnUiThread { vm.turBaslat("yuksek") }; r.runOnUiThread { vm.soruCevapla(vm.tur!!.simdiki.soru.yanlislar[0]) }; cek("28-soru-kucuk-yanlis")
        r.runOnUiThread { vm.maddeAc("o_olcu") }; cek("53-kucuk-madde")
    }
}
