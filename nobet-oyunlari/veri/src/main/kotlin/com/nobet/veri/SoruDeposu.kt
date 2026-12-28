package com.nobet.veri

import android.content.Context
import com.nobet.motor.SoruBankasi
import com.nobet.motor.VakaJson

/** Bozuk dosyada null döner; uygulama soru bankası olmadan çalışır. */
fun soruBankasiCoz(metin: String): SoruBankasi? =
    runCatching { VakaJson.decodeFromString<SoruBankasi>(metin) }.getOrNull()?.takeIf { it.hatalar().isEmpty() }

fun soruBankasiYukle(context: Context): SoruBankasi? =
    runCatching { context.assets.open("sorular.json").bufferedReader().use { it.readText() } }.getOrNull()?.let(::soruBankasiCoz)
