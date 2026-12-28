package com.nobet.veri

import android.content.Context
import com.nobet.motor.Kutuphane
import com.nobet.motor.VakaJson

/** Bozuk dosyada null döner; uygulama kütüphane olmadan çalışır. */
fun kutuphaneCoz(metin: String): Kutuphane? =
    runCatching { VakaJson.decodeFromString<Kutuphane>(metin) }.getOrNull()?.takeIf { it.hatalar().isEmpty() }

fun kutuphaneYukle(context: Context): Kutuphane? =
    runCatching { context.assets.open("kutuphane.json").bufferedReader().use { it.readText() } }.getOrNull()?.let(::kutuphaneCoz)
