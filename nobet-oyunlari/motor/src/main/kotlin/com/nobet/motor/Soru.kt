package com.nobet.motor

import kotlin.random.Random
import kotlinx.serialization.Serializable

@Serializable data class Konu(val id: String, val ad: String, val simge: String)

@Serializable
data class Soru(
    val id: String, val konu: String, val soru: String, val dogru: String, val yanlislar: List<String>,
    val aciklama: String, val kaynak: String, val uzmanOnayi: UzmanOnayi? = null,
)

@Serializable
data class SoruBankasi(val surum: Int, val konular: List<Konu>, val sorular: List<Soru>) {
    fun hatalar(): List<String> = buildList {
        sorular.groupBy { it.id }.filter { it.value.size > 1 }.keys.forEach { add("$it: aynı kimlik iki kez") }
        val konuIdleri = konular.map { it.id }.toSet()
        sorular.forEach { s ->
            if (s.konu !in konuIdleri) add("${s.id}: konu yok: ${s.konu}")
            if (s.yanlislar.size != 3) add("${s.id}: 3 yanlış şık olmalı")
            if ((s.yanlislar + s.dogru).toSet().size != s.yanlislar.size + 1) add("${s.id}: aynı şık iki kez")
            if (listOf(s.soru, s.dogru, s.aciklama, s.kaynak).any { it.isBlank() }) add("${s.id}: boş alan")
        }
        konular.forEach { k -> if (sorular.none { it.konu == k.id }) add("${k.id}: sorusu yok") }
    }
}

const val TUR_BOYU = 10

data class TurSorusu(val soru: Soru, val secenekler: List<String>)

/** Bir soru turunun değişmez durumu. [cevaplar] soru sırasıyla verilen şıklardır. */
data class SoruTuru(val ad: String, val konu: String?, val sorular: List<TurSorusu>, val cevaplar: List<String> = emptyList(), val konum: Int = 0) {
    val simdiki get() = sorular[konum]
    val cevap get() = cevaplar.getOrNull(konum)
    val sonSoru get() = konum == sorular.lastIndex
    val dogruSayisi get() = sorular.zip(cevaplar).count { (s, c) -> s.soru.dogru == c }
    val yanlislar get() = sorular.zip(cevaplar).filter { (s, c) -> s.soru.dogru != c }

    /** Her soru bir kez cevaplanır; ikinci dokunuş sonucu değiştirmez. */
    fun cevapla(secenek: String) = if (cevap != null || secenek !in simdiki.secenekler) this else copy(cevaplar = cevaplar + secenek)
    fun sonraki() = if (cevap == null || sonSoru) this else copy(konum = konum + 1)

    companion object {
        /** Önce yanlış yapılanlar, sonra hiç görülmeyenler, en son bilinenler seçilir. */
        fun kur(ad: String, konu: String?, havuz: List<Soru>, dogrular: Set<String>, yanlislar: Set<String>, tohum: Long): SoruTuru {
            val r = Random(tohum)
            val secilen = havuz.shuffled(r).sortedBy { if (it.id in yanlislar) 0 else if (it.id !in dogrular) 1 else 2 }.take(TUR_BOYU)
            return SoruTuru(ad, konu, secilen.shuffled(r).map { TurSorusu(it, (it.yanlislar + it.dogru).shuffled(r)) })
        }
    }
}
