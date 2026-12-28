package com.nobet.motor

import kotlin.math.roundToInt

data class AdimSonucu(val islem: Islem, val yapildi: Boolean, val sure: Int?)
data class ZararSonucu(val ad: String, val aciklama: String)

data class PuanDokumu(
    val toplam: Int,
    val adimlar: Int, val sira: Int, val sure: Int, val teslim: Int, val guvenlik: Int,
    val zararCezasi: Int, val ipucuCezasi: Int,
    val kayip: Boolean,
    val dogruSira: List<AdimSonucu>,
    val zararlar: List<ZararSonucu>,
    val secim: TeslimSecenegi?,
)

internal fun puanHesapla(o: Oyun): PuanDokumu {
    val iyi = o.yapilanlar.filter { !it.zararli }.asReversed()
        .flatMap { y -> listOfNotNull(y.islem.id, y.islem.yerine).map { it to y } }.toMap()
    val zorunlu = o.vaka.islemler.filter { it.zorunlu }
    val guvenlik = o.vaka.islemler.filter { it.guvenlik }
    fun oran(l: List<Islem>) = if (l.isEmpty()) 1.0 else l.count { it.id in iyi }.toDouble() / l.size
    val tamam = oran(zorunlu)

    val sirali = zorunlu.filter { it.sira != null }
    val ciftler = sirali.flatMap { a -> sirali.filter { a.sira!! < it.sira!! }.map { a to it } }
    val siraOrani = if (ciftler.isEmpty()) tamam else ciftler.count { (a, b) ->
        val x = iyi[a.id]?.baslangic; val y = iyi[b.id]?.baslangic
        x != null && y != null && x <= y
    }.toDouble() / ciftler.size

    val hedef = o.vaka.hedefSure.toDouble()
    val hiz = (2 - o.durum.sure / hedef).coerceIn(0.0, 1.0)
    val teslim = if (o.teslimSecimi?.dogru == true) 10 else 0

    val a = (50 * tamam).roundToInt()
    val s = (15 * siraOrani).roundToInt()
    // Hız ancak iş yapıldıysa değerlidir.
    val t = (15 * hiz * tamam).roundToInt()
    val g = (10 * oran(guvenlik)).roundToInt()
    val zararlar = o.yapilanlar.filter { it.zararli }
    val zc = 10 * zararlar.size
    val ic = o.durum.ipucuSayisi * o.zorluk.ipucuCezasi
    val kayip = o.durum.son == Son.KAYIP
    return PuanDokumu(
        (a + s + t + teslim + g - zc - ic).coerceIn(0, if (kayip) 40 else 100),
        a, s, t, teslim, g, zc, ic, kayip,
        (guvenlik + zorunlu).map { AdimSonucu(it, it.id in iyi, iyi[it.id]?.baslangic) },
        zararlar.map { ZararSonucu(it.islem.ad, it.islem.zararAciklama) },
        o.teslimSecimi,
    )
}
