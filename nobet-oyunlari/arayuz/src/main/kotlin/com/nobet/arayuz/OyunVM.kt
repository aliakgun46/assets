package com.nobet.arayuz

import android.app.Application
import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.foundation.ScrollState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.nobet.motor.*
import com.nobet.veri.Ilerleme
import com.nobet.veri.VakaGirdisi
import com.nobet.veri.egitimYukle
import com.nobet.veri.kutuphaneYukle
import com.nobet.veri.soruBankasiYukle
import com.nobet.veri.vakalariYukle
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate
import kotlin.random.Random

sealed interface Ekran {
    data object Ana : Ekran
    data class Brifing(val vaka: Vaka) : Ekran
    data class Hazirlik(val vaka: Vaka) : Ekran
    data object Yol : Ekran
    data object Oyun : Ekran
    data object Sorular : Ekran
    data object Kutuphane : Ekran
    data class MaddeOku(val id: String, val geri: Ekran) : Ekran
    data object Gelisim : Ekran
    data object Soru : Ekran
    data object TurSonu : Ekran
    data object Dersler : Ekran
    data object DersOku : Ekran
    data class DersBitti(val dersId: String, val acilanVakalar: List<String>) : Ekran
    data object SinavCoz : Ekran
    data object SinavSonu : Ekran
    data object Avlar : Ekran
    data object AvOyna : Ekran
    data class Kilitli(val vaka: Vaka) : Ekran
    data class Sonuc(val puan: PuanDokumu, val rekor: Boolean, val yeni: Yenilik = Yenilik()) : Ekran
}

/** Vaka ya da soru turu sonunda kutlanacaklar. */
data class Yenilik(val rutbe: Int? = null, val rozetler: List<Rozet> = emptyList(), val seri: Int? = null)

/** Ekrandaki vaka saati gerçek sürenin 3 katı hızla akar. */
private const val TIK_MS = 1000L / 3
private const val YANLISLAR = "yanlislar"

class OyunVM(app: Application) : AndroidViewModel(app) {
    val ilerleme = Ilerleme(app)
    val vakalar: List<VakaGirdisi> = vakalariYukle(app)
    val sorular: SoruBankasi? = soruBankasiYukle(app)
    val kutuphane: Kutuphane? = kutuphaneYukle(app)
    val egitim: EgitimDurumu? = egitimYukle(app)?.let { EgitimDurumu(it, ilerleme) { e -> ekran = e } }
    var arama by mutableStateOf("")
    val kutuphaneKaydir = ScrollState(0)

    /** Testler günü buradan değiştirir. */
    var takvim: () -> Long = { LocalDate.now().toEpochDay() }
    var bugun by mutableStateOf(takvim()); private set
    private val hazirIdler = vakalar.filterIsInstance<VakaGirdisi.Hazir>().map { it.id }
    private val soruIdler = sorular?.sorular.orEmpty().map { it.id }.toSet()
    var basari by mutableStateOf(ilerleme.basari(hazirIdler, soruIdler)); private set
    var rozetler by mutableStateOf(ilerleme.rozetler); private set
    var turYeniligi by mutableStateOf(Yenilik()); private set
    val gunluk get() = gununVakasi(hazirIdler, bugun)?.let(::vakaBul)?.takeIf(::acik)
    /** Eğitimi olan uygulamada vaka, dersleri bitince açılır. */
    fun acik(v: Vaka) = egitim?.eksikDersler(v.id).isNullOrEmpty()
    /** Gece yarısını aşan nöbet, başladığı günün vakası sayılır. */
    private var baslangicGunu = bugun

    var ekran by mutableStateOf<Ekran>(Ekran.Ana); private set
    var durum by mutableStateOf<OyunDurumu?>(null); private set
    var oyun: Oyun? = null; private set
    var duraklatildi by mutableStateOf(false); private set
    var gorunur by mutableStateOf(false); private set
    /** İşlem menüsünde saat işler; ipucu, uyarı ve teslim sorusu okunurken durur. */
    var teslimSoruluyor by mutableStateOf(false); private set
    var mesaj by mutableStateOf<String?>(null); private set
    var zorluk by mutableStateOf(Zorluk.KOLAY)
    var ses by mutableStateOf(ilerleme.ses); private set
    var uyariGoruldu by mutableStateOf(ilerleme.uyariGoruldu); private set
    var tur by mutableStateOf<SoruTuru?>(null); private set
    var dogruSorular by mutableStateOf(ilerleme.dogruSorular); private set
    var yanlisSorular by mutableStateOf(ilerleme.yanlisSorular); private set
    var yarimKalan by mutableStateOf(gecerliKayit()); private set

    val saatIsliyor get() = gorunur && ekran == Ekran.Oyun && !duraklatildi && !teslimSoruluyor && mesaj == null

    private var ton: ToneGenerator? = null
    private var vurus = 0.0

    init {
        viewModelScope.launch { while (true) { delay(TIK_MS); if (saatIsliyor) tik() } }
    }

    private fun gecerliKayit(): Kayit? = ilerleme.yarimKalan?.takeIf { k ->
        vakalar.any { it is VakaGirdisi.Hazir && it.vaka.id == k.vakaId && it.vaka.surum == k.surum }
    }

    fun vakaBul(id: String) = vakalar.firstNotNullOfOrNull { (it as? VakaGirdisi.Hazir)?.vaka?.takeIf { v -> v.id == id } }

    fun tik() {
        val o = oyun ?: return
        o.tik()
        durum = o.durum
        bip(o.durum)
        if (o.durum.sure % 10 == 0) kaydet()
        if (o.durum.son != Son.SURUYOR) bitir()
    }

    private fun bip(d: OyunDurumu) {
        val nabiz = d.olculen["nabiz"]?.toIntOrNull() ?: return
        if (!ses) return
        vurus += nabiz / 60.0 * TIK_MS / 1000
        if (vurus >= 1) {
            vurus %= 1.0
            // Ses aygıtı yoksa oyun sessiz sürer.
            if (ton == null) ton = runCatching { ToneGenerator(AudioManager.STREAM_MUSIC, 35) }.getOrNull()
            ton?.startTone(ToneGenerator.TONE_PROP_BEEP, 60)
        }
    }

    fun gorunurluk(v: Boolean) {
        gorunur = v
        if (v) gunuYenile()
        if (!v) kaydet()
    }

    private fun kaydet() {
        val o = oyun ?: return
        if (ekran == Ekran.Oyun && o.durum.son == Son.SURUYOR) ilerleme.yarimKalan = o.kayit()
    }

    fun gunuYenile() { bugun = takvim() }
    fun sesDegistir() { ses = !ses; ilerleme.ses = ses }
    fun uyariyiKapat() { uyariGoruldu = true; ilerleme.uyariGoruldu = true }
    fun duraklat(v: Boolean) { duraklatildi = v }
    fun mesajiKapat() { mesaj = null }

    fun anaya() {
        kaydet()
        oyun = null; durum = null; duraklatildi = false; teslimSoruluyor = false; mesaj = null
        yarimKalan = gecerliKayit()
        gunuYenile()
        ekran = Ekran.Ana
    }

    fun vakaAc(v: Vaka) { ekran = if (acik(v)) Ekran.Brifing(v) else Ekran.Kilitli(v) }
    fun hazirlik(v: Vaka) { ekran = Ekran.Hazirlik(v) }

    fun yolaCik(v: Vaka, canta: Set<String>) {
        kayitSil(); gunuYenile()
        oyunuKur(Oyun(v, zorluk, canta, Random.nextLong()))
        ekran = Ekran.Yol
    }

    fun ulastin() { if (ekran == Ekran.Yol) ekran = Ekran.Oyun }

    fun devamEt() {
        val k = yarimKalan ?: return
        val o = vakaBul(k.vakaId)?.let { Oyun.surdur(it, k) }
        if (o == null) { kayitSil(); return }
        zorluk = o.zorluk
        oyunuKur(o)
        duraklatildi = true
        ekran = Ekran.Oyun
    }

    fun kayitSil() { ilerleme.yarimKalan = null; yarimKalan = null }

    private fun oyunuKur(o: Oyun) { baslangicGunu = bugun; oyun = o; durum = o.durum; duraklatildi = false; teslimSoruluyor = false; mesaj = null; vurus = 0.0 }

    fun islem(id: String) {
        val o = oyun ?: return
        mesaj = (o.baslat(id) as? Baslatma.Olmadi)?.neden
        durum = o.durum
    }

    fun ipucuAl() {
        val o = oyun ?: return
        mesaj = o.ipucu()?.metin ?: if (o.zorluk == Zorluk.ZOR) "Zor seviyede ipucu yok." else "İpucu hakkın bitti."
        durum = o.durum
    }

    fun teslimSor() {
        val e = oyun?.teslimEngeli()
        if (e != null) mesaj = e else teslimSoruluyor = true
    }
    fun teslimVazgec() { teslimSoruluyor = false }
    fun teslimEt(id: String) {
        val o = oyun ?: return
        if (o.teslimEt(id)) { durum = o.durum; bitir() }
    }

    fun bilinen(s: List<Soru>) = s.count { it.id in dogruSorular }
    fun sorulariAc() { tur = null; ekran = Ekran.Sorular }

    /** [konu] null ise bütün konulardan, [YANLISLAR] ise yalnızca yanlış yapılanlardan soru gelir. */
    fun turBaslat(konu: String?) {
        val b = sorular ?: return
        val havuz = when (konu) { null -> b.sorular; YANLISLAR -> b.sorular.filter { it.id in yanlisSorular }; else -> b.sorular.filter { it.konu == konu } }
        if (havuz.isEmpty()) { sorulariAc(); return }
        val ad = when (konu) { null -> "Karışık"; YANLISLAR -> "Yanlışlarım"; else -> b.konular.first { it.id == konu }.ad }
        tur = SoruTuru.kur(ad, konu, havuz, dogruSorular, yanlisSorular, Random.nextLong())
        ekran = Ekran.Soru
    }
    fun yanlislariCalis() = turBaslat(YANLISLAR)

    fun soruCevapla(secenek: String) {
        val t = tur ?: return
        val yeni = t.cevapla(secenek)
        if (yeni === t) return
        tur = yeni
        if (t.cevaplar.isEmpty()) turYeniligi = Yenilik()
        ilerleme.soruKaydet(t.simdiki.soru.id, secenek == t.simdiki.soru.dogru)
        dogruSorular = ilerleme.dogruSorular; yanlisSorular = ilerleme.yanlisSorular
        val y = yenile()
        turYeniligi = turYeniligi.copy(rozetler = turYeniligi.rozetler + y.rozetler)
    }

    fun sonrakiSoru() {
        val t = tur ?: return
        if (t.sonSoru && t.cevap != null) ekran = Ekran.TurSonu else tur = t.sonraki()
    }

    fun kutuphaneAc() { ekran = Ekran.Kutuphane }
    fun gelisimAc() { ekran = Ekran.Gelisim }
    fun maddeAc(id: String) { ekran = Ekran.MaddeOku(id, ekran) }
    fun maddedenDon(e: Ekran.MaddeOku) { ekran = e.geri }

    /** Kayıtlardan rütbe ve rozetleri yeniden hesaplar, yeni kazanılanları döndürür. */
    private fun yenile(): Yenilik {
        val eski = basari.rutbe
        basari = ilerleme.basari(hazirIdler, soruIdler)
        val yeni = rozetler(basari).filter { it.id !in rozetler && it.kazanildi(basari) }
        if (yeni.isNotEmpty()) { ilerleme.rozetler = rozetler + yeni.map { it.id }; rozetler = ilerleme.rozetler }
        return Yenilik(basari.rutbe.takeIf { it > eski }, yeni)
    }

    private fun bitir() {
        val o = oyun ?: return
        teslimSoruluyor = false
        kayitSil()
        val p = o.puanla()
        val rekor = ilerleme.puanKaydet(o.vaka.id, p.toplam)
        var seri: Int? = null
        if (!p.kayip) {
            ilerleme.vakaBitti(o.vaka.id, o.zorluk, p)
            val once = ilerleme.seri
            if (o.vaka.id == gununVakasi(hazirIdler, baslangicGunu) && !once.bugunBitti(baslangicGunu)) {
                ilerleme.seri = once.isle(baslangicGunu); seri = ilerleme.seri.uzunluk
            }
        }
        ekran = Ekran.Sonuc(p, rekor && !p.kayip, yenile().copy(seri = seri))
    }

    override fun onCleared() { ton?.release() }
}
