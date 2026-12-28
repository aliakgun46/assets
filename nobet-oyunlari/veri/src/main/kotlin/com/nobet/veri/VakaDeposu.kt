package com.nobet.veri

import android.content.Context
import com.nobet.motor.Vaka
import com.nobet.motor.VakaJson

sealed interface VakaGirdisi {
    val id: String
    data class Hazir(val vaka: Vaka) : VakaGirdisi { override val id get() = vaka.id }
    data class Bozuk(override val id: String, val neden: String) : VakaGirdisi
}

fun vakaCoz(dosyaAdi: String, metin: String): VakaGirdisi {
    val vaka = runCatching { VakaJson.decodeFromString<Vaka>(metin) }
        .getOrElse { return VakaGirdisi.Bozuk(dosyaAdi, it.message ?: "okunamadı") }
    val hatalar = vaka.hatalar()
    return if (hatalar.isEmpty()) VakaGirdisi.Hazir(vaka) else VakaGirdisi.Bozuk(dosyaAdi, hatalar.joinToString())
}

fun vakalariYukle(context: Context): List<VakaGirdisi> =
    context.assets.list("vakalar").orEmpty().filter { it.endsWith(".json") }.sorted().map { ad ->
        runCatching { context.assets.open("vakalar/$ad").bufferedReader().use { it.readText() } }
            .fold({ vakaCoz(ad, it) }, { VakaGirdisi.Bozuk(ad, "açılamadı") })
    }
