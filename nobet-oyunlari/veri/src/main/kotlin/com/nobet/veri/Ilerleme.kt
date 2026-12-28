package com.nobet.veri

import android.content.Context
import androidx.core.content.edit
import com.nobet.motor.Kayit
import com.nobet.motor.VakaJson

/** Telefonda saklanan ilerleme. Dışarı veri gönderilmez. */
class Ilerleme(context: Context) {
    private val p = context.getSharedPreferences("ilerleme", Context.MODE_PRIVATE)

    fun enIyi(vakaId: String): Int? = p.getInt("puan_$vakaId", -1).takeIf { it >= 0 }

    /** Yeni rekor ise true. */
    fun puanKaydet(vakaId: String, puan: Int): Boolean {
        val rekor = puan > (enIyi(vakaId) ?: -1)
        if (rekor) p.edit { putInt("puan_$vakaId", puan) }
        return rekor
    }

    val dogruSorular: Set<String> get() = p.getStringSet("soru_dogru", null).orEmpty().toSet()
    val yanlisSorular: Set<String> get() = p.getStringSet("soru_yanlis", null).orEmpty().toSet()

    /** Sorunun son cevabı geçerlidir: bilinen soru yanlış yapılırsa yeniden çalışılacaklara döner. */
    fun soruKaydet(id: String, dogru: Boolean) = p.edit {
        putStringSet("soru_dogru", if (dogru) dogruSorular + id else dogruSorular - id)
        putStringSet("soru_yanlis", if (dogru) yanlisSorular - id else yanlisSorular + id)
    }

    var ses: Boolean
        get() = p.getBoolean("ses", true)
        set(v) = p.edit { putBoolean("ses", v) }

    var uyariGoruldu: Boolean
        get() = p.getBoolean("uyari", false)
        set(v) = p.edit { putBoolean("uyari", v) }

    var yarimKalan: Kayit?
        get() = p.getString("kayit", null)?.let { runCatching { VakaJson.decodeFromString<Kayit>(it) }.getOrNull() }
        set(v) = p.edit { if (v == null) remove("kayit") else putString("kayit", VakaJson.encodeToString(Kayit.serializer(), v)) }
}
