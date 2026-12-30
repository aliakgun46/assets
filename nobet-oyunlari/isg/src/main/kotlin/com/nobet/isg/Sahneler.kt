package com.nobet.isg

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.nobet.arayuz.Gorseller
import com.nobet.arayuz.Sahne
import com.nobet.arayuz.gorselSahne
import com.nobet.arayuz.resimCiz
import com.nobet.motor.OyunDurumu

private val Yerler = mapOf("isci" to "Çalışan", "pres" to "Pres", "dugme" to "Acil durdurma", "forklift" to "Forklift", "ates" to "Alev", "tup" to "Söndürücü", "raf" to "Boya rafı", "pano" to "Elektrik panosu",
    "dokulme" to "Dökülen sıvı", "dus" to "Göz yıkama", "merdiven" to "Merdiven", "makine" to "Kesim makinesi", "levha" to "İşaret levhası", "tezgah" to "Kesim tezgâhı", "toz" to "Toz", "koli" to "Koli", "diger" to "Yönetici")

/** Vaka dosyasındaki "sahne" alanı bu adlardan biridir. */
val Sahneler: Map<String, Sahne> by lazy {
    val g = Gorseller.oku()
    fun olay(id: String, kare: (OyunDurumu) -> String) = id to gorselSahne(id, g.getValue(id), Yerler, kare = kare, odak = "isci")
    mapOf(
        olay("makine_el") { d -> if (d.var_("ekip")) "iyi" else if (d.var_("sarildi")) "kesik" else "kotu" },
        olay("forklift_kaza") { d -> if (d.var_("ortulu")) "iyi" else if (d.var_("cevrildi") && d.var_("kontak")) "guvenli" else "kotu" },
        olay("boya_yangini") { d -> if (d.var_("sondu")) "sondu" else "kotu" },
        olay("pano_bakim") { d -> if (d.var_("izlendi")) "iyi" else if (d.var_("kesildi")) "kesik" else "kotu" },
        olay("kimyasal_goz") { d -> if (d.var_("yikandi")) "iyi" else if (d.var_("yikiyor")) "yikama" else "kotu" },
        olay("merdiven_dusme") { d -> if (d.var_("ortulu")) "iyi" else if (d.var_("cevre")) "guvenli" else "kotu" },
        olay("gurultu_makine") { d -> if (d.var_("kabin")) "iyi" else "kotu" },
        olay("toz_kesim") { d -> if (d.var_("emis")) "iyi" else "kotu" },
        olay("bel_incinme") { d -> if (d.var_("araba")) "iyi" else if (d.var_("yatti")) "dinlen" else "kotu" },
        olay("taciz_ofis") { d -> if (d.var_("ayrildi")) "iyi" else "kotu" },
    )
}

/** Yola çıkış sahnesi: fabrika koridoruna yavaşça yaklaşılır. */
internal fun DrawScope.yolCiz(z: Float) {
    val k = maxOf(size.width / 360f, size.height / 640f) * (1.02f + .06f * (z / 4f).coerceAtMost(1f))
    withTransform({ translate(size.width / 2 - 180f * k, size.height / 2 - 320f * k); scale(k, k, Offset.Zero) }) { resimCiz("yol", en = 360f, boy = 640f) }
}
