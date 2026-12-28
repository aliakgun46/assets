package com.nobet.veri

import android.content.Context
import androidx.core.content.edit
import com.nobet.motor.*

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

    private fun kume(ad: String): Set<String> = p.getStringSet(ad, null).orEmpty().toSet()

    fun basari(vakaIdleri: List<String>, soruIdleri: Set<String>): Basari {
        val puanlar = vakaIdleri.mapNotNull { id -> enIyi(id)?.let { id to it } }.toMap()
        fun vakalar(ad: String) = kume(ad).filter { it in vakaIdleri }.toSet()
        // Kaybedilen vaka en çok 40 puan alır; üstü, bu kayıtlar tutulmadan önce tamamlanmış demektir.
        val biten = vakalar("vaka_biten") + puanlar.filter { it.value > 40 }.keys
        return Basari(puanlar, vakaIdleri.size, biten, vakalar("vaka_temiz"), vakalar("vaka_guvenli"), vakalar("vaka_ipucusuz"), vakalar("vaka_zor"),
            seri, dogruSorular.count { it in soruIdleri }, soruIdleri.size)
    }

    /** Tamamlanan (kaybedilmeyen) vaka için çağrılır. */
    fun vakaBitti(id: String, z: Zorluk, puan: PuanDokumu) = p.edit {
        fun ekle(ad: String, kosul: Boolean) { if (kosul) putStringSet(ad, kume(ad) + id) }
        ekle("vaka_biten", true)
        ekle("vaka_temiz", puan.zararlar.isEmpty())
        ekle("vaka_guvenli", puan.guvenlik == 10)
        ekle("vaka_ipucusuz", z != Zorluk.KOLAY && puan.ipucuCezasi == 0)
        ekle("vaka_zor", z == Zorluk.ZOR)
    }

    var seri: Seri
        get() = Seri(p.getLong("seri_gun", Long.MIN_VALUE), p.getInt("seri_uzunluk", 0), p.getInt("seri_en_uzun", 0))
        set(v) = p.edit { putLong("seri_gun", v.sonGun); putInt("seri_uzunluk", v.uzunluk); putInt("seri_en_uzun", v.enUzun) }

    /** Kazanılan rozet geri alınmaz. */
    var rozetler: Set<String>
        get() = kume("rozetler")
        set(v) = p.edit { putStringSet("rozetler", v) }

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
