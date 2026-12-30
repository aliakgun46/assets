package com.nobet.arayuz

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.nobet.motor.*
import com.nobet.veri.Ilerleme
import kotlin.random.Random

/** Dersler, sınavlar ve tehlike avının durumu. [git] ekranı değiştirir. */
class EgitimDurumu(val egitim: Egitim, private val kayit: Ilerleme, private val git: (Ekran) -> Unit) {
    private val idler = egitim.dersler.map { it.id }
    var biten by mutableStateOf(kayit.bitenDersler); private set
    var tekrar by mutableStateOf(kayit.tekrarDersler); private set
    var zayif by mutableStateOf(kayit.zayifDersler); private set
    var seviyeNotu by mutableStateOf(kayit.seviyeNotu); private set
    var sinavNotu by mutableStateOf(kayit.sinavNotu); private set
    var basarisiz by mutableStateOf(kayit.sinavBasarisiz); private set

    fun bitti(id: String) = id in biten && id !in tekrar
    val bitenSayisi get() = idler.count(::bitti)
    val dersSayisi get() = idler.size
    /** Önce seviye testinde zayıf çıkan dersler gelir. */
    val siradaki get() = egitim.dersler.filterNot { bitti(it.id) }.let { l -> l.find { it.id in zayif } ?: l.firstOrNull() }
    val sinavAcik get() = siradaki == null
    val gecti get() = (sinavNotu ?: 0) >= GECME_NOTU
    fun eksikDersler(vakaId: String) = egitim.vakaDersleri[vakaId].orEmpty().filter { it !in biten }.mapNotNull(egitim::ders)

    // ---- ders
    var ders by mutableStateOf<Ders?>(null); private set
    var adim by mutableStateOf(0); private set
    /** Ara soruda denenen yanlış şıklar. */
    var denenen by mutableStateOf<Set<String>>(emptySet()); private set
    var cozuldu by mutableStateOf(false); private set
    private var sorular: List<SikliSoru> = emptyList()
    val adimSayisi get() = ders?.let { it.sayfalar.size + sorular.size } ?: 0
    val araSoru get() = ders?.let { sorular.getOrNull(adim - it.sayfalar.size) }

    fun derslerAc() = git(Ekran.Dersler)
    fun dersAc(d: Ders) { ders = d; sorular = d.ara.map { it.karistir(Random) }; adimaGit(0); git(Ekran.DersOku) }
    private fun adimaGit(n: Int) { adim = n; denenen = emptySet(); cozuldu = false }
    fun dersGeri() { if (adim == 0) derslerAc() else adimaGit(adim - 1) }
    fun araCevapla(sik: String) {
        val s = araSoru ?: return
        if (cozuldu) return
        if (sik == s.soru.dogru) cozuldu = true else denenen = denenen + sik
    }
    /** Ara soru doğru cevaplanmadan ilerlenmez. */
    fun dersIleri() {
        val d = ders ?: return
        if (araSoru != null && !cozuldu) return
        if (adim < adimSayisi - 1) { adimaGit(adim + 1); return }
        val once = egitim.vakaDersleri.keys.filter { eksikDersler(it).isNotEmpty() }
        kayit.bitenDersler = biten + d.id; kayit.tekrarDersler = tekrar - d.id; kayit.zayifDersler = zayif - d.id
        biten = kayit.bitenDersler; tekrar = kayit.tekrarDersler; zayif = kayit.zayifDersler
        git(Ekran.DersBitti(d.id, once.filter { eksikDersler(it).isEmpty() }))
    }

    // ---- sınav
    var sinav by mutableStateOf<Sinav?>(null); private set
    fun sinavAc(tur: SinavTuru) {
        if (tur == SinavTuru.SON && !sinavAcik) return
        sinav = Sinav.kur(tur, egitim.dersler, Random.nextLong()); git(Ekran.SinavCoz)
    }
    fun sinavCevapla(sik: String) { sinav = sinav?.cevapla(sik) }
    fun sinavGit(k: Int) { sinav = sinav?.git(k) }
    fun sinavBitir() {
        val s = sinav?.takeIf { it.bitebilir } ?: return
        if (s.tur == SinavTuru.SEVIYE) {
            kayit.seviyeNotu = s.not; kayit.zayifDersler = s.zayifDersler.filter { it !in biten }.toSet()
        } else {
            kayit.sinavNotu = maxOf(s.not, sinavNotu ?: 0)
            if (s.gecti) kayit.sinavBasarisiz = 0
            // Zaten geçmiş olan, denemek için girdiği sınavda dersleri baştan almaz.
            else if (!gecti) {
                if (basarisiz >= TEKRAR_HAKKI) { kayit.sinavBasarisiz = 0; kayit.tekrarDersler = idler.toSet() } else kayit.sinavBasarisiz = basarisiz + 1
            }
        }
        seviyeNotu = kayit.seviyeNotu; zayif = kayit.zayifDersler; sinavNotu = kayit.sinavNotu; basarisiz = kayit.sinavBasarisiz; tekrar = kayit.tekrarDersler
        git(Ekran.SinavSonu)
    }

    // ---- tehlike avı
    var av by mutableStateOf<AvDurumu?>(null); private set
    var avIpucu by mutableStateOf<String?>(null); private set
    fun avPuani(id: String) = kayit.avPuani(id)
    fun avlarAc() = git(Ekran.Avlar)
    fun avAc(a: Av) { av = AvDurumu.kur(a, Random.nextLong()); avIpucu = null; git(Ekran.AvOyna) }
    fun avDokun(id: String?) { av = av?.dokun(id); if (av?.bekleyen != null) avIpucu = null }
    fun avOnlem(o: String) { av = av?.onlemSec(o)?.let { if (it.hepsiBulundu) it.bitir() else it }; avKaydet() }
    fun avBitir() { av = av?.bitir(); avKaydet() }
    fun avIpucuVer() { avIpucu = av?.let { d -> d.av.tehlikeler.firstOrNull { it.id !in d.bulunan }?.id } }
    private fun avKaydet() { av?.takeIf { it.bitti }?.let { kayit.avKaydet(it.av.id, it.puan) } }
}
