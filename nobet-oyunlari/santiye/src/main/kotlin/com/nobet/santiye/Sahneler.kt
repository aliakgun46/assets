package com.nobet.santiye

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.nobet.arayuz.Gorseller
import com.nobet.arayuz.Sahne
import com.nobet.arayuz.gorselSahne
import com.nobet.arayuz.resimCiz
import com.nobet.motor.OyunDurumu

private val Yerler = mapOf("isci" to "İşçi", "kanal" to "Kanalın içi", "kenar" to "Kanal kenarı", "makine" to "Ekskavatör", "aciklik" to "Depo açıklığı", "fan" to "Temiz hava tarafı", "yangin" to "Alev", "cikis" to "Merdiven")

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
    )
}

/** Yola çıkış sahnesi: şantiyeye yavaşça yaklaşılır. */
internal fun DrawScope.yolCiz(z: Float) {
    val k = maxOf(size.width / 360f, size.height / 640f) * (1.02f + .06f * (z / 4f).coerceAtMost(1f))
    withTransform({ translate(size.width / 2 - 180f * k, size.height / 2 - 320f * k); scale(k, k, Offset.Zero) }) { resimCiz("yol", en = 360f, boy = 640f) }
}
