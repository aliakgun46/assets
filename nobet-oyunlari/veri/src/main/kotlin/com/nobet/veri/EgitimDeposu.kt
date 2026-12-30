package com.nobet.veri

import android.content.Context
import com.nobet.motor.Egitim
import com.nobet.motor.VakaJson

/** Bozuk dosyada null döner; uygulama eğitim olmadan çalışır. */
fun egitimCoz(metin: String): Egitim? =
    runCatching { VakaJson.decodeFromString<Egitim>(metin) }.getOrNull()?.takeIf { it.hatalar().isEmpty() }

fun egitimYukle(context: Context): Egitim? =
    runCatching { context.assets.open("egitim.json").bufferedReader().use { it.readText() } }.getOrNull()?.let(::egitimCoz)
