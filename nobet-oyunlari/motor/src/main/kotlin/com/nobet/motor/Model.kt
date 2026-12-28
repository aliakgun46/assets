package com.nobet.motor

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Vaka dosyalarını okuyan ortak ayar. Bilinmeyen alan hata sayılır, yazım yanlışı gizlenmez. */
val VakaJson = Json { ignoreUnknownKeys = false }

@Serializable
enum class Zorluk(val dususCarpani: Double, val ipucuHakki: Int, val ipucuCezasi: Int) {
    KOLAY(0.7, Int.MAX_VALUE, 0),
    ORTA(1.0, 3, 3),
    ZOR(1.4, 0, 0),
}

/** Bütün alanlar birlikte sağlanmalıdır. Boş koşul her zaman doğrudur. */
@Serializable
data class Kosul(
    val hepsi: List<String> = emptyList(),
    val hicbiri: List<String> = emptyList(),
    /** bar < barAlt */
    val barAlt: Int? = null,
    /** bar >= barUst */
    val barUst: Int? = null,
    val sureMin: Int? = null,
    /** Olgu en az bu kadar vaka saniyesi önce oluşmuş olmalı. */
    val gecen: Map<String, Int> = emptyMap(),
    val zorluklar: List<Zorluk> = emptyList(),
)

@Serializable
data class Etki(
    val bar: Double = 0.0,
    val ekle: List<String> = emptyList(),
    val sil: List<String> = emptyList(),
    val ekip: Int = 0,
)

@Serializable
data class KosulluMetin(val kosul: Kosul = Kosul(), val metin: String)

@Serializable
data class Olcum(
    val id: String,
    val ad: String,
    val birim: String = "",
    /** Bir kez bağlanınca değeri sürekli güncellenir. */
    val canli: Boolean = false,
    val degerler: List<KosulluMetin>,
)

@Serializable
enum class Taraf { SOL, SAG, ALT }

@Serializable
data class Grup(val id: String, val ad: String, val simge: String, val taraf: Taraf, val olcum: String? = null)

@Serializable
data class Islem(
    val id: String,
    val ad: String,
    val grup: String,
    val sure: Int,
    val bolge: String? = null,
    val malzeme: String? = null,
    /** Giriş olgusu oluşmadan da yapılabilir. */
    val disarida: Boolean = false,
    val kosul: Kosul = Kosul(),
    val kosulMesaj: String = "Bu işlem şu an yapılamaz.",
    val sonuc: List<KosulluMetin>,
    val olcumler: List<String> = emptyList(),
    val etki: Etki = Etki(),
    val zorunlu: Boolean = false,
    val guvenlik: Boolean = false,
    /** Zorunlu değil ama ipucu olarak önerilir. */
    val oner: Boolean = false,
    val sira: Int? = null,
    /** İşlem bittiğinde bu koşul sağlanıyorsa zararlı sayılır. */
    val zarar: Kosul? = null,
    val zararAciklama: String = "",
    val zararEtki: Etki = Etki(),
    val tekrar: Int = 1,
    /** Bu işlem yapılınca, adı verilen zorunlu işlem de yapılmış sayılır. */
    val yerine: String? = null,
    val gerekce: String = "",
)

@Serializable
data class Olay(
    val id: String,
    val kosul: Kosul,
    val olasilik: Double = 1.0,
    val metin: String,
    val etki: Etki = Etki(),
)

/** Pozitif değer barı düşürür, negatif değer yükseltir. */
@Serializable
data class DegisimKurali(val kosul: Kosul = Kosul(), val saniyede: Double)

@Serializable
data class Malzeme(val id: String, val ad: String, val onerilen: Boolean = false)

@Serializable
data class TeslimSecenegi(val id: String, val metin: String, val dogru: Boolean = false, val aciklama: String)

@Serializable
data class Teslim(
    val soru: String,
    val aciklama: String,
    val kosul: Kosul = Kosul(),
    val kosulMesaj: String = "Şu an teslim edilemez.",
    val secenekler: List<TeslimSecenegi>,
    /** Sonuç ekranında kararın adı. */
    val ad: String = "Ön tanı",
)

@Serializable
data class UzmanOnayi(val ad: String, val unvan: String, val tarih: String)

@Serializable
data class Vaka(
    val id: String,
    val surum: Int,
    val baslik: String,
    val kategori: String,
    val anons: String,
    val yer: String,
    val kisi: String,
    val ilkBakis: String,
    val sahne: String,
    val baslangicBar: Double,
    val ekip: Int,
    val hedefSure: Int,
    val cantaSiniri: Int,
    val girisOlgusu: String,
    val degisim: List<DegisimKurali>,
    val gruplar: List<Grup>,
    val malzemeler: List<Malzeme>,
    val olcumler: List<Olcum>,
    val islemler: List<Islem>,
    val olaylar: List<Olay>,
    val teslim: Teslim,
    val kaynak: String,
    val uzmanOnayi: UzmanOnayi? = null,
    /** Vaka başlarken zaten var olan durumlar. */
    val baslangicOlgulari: List<String> = emptyList(),
    /** Uygulamanın genel bar adı bu vakaya uymuyorsa. */
    val barAdi: String? = null,
) {
    val taslak get() = uzmanOnayi == null

    /** İçerik hatalarını döndürür. Boş liste vakanın oynanabilir olduğunu gösterir. */
    fun hatalar(): List<String> = buildList {
        fun <T> tekil(ne: String, l: List<T>) { if (l.toSet().size != l.size) add("$ne yinelenmiş") }
        tekil("işlem", islemler.map { it.id }); tekil("olay", olaylar.map { it.id })
        tekil("ölçüm", olcumler.map { it.id }); tekil("grup", gruplar.map { it.id })
        val g = gruplar.map { it.id }.toSet()
        val m = malzemeler.map { it.id }.toSet()
        val o = olcumler.map { it.id }.toSet()
        islemler.forEach { i ->
            if (i.grup !in g) add("${i.id}: grup yok: ${i.grup}")
            if (i.malzeme != null && i.malzeme !in m) add("${i.id}: malzeme yok: ${i.malzeme}")
            i.olcumler.filter { it !in o }.forEach { add("${i.id}: ölçüm yok: $it") }
            if (i.yerine != null && islemler.none { it.id == i.yerine }) add("${i.id}: yerine geçtiği işlem yok: ${i.yerine}")
            if (i.sonuc.isEmpty()) add("${i.id}: sonuç metni yok")
            if (i.sure <= 0) add("${i.id}: süre pozitif olmalı")
            if (i.zarar != null && i.zararAciklama.isBlank()) add("${i.id}: zarar açıklaması yok")
            if ((i.zorunlu || i.guvenlik) && i.gerekce.isBlank()) add("${i.id}: gerekçe yok")
        }
        gruplar.mapNotNull { it.olcum }.filter { it !in o }.forEach { add("grup ölçümü yok: $it") }
        val uretilen = (islemler.flatMap { it.etki.ekle + it.zararEtki.ekle } + olaylar.flatMap { it.etki.ekle } + baslangicOlgulari).toSet()
        val kosullar = islemler.map { it.kosul } + islemler.mapNotNull { it.zarar } +
            islemler.flatMap { i -> i.sonuc.map { it.kosul } } + olaylar.map { it.kosul } +
            degisim.map { it.kosul } + olcumler.flatMap { x -> x.degerler.map { it.kosul } } + teslim.kosul
        kosullar.flatMap { it.hepsi + it.hicbiri + it.gecen.keys }.toSet()
            .filter { it !in uretilen }.forEach { add("hiç oluşmayan olgu: $it") }
        if (girisOlgusu !in uretilen) add("giriş olgusu oluşmuyor")
        if (teslim.secenekler.count { it.dogru } != 1) add("teslimde tek doğru olmalı")
        if (malzemeler.count { it.onerilen } > cantaSiniri) add("önerilen çanta sınırı aşıyor")
        if (degisim.isEmpty()) add("değişim kuralı yok")
        if (ekip < 1 || hedefSure < 1 || baslangicBar !in 1.0..100.0) add("başlangıç değerleri geçersiz")
    }
}
