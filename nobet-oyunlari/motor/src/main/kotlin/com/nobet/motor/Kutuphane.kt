package com.nobet.motor

import java.util.Locale
import kotlinx.serialization.Serializable

enum class BlokTuru { LISTE, SIRALI, TABLO }

/** TABLO satırları "ad|değer" biçimindedir. [ritim] verilirse satırların üstünde monitör eğrisi çizilir. */
@Serializable
data class MaddeBlogu(val ad: String, val satirlar: List<String>, val tur: BlokTuru = BlokTuru.LISTE, val ritim: String? = null, val nabiz: Int = 0)

@Serializable
data class Madde(
    val id: String, val baslik: String, val ozet: String, val bloklar: List<MaddeBlogu>,
    val vakalar: List<String> = emptyList(), val kaynak: String, val uzmanOnayi: UzmanOnayi? = null,
) {
    fun icerir(aranan: String): Boolean {
        val metin = (listOf(baslik, ozet) + bloklar.flatMap { it.satirlar + it.ad }).joinToString(" ").kucuk()
        return aranan.kucuk().split(" ").all { it in metin }
    }
}

private fun String.kucuk() = lowercase(Locale.forLanguageTag("tr"))

@Serializable data class KutuphaneBolumu(val id: String, val ad: String, val simge: String, val maddeler: List<Madde>)

@Serializable
data class Kutuphane(val surum: Int, val bolumler: List<KutuphaneBolumu>) {
    val maddeler get() = bolumler.flatMap { it.maddeler }

    fun hatalar(): List<String> = buildList {
        maddeler.groupBy { it.id }.filter { it.value.size > 1 }.keys.forEach { add("$it: aynı kimlik iki kez") }
        maddeler.forEach { m ->
            if (listOf(m.baslik, m.ozet, m.kaynak).any { it.isBlank() }) add("${m.id}: boş alan")
            if (m.bloklar.isEmpty() || m.bloklar.any { it.satirlar.isEmpty() }) add("${m.id}: boş bölüm")
            m.bloklar.filter { it.tur == BlokTuru.TABLO }.flatMap { it.satirlar }.forEach { if (it.split("|").size != 2) add("${m.id}: tablo satırı bozuk: $it") }
        }
    }
}
