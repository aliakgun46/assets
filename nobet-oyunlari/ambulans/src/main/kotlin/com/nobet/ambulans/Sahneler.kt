package com.nobet.ambulans

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import com.nobet.arayuz.Gorseller
import com.nobet.arayuz.Sahne
import com.nobet.arayuz.gorselSahne
import com.nobet.arayuz.resimCiz
import com.nobet.motor.OyunDurumu
import kotlin.math.sin

private val Vucut = mapOf("yuz" to "Yüz", "gogus" to "Göğüs", "kol" to "Kol", "uyluk" to "Uyluk", "bacak" to "Bacaklar")
private val Yaralilar = mapOf("y1" to "Şoför", "y2" to "Genç kadın", "y3" to "Yaşlı adam", "y4" to "Orta yaşlı adam", "y5" to "Öğrenci")

private fun olgu(vararg o: String): (OyunDurumu?) -> Boolean = { d -> d != null && o.any(d::var_) }
private fun yokken(o: String): (OyunDurumu?) -> Boolean = { d -> d?.var_(o) != true }

/** Takılınca hastanın üzerinde görünen ortak malzemeler. */
private val Malzemeler = mapOf("monitor" to olgu("monitor"), "damar" to olgu("damar"), "maske" to olgu("maske", "nebul", "nebul1"))
private const val DUZELDI = 75.0

/** Vaka dosyasındaki "sahne" alanı bu adlardan biridir. */
val Sahneler: Map<String, Sahne> by lazy {
    val g = Gorseller.oku()
    fun hasta(id: String, parcalar: Map<String, (OyunDurumu?) -> Boolean> = emptyMap(), oynak: Set<String> = emptySet(), kare: (OyunDurumu) -> String) =
        id to gorselSahne(id, g.getValue(id), Vucut, kare = kare, parcalar = parcalar + Malzemeler, oynak = oynak)
    mapOf(
        hasta("ari_sokmasi", mapOf("ari" to yokken("cevre")), setOf("ari")) { d -> if (d.var_("arrest") || d.bar < 28) "kapali" else if (d.bar >= DUZELDI) "iyi" else "kotu" },
        hasta("halisaha_arrest", mapOf("ped" to olgu("ped"), "balon" to olgu("solutma"))) { d -> if (d.var_("rosc")) "iyi" else if (d.var_("ped")) "ped" else "kotu" },
        hasta("gogus_agrisi") { d -> if (d.bar >= DUZELDI) "iyi" else "kotu" },
        hasta("spor_hipoglisemi") { d -> if (d.var_("bilinc_acildi")) "iyi" else "kotu" },
        hasta("astim_atagi") { d -> if (d.bar >= DUZELDI) "iyi" else "kotu" },
        hasta("otobus_nobet", mapOf("bas" to olgu("bas"))) { d -> if (d.var_("nobet_durdu")) "iyi" else "kotu" },
        hasta("kahvalti_inme") { "kotu" },
        hasta("motosiklet_kanama", mapOf("turnike" to olgu("turnike"), "ortu" to olgu("ortu"), "kask" to yokken("kask_cikti"))) { d -> if (d.var_("kask_cikti") && d.bar >= DUZELDI) "iyi" else "kotu" },
        hasta("soba_zehirlenmesi") { d -> if (!d.var_("disari")) "kotu" else if (d.bar >= DUZELDI) "iyi" else "disari" },
        "minibus_triyaj" to gorselSahne("minibus_triyaj", g.getValue("minibus_triyaj"), Yaralilar, ustune = { d, alanlar -> triyajKartlari(d, alanlar) }),
    )
}

/** Yola çıkış sahnesi: araca yavaşça yaklaşılır, tepe ışıkları yavaş yanıp söner. */
internal fun DrawScope.yolCiz(z: Float) {
    val k = maxOf(size.width / 360f, size.height / 640f) * (1.02f + .05f * (z / 4f).coerceAtMost(1f))
    withTransform({ translate(size.width / 2 - 180f * k, size.height / 2 - 320f * k + sin(z * 13f) * .5f * k); scale(k, k, Offset.Zero) }) {
        resimCiz("yol", en = 360f, boy = 640f)
        for ((x, hiz) in listOf(130f to 0f, 247f to 3.14f)) {
            val o = Offset(x, 243f); val r = 70f
            drawCircle(Brush.radialGradient(listOf(Color(0xFF5AA8FF).copy(alpha = .30f + .30f * sin(z * 5f + hiz)), Color.Transparent), o, r), r, o)
        }
    }
}

private val KartRenkleri = mapOf("kirmizi" to Color(0xFFE0313A), "sari" to Color(0xFFF5C332), "yesil" to Color(0xFF38A65A), "siyah" to Color(0xFF17191F))

/** Bakılan yaralıda beyaz, triyajı yapılanda rengiyle kart görünür. */
private fun DrawScope.triyajKartlari(d: OyunDurumu?, alanlar: Map<String, Rect>) = alanlar.forEach { (y, a) ->
    val renk = KartRenkleri.entries.firstOrNull { d?.var_("${y}_${it.key}") == true }?.value ?: if (d?.var_("${y}_bak") == true) Color.White else return@forEach
    val k = Offset(a.center.x - 11f, a.center.y - 15f)
    drawRoundRect(Color(0x66000000), k + Offset(1.5f, 2.5f), Size(22f, 30f), CornerRadius(3f))
    drawRoundRect(renk, k, Size(22f, 30f), CornerRadius(3f)); drawCircle(Color.White, 2.4f, k + Offset(11f, 5f)); drawCircle(Color(0xFF17191F), 1.2f, k + Offset(11f, 5f))
}
