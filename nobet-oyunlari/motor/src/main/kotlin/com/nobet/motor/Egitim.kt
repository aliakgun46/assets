package com.nobet.motor

import kotlin.random.Random
import kotlinx.serialization.Serializable

@Serializable data class Sayfa(val baslik: String, val metin: String, val maddeler: List<String> = emptyList(), val gorsel: String? = null)

@Serializable
data class DersSorusu(val soru: String, val dogru: String, val yanlislar: List<String>, val aciklama: String)

/** [ara] ders sırasında, [sinav] seviye testinde ve son sınavda sorulur. Dersin onayı sorularını da kapsar. */
@Serializable
data class Ders(
    val id: String, val baslik: String, val ozet: String, val gorsel: String, val sayfalar: List<Sayfa>,
    val ara: List<DersSorusu>, val sinav: List<DersSorusu>, val kaynak: String, val uzmanOnayi: UzmanOnayi? = null,
)

@Serializable data class DersBolumu(val id: String, val ad: String, val simge: String, val dersler: List<Ders>)

/** Resimdeki bir tehlike. Yeri görselin bölge listesinden [id] ile bulunur. */
@Serializable
data class Tehlike(val id: String, val ad: String, val neden: String, val onlem: String, val yanlislar: List<String>, val aciklama: String, val ders: String)

@Serializable
data class Av(val id: String, val baslik: String, val yer: String, val tehlikeler: List<Tehlike>, val kaynak: String, val uzmanOnayi: UzmanOnayi? = null)

@Serializable
data class Egitim(val surum: Int, val bolumler: List<DersBolumu>, val avlar: List<Av>, /** Vaka kimliği -> önce bitmesi gereken dersler. */ val vakaDersleri: Map<String, List<String>>) {
    val dersler get() = bolumler.flatMap { it.dersler }
    fun ders(id: String) = dersler.find { it.id == id }

    fun hatalar(): List<String> = buildList {
        fun <T> tekil(ne: String, l: List<T>) { if (l.toSet().size != l.size) add("$ne yinelenmiş") }
        val idler = dersler.map { it.id }.toSet()
        tekil("ders", dersler.map { it.id }); tekil("av", avlar.map { it.id })
        dersler.forEach { d ->
            if (d.sayfalar.isEmpty() || d.ara.isEmpty() || d.sinav.isEmpty()) add("${d.id}: sayfa ya da soru eksik")
            if (d.kaynak.isBlank()) add("${d.id}: kaynak yok")
            (d.ara + d.sinav).forEach { s ->
                if (s.yanlislar.size != 3 || (s.yanlislar + s.dogru).toSet().size != 4) add("${d.id}: 4 farklı şık olmalı: ${s.soru}")
                if (listOf(s.soru, s.dogru, s.aciklama).any { it.isBlank() }) add("${d.id}: boş soru alanı")
            }
        }
        avlar.forEach { a ->
            tekil("${a.id} tehlikesi", a.tehlikeler.map { it.id })
            if (a.tehlikeler.isEmpty() || a.kaynak.isBlank()) add("${a.id}: tehlike ya da kaynak yok")
            a.tehlikeler.forEach { t ->
                if (t.ders !in idler) add("${a.id} ${t.id}: ders yok: ${t.ders}")
                if (t.yanlislar.size != 2 || (t.yanlislar + t.onlem).toSet().size != 3) add("${a.id} ${t.id}: 3 farklı önlem olmalı")
            }
        }
        vakaDersleri.forEach { (v, l) -> l.filter { it !in idler }.forEach { add("$v: ders yok: $it") } }
    }
}

data class SikliSoru(val soru: DersSorusu, val siklar: List<String>)
fun DersSorusu.karistir(r: Random) = SikliSoru(this, (yanlislar + dogru).shuffled(r))

/** 100 üzerinden geçme notu ve ilk sınavdan sonraki tekrar hakkı (eğitim yönetmeliği). */
const val GECME_NOTU = 60
const val TEKRAR_HAKKI = 2

enum class SinavTuru { SEVIYE, SON }

data class SinavSorusu(val ders: String, val soru: SikliSoru)

/** Sınavın değişmez durumu. Doğru cevaplar bitene kadar gösterilmez; cevap bitene kadar değiştirilebilir. */
data class Sinav(val tur: SinavTuru, val sorular: List<SinavSorusu>, val cevaplar: Map<Int, String> = emptyMap(), val konum: Int = 0) {
    val simdiki get() = sorular[konum]
    val bitebilir get() = cevaplar.size == sorular.size
    fun cevapla(sik: String) = if (sik in simdiki.soru.siklar) copy(cevaplar = cevaplar + (konum to sik)) else this
    fun git(k: Int) = copy(konum = k.coerceIn(0, sorular.lastIndex))
    fun dogruMu(i: Int) = cevaplar[i] == sorular[i].soru.soru.dogru
    val dogruSayisi get() = sorular.indices.count(::dogruMu)
    /** Aşağı yuvarlanır: 59,9 geçer not olmaz. */
    val not get() = 100 * dogruSayisi / sorular.size
    val gecti get() = not >= GECME_NOTU
    val zayifDersler get() = sorular.indices.filterNot(::dogruMu).map { sorular[it].ders }.toSet()

    companion object {
        /** Her dersten bir soru. Seviye testi hep ilk soruyu, son sınav rastgele birini sorar. */
        fun kur(tur: SinavTuru, dersler: List<Ders>, tohum: Long): Sinav {
            val r = Random(tohum)
            return Sinav(tur, dersler.map { d -> SinavSorusu(d.id, (if (tur == SinavTuru.SEVIYE) d.sinav.first() else d.sinav.random(r)).karistir(r)) }.shuffled(r))
        }
    }
}

/** Tehlike avının değişmez durumu. */
data class AvDurumu(val av: Av, val onlemler: Map<String, List<String>>, val bulunan: List<String> = emptyList(), val secilen: Map<String, String> = emptyMap(), val bosDokunus: Int = 0, val bitti: Boolean = false) {
    /** Bulundu ama önlemi seçilmedi. */
    val bekleyen get() = av.tehlikeler.find { it.id in bulunan && it.id !in secilen }
    val hepsiBulundu get() = bulunan.size == av.tehlikeler.size
    fun dokun(id: String?) = when {
        bitti || bekleyen != null || id != null && id in bulunan -> this
        id == null || av.tehlikeler.none { it.id == id } -> copy(bosDokunus = bosDokunus + 1)
        else -> copy(bulunan = bulunan + id)
    }
    fun onlemSec(o: String): AvDurumu { val t = bekleyen ?: return this; return if (o in onlemler.getValue(t.id)) copy(secilen = secilen + (t.id to o)) else this }
    fun bitir() = if (bekleyen == null) copy(bitti = true) else this
    fun dogruMu(t: Tehlike) = secilen[t.id] == t.onlem
    /** Bulmak ve doğru önlem eşit ağırlıktadır. İlk üç boş dokunuştan sonrakiler ikişer puan düşürür. */
    val puan get(): Int {
        val p = av.tehlikeler.sumOf { (if (it.id in bulunan) 1 else 0) + (if (dogruMu(it)) 1 else 0) }
        return (100 * p / (2 * av.tehlikeler.size) - 2 * (bosDokunus - 3).coerceAtLeast(0)).coerceAtLeast(0)
    }

    companion object {
        fun kur(av: Av, tohum: Long): AvDurumu { val r = Random(tohum); return AvDurumu(av, av.tehlikeler.associate { it.id to (it.yanlislar + it.onlem).shuffled(r) }) }
    }
}
