package com.nobet.santiye

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.nobet.arayuz.Gorseller
import com.nobet.arayuz.Sahne
import com.nobet.arayuz.gorselSahne
import com.nobet.arayuz.resimCiz
import com.nobet.motor.OyunDurumu

private val Yerler = mapOf("isci" to "İşçi", "kanal" to "Kanalın içi", "makine" to "Ekskavatör", "aciklik" to "Depo açıklığı", "fan" to "Temiz hava tarafı", "yangin" to "Alev", "cikis" to "Merdiven",
    "iskele" to "Eğik iskele", "yigin" to "Yığın", "yuk" to "Asılı yük", "alt" to "Alttaki alan", "vinc" to "Vinç", "pano" to "Elektrik panosu", "kablo" to "Kablo", "dikme" to "Dikmeler", "doseme" to "Döşeme", "kenar" to "Kenar", "cevre" to "Çevre")

private fun olgu(vararg o: String): (OyunDurumu?) -> Boolean = { d -> d != null && o.any(d::var_) }

/** Vaka dosyasındaki "sahne" alanı bu adlardan biridir. */
val Sahneler: Map<String, Sahne> by lazy {
    val g = Gorseller.oku()
    fun saha(id: String, parcalar: Map<String, (OyunDurumu?) -> Boolean> = emptyMap(), kare: (OyunDurumu) -> String) =
        id to gorselSahne(id, g.getValue(id), Yerler, kare = kare, parcalar = parcalar)
    mapOf(
        saha("kazi_gocmesi") { d -> if (d.var_("cikti")) "cikti" else if (d.var_("itfaiye")) "destek" else if (d.var_("uzak")) "uzak" else "kotu" },
        saha("kapali_alan_gaz", mapOf("fan" to olgu("fan"))) { d -> if (d.var_("soluyor")) "iyi" else if (d.var_("cikti")) "cikti" else if (d.var_("dur")) "dur" else "kotu" },
        saha("kaynak_yangini") { d -> if (d.var_("sondu")) "sondu" else if (d.var_("yardim")) "bos" else "kotu" },
        saha("iskele_cokmesi") { d -> if (d.var_("cikti")) "cikti" else if (d.var_("uzak")) "guvenli" else "kotu" },
        saha("vinc_yuk") { d -> if (d.var_("indi")) "indi" else if (d.var_("bosaldi") && d.var_("kapali")) "bos" else "kotu" },
        saha("elektrik_carpmasi") { d -> if (d.var_("dondu")) "iyi" else if (d.var_("kesik")) "kesik" else "kotu" },
        saha("kalip_acilmasi") { d -> if (d.var_("coktu_")) "coktu" else if (d.var_("ust") && d.var_("alt")) "bos" else "kotu" },
        saha("cati_kenari") { d -> if (d.var_("indi")) "indi" else if (d.var_("sepet")) "sepet" else if (d.var_("kenar")) "uzak" else "kotu" },
        saha("is_makinesi_yaya") { d -> if (d.var_("ortulu")) "iyi" else if (d.var_("takoz") && d.var_("dur")) "guvenli" else "kotu" },
        saha("sicak_carpmasi") { d -> if (d.var_("sogudu")) "iyi" else if (d.var_("buz")) "buz" else if (d.var_("golge")) "golge" else "kotu" },
    )
}

/** Yola çıkış sahnesi: şantiyeye yavaşça yaklaşılır. */
internal fun DrawScope.yolCiz(z: Float) {
    val k = maxOf(size.width / 360f, size.height / 640f) * (1.02f + .06f * (z / 4f).coerceAtMost(1f))
    withTransform({ translate(size.width / 2 - 180f * k, size.height / 2 - 320f * k); scale(k, k, Offset.Zero) }) { resimCiz("yol", en = 360f, boy = 640f) }
}
