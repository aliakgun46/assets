package com.nobet.motor

import kotlinx.serialization.Serializable
import kotlin.random.Random

/** Çantada olmayan malzemeyi araçtan getirmenin vaka saniyesi. */
const val EKSIK_MALZEME_SURESI = 45

enum class Son { SURUYOR, TESLIM, KAYIP }
enum class KayitTuru { BILGI, IYI, ZARAR, OLAY }

data class Suren(val islem: Islem, val kalan: Int, val toplam: Int)
data class Satir(val sure: Int, val metin: String, val tur: KayitTuru)

data class OyunDurumu(
    val sure: Int = 0,
    val bar: Double,
    val ekip: Int,
    val olgular: Map<String, Int> = emptyMap(),
    val surenler: List<Suren> = emptyList(),
    val olculen: Map<String, String> = emptyMap(),
    val satirlar: List<Satir> = emptyList(),
    val son: Son = Son.SURUYOR,
    val ipucuSayisi: Int = 0,
) {
    val bosEkip get() = (ekip - surenler.size).coerceAtLeast(0)
    fun var_(olgu: String) = olgu in olgular
}

sealed interface Baslatma {
    data class Basladi(val sure: Int, val malzemeEksik: Boolean) : Baslatma
    data class Olmadi(val neden: String) : Baslatma
}

data class Ipucu(val islem: Islem?, val metin: String)

@Serializable
enum class KomutTuru { ISLEM, IPUCU }

@Serializable
data class Komut(val sure: Int, val tur: KomutTuru, val id: String = "")

/** Aynı tohumla komutları yeniden oynatmak aynı durumu verir. */
@Serializable
data class Kayit(
    val vakaId: String, val surum: Int, val zorluk: Zorluk, val canta: Set<String>,
    val tohum: Long, val sure: Int, val komutlar: List<Komut>,
)

internal data class Yapilan(val islem: Islem, val baslangic: Int, val zararli: Boolean)

class Oyun(val vaka: Vaka, val zorluk: Zorluk, canta: Set<String>, val tohum: Long) {
    val canta = canta.toSet()
    private val rastgele = Random(tohum)
    private val islemler = vaka.islemler.associateBy { it.id }
    private val bakilanOlaylar = mutableSetOf<String>()
    private val komutlar = mutableListOf<Komut>()
    private val baslangiclar = mutableMapOf<String, Int>()
    internal val yapilanlar = mutableListOf<Yapilan>()
    internal var teslimSecimi: TeslimSecenegi? = null
        private set

    var durum = OyunDurumu(bar = vaka.baslangicBar, ekip = vaka.ekip, olgular = vaka.baslangicOlgulari.associateWith { 0 })
        private set

    fun saglaniyor(k: Kosul): Boolean = with(durum) {
        k.hepsi.all(::var_) && k.hicbiri.none(::var_) &&
            (k.barAlt == null || bar < k.barAlt) && (k.barUst == null || bar >= k.barUst) &&
            (k.sureMin == null || sure >= k.sureMin) &&
            k.gecen.all { (o, sn) -> olgular[o]?.let { sure - it >= sn } ?: false } &&
            (k.zorluklar.isEmpty() || zorluk in k.zorluklar)
    }

    /** İşlemin yapılamama nedeni; yapılabiliyorsa null. */
    fun engel(id: String): String? {
        val i = islemler[id] ?: return "Bilinmeyen işlem."
        return when {
            durum.son != Son.SURUYOR -> "Vaka bitti."
            durum.surenler.any { it.islem.id == id } -> "Bu işlem zaten sürüyor."
            yapilanlar.count { it.islem.id == id } >= i.tekrar -> "Bu işlem yapıldı."
            !i.disarida && !durum.var_(vaka.girisOlgusu) -> "Önce olay yerini değerlendir ve yaklaş."
            !saglaniyor(i.kosul) -> i.kosulMesaj
            durum.bosEkip == 0 -> "Boşta ekip üyesi yok."
            else -> null
        }
    }

    fun baslat(id: String): Baslatma {
        engel(id)?.let { return Baslatma.Olmadi(it) }
        val i = islemler.getValue(id)
        val eksik = i.malzeme != null && i.malzeme !in canta
        val sure = i.sure + if (eksik) EKSIK_MALZEME_SURESI else 0
        komutlar += Komut(durum.sure, KomutTuru.ISLEM, id)
        baslangiclar[id] = durum.sure
        durum = durum.copy(surenler = durum.surenler + Suren(i, sure, sure))
        if (eksik) yaz("${i.ad}: malzeme çantada yok, araçtan getiriliyor.", KayitTuru.BILGI)
        return Baslatma.Basladi(sure, eksik)
    }

    fun tik() {
        if (durum.son != Son.SURUYOR) return
        durum = durum.copy(sure = durum.sure + 1, surenler = durum.surenler.map { it.copy(kalan = it.kalan - 1) })
        val (biten, suren) = durum.surenler.partition { it.kalan <= 0 }
        durum = durum.copy(surenler = suren)
        biten.forEach { bitir(it.islem) }
        olaylar()
        val hiz = vaka.degisim.firstOrNull { saglaniyor(it.kosul) }?.saniyede ?: 0.0
        barDegis(-if (hiz > 0) hiz * zorluk.dususCarpani else hiz)
        canliOlcumler()
        if (durum.bar <= 0.0) {
            durum = durum.copy(son = Son.KAYIP, surenler = emptyList())
            yaz("Müdahale yetişmedi.", KayitTuru.ZARAR)
        }
    }

    fun teslimEngeli(): String? = when {
        durum.son != Son.SURUYOR -> "Vaka bitti."
        !durum.var_(vaka.girisOlgusu) -> "Önce olay yerini değerlendir ve yaklaş."
        !saglaniyor(vaka.teslim.kosul) -> vaka.teslim.kosulMesaj
        durum.surenler.isNotEmpty() -> "Süren işlemlerin bitmesini bekle."
        else -> null
    }

    fun teslimEt(secenekId: String): Boolean {
        if (teslimEngeli() != null) return false
        teslimSecimi = vaka.teslim.secenekler.firstOrNull { it.id == secenekId } ?: return false
        durum = durum.copy(son = Son.TESLIM)
        return true
    }

    val kalanIpucu get() = (zorluk.ipucuHakki - durum.ipucuSayisi).coerceAtLeast(0)

    fun ipucu(): Ipucu? {
        if (kalanIpucu == 0 || durum.son != Son.SURUYOR) return null
        komutlar += Komut(durum.sure, KomutTuru.IPUCU)
        durum = durum.copy(ipucuSayisi = durum.ipucuSayisi + 1)
        return siradaki()
    }

    /** Yapılmamış ama koşulu henüz oluşmamış zorunlu adım var mı? */
    val bekleyenAdim get() = vaka.islemler.any { i -> i.zorunlu && !tamamlandi(i.id) }

    private fun tamamlandi(id: String) = yapilanlar.any { !it.zararli && (it.islem.id == id || it.islem.yerine == id) }

    /** İpucu hakkı harcamadan sıradaki doğru adım. */
    fun siradaki(): Ipucu {
        val aday = vaka.islemler.firstOrNull { i ->
            (i.zorunlu || i.guvenlik || i.oner) && !tamamlandi(i.id) &&
                (engel(i.id).let { it == null || it == "Boşta ekip üyesi yok." }) &&
                !(i.zarar != null && saglaniyor(i.zarar))
        }
        return when {
            aday != null -> Ipucu(aday, "${aday.ad}. ${aday.gerekce}".trim())
            durum.surenler.isNotEmpty() -> Ipucu(null, "Süren işlemin bitmesini bekle ve değerleri izle.")
            teslimEngeli() != null -> Ipucu(null, "Şu an bekleme zamanı. Değerleri izle, sıradaki adım birazdan açılacak.")
            bekleyenAdim -> Ipucu(null, "Şu an yapılacak yeni adım yok. Biraz izle; durum dengeliyse teslim edebilirsin.")
            else -> Ipucu(null, "Temel adımlar tamam. Değerleri kontrol edip teslim edebilirsin.")
        }
    }

    fun kayit() = Kayit(vaka.id, vaka.surum, zorluk, canta, tohum, durum.sure, komutlar.toList())

    fun puanla(): PuanDokumu = puanHesapla(this)

    private fun bitir(i: Islem) {
        val zararli = i.zarar != null && saglaniyor(i.zarar)
        // Sonuç metni işlemden önceki duruma göre seçilir.
        val metin = i.sonuc.firstOrNull { saglaniyor(it.kosul) }?.metin ?: i.sonuc.last().metin
        yapilanlar += Yapilan(i, baslangiclar.getValue(i.id), zararli)
        if (zararli) {
            yaz("${i.ad}: ${i.zararAciklama}", KayitTuru.ZARAR)
            uygula(i.zararEtki)
        } else {
            yaz(metin, KayitTuru.IYI)
            uygula(i.etki)
        }
        val yeni = i.olcumler.associateWith(::deger)
        durum = durum.copy(olculen = durum.olculen + yeni)
    }

    private fun olaylar() = vaka.olaylar.forEach { o ->
        if (o.id !in bakilanOlaylar && saglaniyor(o.kosul)) {
            bakilanOlaylar += o.id
            if (rastgele.nextDouble() < o.olasilik) {
                yaz(o.metin, KayitTuru.OLAY)
                uygula(o.etki)
            }
        }
    }

    private fun uygula(e: Etki) {
        val yeni = durum.olgular.toMutableMap()
        e.sil.forEach(yeni::remove)
        e.ekle.forEach { yeni[it] = durum.sure }
        durum = durum.copy(olgular = yeni, ekip = (durum.ekip + e.ekip).coerceAtLeast(1))
        barDegis(e.bar)
    }

    private fun barDegis(d: Double) { durum = durum.copy(bar = (durum.bar + d).coerceIn(0.0, 100.0)) }

    private fun deger(id: String): String =
        vaka.olcumler.first { it.id == id }.degerler.firstOrNull { saglaniyor(it.kosul) }?.metin ?: "--"

    private fun canliOlcumler() {
        val canli = vaka.olcumler.filter { it.canli && it.id in durum.olculen }
        if (canli.isNotEmpty()) durum = durum.copy(olculen = durum.olculen + canli.associate { it.id to deger(it.id) })
    }

    private fun yaz(metin: String, tur: KayitTuru) {
        durum = durum.copy(satirlar = durum.satirlar + Satir(durum.sure, metin, tur))
    }

    companion object {
        /** Kayıt başka sürümden geliyorsa ya da vaka bitmişse null. */
        fun surdur(vaka: Vaka, kayit: Kayit): Oyun? {
            if (vaka.id != kayit.vakaId || vaka.surum != kayit.surum) return null
            val o = Oyun(vaka, kayit.zorluk, kayit.canta, kayit.tohum)
            var n = 0
            while (true) {
                while (n < kayit.komutlar.size && kayit.komutlar[n].sure == o.durum.sure) {
                    val k = kayit.komutlar[n++]
                    when (k.tur) {
                        KomutTuru.ISLEM -> if (o.baslat(k.id) is Baslatma.Olmadi) return null
                        KomutTuru.IPUCU -> o.ipucu()
                    }
                }
                if (o.durum.sure >= kayit.sure) break
                o.tik()
                if (o.durum.son != Son.SURUYOR) return null
            }
            return o
        }
    }
}
