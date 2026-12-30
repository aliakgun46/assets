package com.nobet.arayuz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.nobet.motor.OyunDurumu

/** Sahne üzerinde dokunulabilen yer. Koordinatlar sahnenin kendi birimindedir. */
data class Bolge(val id: String, val ad: String, val alan: Rect)

/** [simdikiBolgeler] görüntü değişince dokunma yerlerini de değiştirir. [ciz] tuvali [en] x [boy] birim olarak görür. [zaman] saniye cinsindendir ve yalnızca hareket içindir. */
class Sahne(val en: Float, val boy: Float, val bolgeler: List<Bolge>, val kucuk: (DrawScope.() -> Unit)? = null, val simdikiBolgeler: (OyunDurumu) -> List<Bolge> = { bolgeler }, /** Küçük resimde ortalanacak yükseklik. */ val odakY: Float? = null, val ciz: DrawScope.(durum: OyunDurumu?, zaman: Float) -> Unit)

/** Bir sektör uygulamasını ortak ekranlardan ayıran her şey. */
class UygulamaTanimi(
    val ad: String, val slogan: String, val barAdi: String, val uyari: String,
    /** Brifingde ve teslim penceresinde geçen sektör sözleri. */
    val kisiBasligi: String, val geriDon: String, val zorAciklama: String, val ilkIpucu: String,
    val teslimDugmesi: String, val yolMetni: String, val kayipBasligi: String, val teslimBasligi: String,
    val renkler: Renkler, val sahneler: Map<String, Sahne>,
    /** Beş basamak, en alttan en üste. */
    val rutbeler: List<String>,
    val yolSahnesi: DrawScope.(zaman: Float) -> Unit,
)

@Composable
fun NobetUygulamasi(t: UygulamaTanimi, vm: OyunVM) = NobetTema(t.renkler) {
    LifecycleResumeEffect(vm) {
        vm.gorunurluk(true)
        onPauseOrDispose { vm.gorunurluk(false) }
    }
    Box(Modifier.fillMaxSize().background(renk.zemin).safeDrawingPadding()) {
        when (val e = vm.ekran) {
            Ekran.Ana -> AnaEkran(t, vm)
            is Ekran.Brifing -> { BackHandler(onBack = vm::anaya); BrifingEkrani(t, vm, e.vaka) }
            is Ekran.Hazirlik -> { BackHandler { vm.vakaAc(e.vaka) }; HazirlikEkrani(vm, e.vaka) }
            Ekran.Yol -> { BackHandler(onBack = vm::ulastin); YolEkrani(t, vm) }
            Ekran.Oyun -> { BackHandler { vm.duraklat(true) }; OyunEkrani(t, vm) }
            Ekran.Sorular -> { BackHandler(onBack = vm::anaya); vm.sorular?.let { SorularEkrani(vm, it) } }
            Ekran.Soru -> { BackHandler(onBack = vm::sorulariAc); vm.tur?.let { SoruEkrani(vm, it) } }
            Ekran.TurSonu -> { BackHandler(onBack = vm::sorulariAc); vm.tur?.let { TurSonuEkrani(t, vm, it) } }
            Ekran.Kutuphane -> { BackHandler(onBack = vm::anaya); vm.kutuphane?.let { KutuphaneEkrani(vm, it) } }
            is Ekran.MaddeOku -> { BackHandler { vm.maddedenDon(e) }; vm.kutuphane?.maddeler?.find { it.id == e.id }?.let { MaddeEkrani(vm, it) { vm.maddedenDon(e) } } }
            Ekran.Gelisim -> { BackHandler(onBack = vm::anaya); GelisimEkrani(t, vm) }
            Ekran.Dersler -> { BackHandler(onBack = vm::anaya); vm.egitim?.let { DerslerEkrani(vm, it) } }
            Ekran.DersOku -> { BackHandler { vm.egitim?.dersGeri() }; vm.egitim?.let { DersEkrani(it) } }
            is Ekran.DersBitti -> { BackHandler { vm.egitim?.derslerAc() }; vm.egitim?.let { DersBittiEkrani(vm, it, e) } }
            Ekran.SinavCoz -> { vm.egitim?.let { SinavEkrani(vm, it) } }
            Ekran.SinavSonu -> { BackHandler(onBack = vm::anaya); vm.egitim?.let { SinavSonuEkrani(t, vm, it) } }
            Ekran.Avlar -> { BackHandler(onBack = vm::anaya); vm.egitim?.let { AvlarEkrani(vm, it) } }
            Ekran.AvOyna -> { BackHandler { vm.egitim?.avlarAc() }; vm.egitim?.let { AvEkrani(it) } }
            is Ekran.Kilitli -> { BackHandler(onBack = vm::anaya); vm.egitim?.let { KilitliEkrani(vm, it, e.vaka) } }
            is Ekran.Sonuc -> { BackHandler(onBack = vm::anaya); SonucEkrani(t, vm, e) }
        }
    }
    if (!vm.uyariGoruldu) AlertDialog(
        onDismissRequest = {},
        confirmButton = { TextButton(vm::uyariyiKapat) { Metin("Anladım", Yazi.alt, r = renk.ana) } },
        title = { Metin("Başlamadan önce", Yazi.baslik) },
        text = { Metin(t.uyari, Yazi.govde) },
    )
}

fun saat(sn: Int) = "%02d:%02d".format(sn / 60, sn % 60)
