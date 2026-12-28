package com.nobet.ambulans

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import com.nobet.arayuz.Bolge
import com.nobet.arayuz.Sahne
import com.nobet.motor.OyunDurumu
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

enum class Sac { KISA, UZUN, KEL, BASORTU }
enum class Desen { CIZGI, DUZ, GOMLEK }

class Kisi(
    val ten: Color, val sac: Color, val sacTuru: Sac = Sac.KISA, val ust: Color, val ust2: Color = Color.White, val desen: Desen = Desen.DUZ,
    val alt: Color, val ayakkabi: Color = Color(0xFFE9E3D6), val etek: Boolean = false, val sakal: Boolean = false, val yasli: Boolean = false,
)

/** Hastanın o anki görünüşü; sahne, oyun durumundan üretir. */
class Hal(
    val bar: Float, val gozKapali: Boolean = false, val dokuntu: Float = 0f, val agizKayik: Boolean = false, val titreme: Boolean = false,
    val oturan: Boolean = false, val elGogus: Boolean = false, val alYanak: Boolean = false, val yaraliBacak: Boolean = false, val kask: Boolean = false,
    val solumuyor: Boolean = false,
)

fun hastaBolgeleri(oturan: Boolean = false) = listOf(
    Bolge("gogus", "Göğüs", Rect(138f, 196f, 222f, 292f)),
    Bolge("kol", "Kol", Rect(224f, 210f, 284f, 350f)),
    Bolge("yuz", "Yüz", Rect(136f, 72f, 224f, 180f)),
    Bolge("uyluk", "Uyluk", if (oturan) Rect(126f, 322f, 234f, 388f) else Rect(130f, 330f, 226f, 412f)),
    Bolge("bacak", "Bacaklar", if (oturan) Rect(130f, 396f, 230f, 520f) else Rect(130f, 420f, 230f, 540f)),
)

internal val Kontur = Color(0xFF2A2030)

internal fun yol(f: Path.() -> Unit) = Path().apply(f)

internal fun DrawScope.dolgu(p: Path, c: Color, k: Float = 2.2f) {
    drawPath(p, c)
    drawPath(p, Kontur, style = Stroke(k, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

internal fun DrawScope.oval(c: Color, x: Float, y: Float, rx: Float, ry: Float, kontur: Boolean = false) {
    drawOval(c, Offset(x - rx, y - ry), Size(rx * 2, ry * 2))
    if (kontur) drawOval(Kontur, Offset(x - rx, y - ry), Size(rx * 2, ry * 2), style = Stroke(2.2f))
}

internal fun DrawScope.hortum(c: Color, k: Float, f: Path.() -> Unit) = drawPath(yol(f), c, style = Stroke(k, cap = StrokeCap.Round))

/** Hastayı tepeden ya da otururken karşıdan gösteren, duruma göre değişen katmanlı çizim. 360 x 560 birim. */
internal fun DrawScope.hasta(d: OyunDurumu?, z: Float, k: Kisi, h: Hal) {
    if (h.titreme) translate(sin(z * 31f) * 2.4f, sin(z * 23f) * 1.6f) { govde(d, z, k, h) } else govde(d, z, k, h)
}

private fun DrawScope.govde(d: OyunDurumu?, z: Float, k: Kisi, h: Hal) {
    fun v(o: String) = d?.var_(o) == true
    val bar = h.bar
    val arrest = h.solumuyor
    // Kan dolaşımı bozuldukça ten soluklaşır.
    val saglik = (bar / 100f).coerceIn(0f, 1f)
    val ten = lerp(lerp(k.ten, Color(0xFFBFB4B4), .55f), k.ten, (saglik * 1.3f).coerceAtMost(1f))
    val tenGolge = lerp(ten, Color(0xFF8A4E3C), .28f)
    val dokuntu = h.dokuntu
    val nefes = if (arrest) 0f else sin(z * 2 * PI.toFloat() * (if (bar < 60) .55f else .32f)) * 1.6f

    // Bacaklar
    val kalkik = v("bacak") && !h.oturan
    val ayak = if (kalkik) 478f else if (h.oturan) 500f else 516f
    if (kalkik) {
        drawRoundRect(Color(0xFFD9772B), Offset(112f, 424f), Size(136f, 58f), CornerRadius(12f))
        drawRoundRect(Kontur, Offset(112f, 424f), Size(136f, 58f), CornerRadius(12f), style = Stroke(2.2f))
        drawRect(Color(0xFFFFE9C9), Offset(112f, 446f), Size(136f, 7f))
    }
    val pant = k.alt
    val pantGolge = lerp(pant, Color.Black, .22f)
    if (h.yaraliBacak) {
        val g = if (v("turnike")) 1f else 1f + (d?.sure ?: 0).coerceAtMost(150) / 200f
        oval(Color(0xFF8E1B22), 238f, 420f, 34f * g, 24f * g); oval(Color(0xFFB3252C), 232f, 416f, 22f * g, 14f * g)
    }
    for (s in listOf(-1f, 1f)) {
        val x = 180f
        dolgu(yol {
            moveTo(x + s * 2, 330f); lineTo(x + s * 45, 324f)
            cubicTo(x + s * 50, 380f, x + s * 46, 430f, x + s * 40, ayak - 12)
            lineTo(x + s * 14, ayak - 12)
            cubicTo(x + s * 12, 440f, x + s * 5, 390f, x + s * 2, 346f); close()
        }, pant)
        hortum(pantGolge, 2f) { moveTo(x + s * 22, 360f); cubicTo(x + s * 26, 400f, x + s * 26, 430f, x + s * 25, ayak - 20) }
        dolgu(yol {
            moveTo(x + s * 13, ayak - 14); lineTo(x + s * 42, ayak - 14)
            cubicTo(x + s * 50, ayak + 8, x + s * 46, ayak + 24, x + s * 32, ayak + 24)
            cubicTo(x + s * 16, ayak + 24, x + s * 11, ayak + 6, x + s * 13, ayak - 14); close()
        }, k.ayakkabi)
        hortum(lerp(k.ayakkabi, Color(0xFF7A2E28), .6f), 3f) { moveTo(x + s * 19, ayak - 2); lineTo(x + s * 39, ayak - 2) }
    }
    if (k.etek) {
        val alt = if (h.oturan) 440f else 452f
        dolgu(yol { moveTo(132f, 322f); lineTo(228f, 322f); cubicTo(238f, 370f, 240f, 410f, 242f, alt); cubicTo(210f, alt + 8, 150f, alt + 8, 118f, alt); cubicTo(120f, 410f, 122f, 370f, 132f, 322f); close() }, pant)
        for (x in listOf(156f, 180f, 204f)) hortum(pantGolge, 2f) { moveTo(x, 344f); lineTo(180f + (x - 180f) * 1.3f, alt - 8) }
    }
    if (h.oturan) {
        // Dizler öne gelir: uyluk kısalır, diz çizgisi belirginleşir.
        for (s in listOf(-1f, 1f)) { hortum(pantGolge, 2.6f) { moveTo(180f + s * 10, 392f); cubicTo(180f + s * 18, 402f, 180f + s * 36, 402f, 180f + s * 46, 390f) } }
    }
    if (h.yaraliBacak) {
        dolgu(yol { moveTo(204f, 392f); lineTo(222f, 400f); lineTo(214f, 418f); lineTo(200f, 412f); close() }, Color(0xFF9E1F26))
        if (v("baski") && !v("turnike")) { drawRoundRect(Color(0xFFF4F1EA), Offset(194f, 388f), Size(36f, 30f), CornerRadius(5f)); oval(Color(0xFFB3252C), 212f, 403f, 9f, 8f) }
        if (v("turnike")) {
            drawRoundRect(Color(0xFF22252C), Offset(180f, 356f), Size(50f, 15f), CornerRadius(4f))
            drawRoundRect(Color(0xFFE0762E), Offset(196f, 352f), Size(20f, 7f), CornerRadius(3f)); drawRect(Color.White, Offset(184f, 360f), Size(10f, 7f))
        }
    }
    if (v("adrenalin") || v("midazolam") || v("glukagon")) flaster(216f, 366f)
    if (v("adrenalin2")) flaster(144f, 366f)

    // Kollar. İzleyene göre sağdaki kol hastanın sol koludur.
    for (s in if (h.elGogus) listOf(1f) else listOf(-1f, 1f)) {
        val x = 180f
        val kol = yol {
            moveTo(x + s * 50, 206f)
            cubicTo(x + s * 72, 236f, x + s * 88, 280f, x + s * 90, 318f)
            cubicTo(x + s * 92, 342f, x + s * 78, 352f, x + s * 70, 340f)
            cubicTo(x + s * 68, 306f, x + s * 56, 274f, x + s * 42, 250f); close()
        }
        dolgu(kol, ten)
        clipPath(kol) { benek(dokuntu, x + s * 74, 292f, 12f); benek(dokuntu, x + s * 60, 254f, 9f); benek(dokuntu, x + s * 80, 322f, 8f) }
        hortum(tenGolge, 1.8f) { moveTo(x + s * 75, 336f); lineTo(x + s * 76, 345f); moveTo(x + s * 81, 334f); lineTo(x + s * 83, 344f) }
    }
    // Boyun ve gövde
    dolgu(yol { moveTo(162f, 156f); lineTo(198f, 156f); lineTo(204f, 198f); lineTo(156f, 198f); close() }, tenGolge)
    val n = nefes
    dolgu(yol {
        moveTo(156f, 186f); cubicTo(140f, 190f, 126f, 194f, 120f, 206f)
        cubicTo(112f, 220f, 110f, 236f, 108f, 246f); lineTo(134f, 260f)
        cubicTo(132f - n, 290f, 134f, 316f, 134f, 336f); lineTo(226f, 336f)
        cubicTo(226f, 316f, 228f + n, 290f, 226f, 260f); lineTo(252f, 246f)
        cubicTo(250f, 236f, 248f, 220f, 240f, 206f)
        cubicTo(234f, 194f, 220f, 190f, 204f, 186f)
        cubicTo(196f, 202f, 164f, 202f, 156f, 186f); close()
    }, k.ust)
    val kumasGolge = lerp(k.ust, Color.Black, .2f)
    when (k.desen) {
        Desen.CIZGI -> clipPath(yol { addRect(Rect(134f, 214f, 226f, 334f)) }) {
            for (i in 0..5) hortum(k.ust2, 6f) { val y = 222f + i * 20; moveTo(128f, y); cubicTo(150f, y + 5 + n, 210f, y + 5 + n, 232f, y) }
        }
        Desen.GOMLEK -> {
            hortum(kumasGolge, 2f) { moveTo(180f, 204f); lineTo(180f, 334f) }
            for (i in 0..4) oval(k.ust2, 180f, 222f + i * 25, 2.6f, 2.6f)
            for (s in listOf(-1f, 1f)) dolgu(yol { moveTo(180f + s * 2, 206f); lineTo(180f + s * 26, 186f); lineTo(180f + s * 32, 200f); lineTo(180f + s * 14, 220f); close() }, k.ust2)
        }
        Desen.DUZ -> hortum(k.ust2, 3f) { moveTo(158f, 192f); cubicTo(166f, 208f, 194f, 208f, 202f, 192f) }
    }
    hortum(kumasGolge, 2f) { moveTo(134f, 260f); lineTo(137f, 236f); moveTo(226f, 260f); lineTo(223f, 236f) }

    if (h.elGogus) {
        dolgu(yol { moveTo(118f, 214f); cubicTo(92f, 250f, 96f, 284f, 112f, 290f); lineTo(196f, 262f); lineTo(190f, 242f); lineTo(128f, 262f); lineTo(140f, 246f); close() }, ten)
        dolgu(yol { moveTo(120f, 206f); cubicTo(104f, 226f, 98f, 244f, 98f, 254f); lineTo(134f, 262f); lineTo(140f, 236f); close() }, k.ust)
        oval(ten, 200f, 250f, 16f, 13f, true)
        for (i in -1..1) hortum(tenGolge, 1.8f) { moveTo(200f, 250f + i * 6); lineTo(214f, 249f + i * 6) }
    }
    if (v("ortu")) {
        dolgu(yol { moveTo(112f, 232f); cubicTo(150f, 222f, 210f, 222f, 248f, 232f); lineTo(252f, 350f); cubicTo(210f, 344f, 150f, 356f, 108f, 348f); close() }, Color(0xFFE3B64B))
        for (i in 0..4) hortum(Color(0xFFFFE7A3), 3f) { moveTo(118f + i * 28, 236f + i % 2 * 8); lineTo(130f + i * 25, 342f - i % 3 * 12) }
    }
    yuz(ten, tenGolge, k, h)
    if (h.kask) kask()
    if (v("boyunluk")) {
        dolgu(yol { moveTo(150f, 164f); cubicTo(166f, 178f, 194f, 178f, 210f, 164f); lineTo(214f, 196f); cubicTo(196f, 206f, 164f, 206f, 146f, 196f); close() }, Color(0xFFF1E9DA))
        hortum(Color(0xFF3E73A8), 3f) { moveTo(152f, 184f); cubicTo(168f, 192f, 192f, 192f, 208f, 184f) }
    }

    if (v("monitor")) {
        val uc = Offset(330f, 236f)
        for ((x, y, c) in listOf(Triple(156f, 218f, Color(0xFFE94B4B)), Triple(206f, 218f, Color(0xFFF2CE3E)), Triple(214f, 304f, Color(0xFF4FB86B)))) {
            hortum(c, 2f) { moveTo(x, y); cubicTo(x + 30, y - 16, 270f, uc.y - 20, uc.x, uc.y) }
            oval(Color.White, x, y, 7f, 7f, true); oval(c, x, y, 3f, 3f)
        }
    }
    if (v("damar")) {
        rotate(-28f, Offset(116f, 280f)) { drawRoundRect(Color.White, Offset(105f, 273f), Size(22f, 13f), CornerRadius(3f)); drawRect(Color(0xFF7FA0B8), Offset(112f, 277f), Size(8f, 5f)) }
        if (v("sivi")) {
            hortum(Color(0xCCDDF1FF), 3f) { moveTo(112f, 278f); cubicTo(74f, 296f, 78f, 250f, 86f, 180f) }
            drawRoundRect(Color(0xDDEAF6FF), Offset(68f, 108f), Size(36f, 66f), CornerRadius(8f))
            val seviye = 40f * (1f - (((d?.sure ?: 0) - (d?.olgular?.get("sivi") ?: 0)) / 300f).coerceIn(0f, .9f))
            drawRoundRect(Color(0xFF9CCDEB), Offset(72f, 168f - seviye), Size(28f, seviye), CornerRadius(5f))
            drawRoundRect(Kontur, Offset(68f, 108f), Size(36f, 66f), CornerRadius(8f), style = Stroke(2f))
        }
    }
    if (v("maske") && !v("kpr") && !h.kask) maske(v("nebul"), z)
    if (v("kpr")) masaj(z)
}

/** Sol önkoldaki arı iğnesi. */
internal fun DrawScope.igneYeri(cikti: Boolean) {
    oval(Color(0xFFD9423A).copy(alpha = .55f), 256f, 296f, 9f, 9f)
    oval(Color(0xFFF2C9B5), 256f, 296f, 3.4f, 3.4f)
    if (!cikti) hortum(Kontur, 2f) { moveTo(256f, 296f); lineTo(262f, 289f) }
}

private fun DrawScope.kask() {
    dolgu(yol { moveTo(130f, 128f); cubicTo(122f, 74f, 150f, 48f, 180f, 48f); cubicTo(210f, 48f, 238f, 74f, 230f, 128f); cubicTo(228f, 164f, 210f, 184f, 180f, 184f); cubicTo(150f, 184f, 132f, 164f, 130f, 128f); close() }, Color(0xFF2C4F86))
    hortum(Color(0xFFF2C94C), 6f) { moveTo(180f, 52f); lineTo(180f, 84f) }
    dolgu(yol { moveTo(142f, 100f); cubicTo(158f, 88f, 202f, 88f, 218f, 100f); cubicTo(220f, 124f, 212f, 140f, 180f, 140f); cubicTo(148f, 140f, 140f, 124f, 142f, 100f); close() }, Color(0xE63A4048))
    hortum(Color(0x88FFFFFF), 4f) { moveTo(154f, 104f); cubicTo(164f, 98f, 172f, 97f, 178f, 97f) }
}

internal fun DrawScope.cimen() {
    drawRect(Color(0xFF7FA653), Offset(-200f, -200f), Size(760f, 960f))
    for (i in 0 until 46) {
        val x = (i * 97 % 400) - 20f; val y = (i * 151 % 600) - 20f
        hortum(Color(0xFF668C41), 2f) { moveTo(x, y); lineTo(x - 4, y - 9); moveTo(x, y); lineTo(x + 1, y - 11); moveTo(x, y); lineTo(x + 6, y - 8) }
    }
    for (i in 0 until 9) { val x = (i * 131 % 360).toFloat(); val y = (i * 211 % 560).toFloat(); oval(Color(0xFFF7F1D8), x, y, 3.4f, 3.4f); oval(Color(0xFFE7B53C), x, y, 1.4f, 1.4f) }
}

internal fun DrawScope.piknikOrtusu() = rotate(-4f, Offset(180f, 290f)) {
    drawRect(Color(0x33203A18), Offset(52f, 40f), Size(270f, 514f))
    drawRect(Color(0xFFF1E6D2), Offset(46f, 32f), Size(270f, 514f))
    clipRect(46f, 32f, 316f, 546f) {
        for (i in 0..5) drawRect(Color(0x66BF4A3F), Offset(58f + i * 48, 32f), Size(22f, 514f))
        for (i in 0..10) drawRect(Color(0x66BF4A3F), Offset(46f, 44f + i * 48), Size(270f, 22f))
    }
    drawRect(Color(0xFF8E3A32), Offset(46f, 32f), Size(270f, 514f), style = Stroke(2.4f))
}

internal fun DrawScope.yuva() {
    oval(Color(0xFFB98A4E), 306f, 78f, 24f, 28f, true)
    for (i in 0..3) hortum(Color(0xFF8A6231), 2f) { moveTo(285f, 64f + i * 10); cubicTo(298f, 70f + i * 10, 314f, 70f + i * 10, 327f, 64f + i * 10) }
    oval(Color(0xFF3C2A18), 306f, 92f, 5f, 5f)
}

internal fun DrawScope.arilar(z: Float) {
    for (i in 0..4) {
        val a = z * (1.1f + i * .23f) + i * 1.7f
        val x = 268f + cos(a) * (28f + i * 12); val y = 112f + sin(a * 1.4f) * (24f + i * 9)
        oval(Color(0xBBFFFFFF), x - 2, y - 6, 4f, 5f); oval(Color(0xBBFFFFFF), x + 3, y - 6, 4f, 5f)
        oval(Color(0xFFF1B52B), x, y, 7f, 4.6f); drawRect(Kontur, Offset(x - 2, y - 4), Size(2f, 8f)); drawRect(Kontur, Offset(x + 2, y - 4), Size(2f, 8f))
        oval(Kontur, x - 7, y, 2.6f, 2.8f)
    }
}

private fun DrawScope.benek(guc: Float, x: Float, y: Float, r: Float) {
    if (guc <= 0f) return
    val c = Color(0xFFD5453C).copy(alpha = .42f * guc)
    oval(c, x, y, r, r * .72f); oval(c, x + r * .9f, y + r * .7f, r * .5f, r * .42f); oval(c, x - r * .8f, y + r * .9f, r * .42f, r * .36f)
}

private fun DrawScope.flaster(x: Float, y: Float) = rotate(24f, Offset(x, y)) {
    drawRoundRect(Color(0xFFF6E2C4), Offset(x - 11, y - 5), Size(22f, 10f), CornerRadius(5f))
    drawRoundRect(Kontur, Offset(x - 11, y - 5), Size(22f, 10f), CornerRadius(5f), style = Stroke(1.4f))
    drawRect(Color(0xFFE2C093), Offset(x - 4, y - 4), Size(8f, 8f))
}

private fun DrawScope.yuz(ten: Color, golge: Color, k: Kisi, h: Hal) {
    val sac = k.sac; val bar = h.bar; val dokuntu = h.dokuntu; val arrest = h.solumuyor
    val sis = dokuntu * 3f
    if (k.sacTuru == Sac.UZUN) dolgu(yol { moveTo(136f, 110f); cubicTo(130f, 60f, 156f, 54f, 180f, 54f); cubicTo(204f, 54f, 230f, 60f, 224f, 110f); cubicTo(226f, 150f, 236f, 180f, 228f, 208f); cubicTo(216f, 206f, 204f, 196f, 201f, 150f); lineTo(159f, 150f); cubicTo(156f, 196f, 144f, 206f, 132f, 208f); cubicTo(124f, 180f, 134f, 150f, 136f, 110f); close() }, sac)
    if (k.sacTuru == Sac.BASORTU) dolgu(yol { moveTo(134f, 118f); cubicTo(130f, 64f, 156f, 54f, 180f, 54f); cubicTo(204f, 54f, 230f, 64f, 226f, 118f); cubicTo(228f, 156f, 236f, 190f, 232f, 212f); cubicTo(210f, 228f, 150f, 228f, 128f, 212f); cubicTo(124f, 190f, 132f, 156f, 134f, 118f); close() }, sac)
    if (k.sacTuru != Sac.BASORTU) { oval(ten, 142f - sis * .4f, 124f, 8f, 13f, true); oval(ten, 218f + sis * .4f, 124f, 8f, 13f, true) }
    if (k.sacTuru == Sac.KISA) dolgu(yol { moveTo(140f, 116f); cubicTo(134f, 66f, 160f, 58f, 182f, 60f); cubicTo(210f, 58f, 226f, 74f, 220f, 116f); close() }, sac)
    if (k.sacTuru == Sac.KEL) for (s in listOf(-1f, 1f)) dolgu(yol { moveTo(180f + s * 40, 122f); cubicTo(180f + s * 46, 100f, 180f + s * 40, 84f, 180f + s * 30, 80f); lineTo(180f + s * 28, 100f); close() }, sac)
    val yuz = yol {
        moveTo(144f - sis, 116f); cubicTo(144f, 86f, 160f, if (k.sacTuru == Sac.KEL) 68f else 80f, 180f, if (k.sacTuru == Sac.KEL) 68f else 80f); cubicTo(200f, if (k.sacTuru == Sac.KEL) 68f else 80f, 216f, 86f, 216f + sis, 116f)
        cubicTo(217f + sis, 148f, 202f, 172f, 180f, 172f); cubicTo(158f, 172f, 143f - sis, 148f, 144f - sis, 116f); close()
    }
    dolgu(yuz, ten)
    clipPath(yuz) {
        if (k.sakal) drawPath(yol { moveTo(140f, 134f); cubicTo(156f, 146f, 160f, 140f, 180f, 140f); cubicTo(200f, 140f, 204f, 146f, 220f, 134f); lineTo(220f, 180f); lineTo(140f, 180f); close() }, sac.copy(alpha = if (k.yasli) .5f else .16f))
        val al = maxOf(.30f * dokuntu, if (h.alYanak) .42f else 0f)
        oval(Color(0xFFD5453C).copy(alpha = al), 157f, 134f, 14f, 10f); oval(Color(0xFFD5453C).copy(alpha = al), 203f, 134f, 14f, 10f)
        benek(dokuntu, 170f, 94f, 8f); benek(dokuntu, 198f, 100f, 6f)
        if (k.sacTuru == Sac.KISA || k.sacTuru == Sac.UZUN) drawPath(yol { moveTo(140f, 100f); cubicTo(150f, 78f, 176f, 92f, 196f, 84f); cubicTo(208f, 82f, 216f, 90f, 222f, 104f); lineTo(222f, 74f); lineTo(140f, 74f); close() }, sac)
        if (k.yasli) { for (y in listOf(90f, 96f)) hortum(golge, 1.6f) { moveTo(164f, y); cubicTo(174f, y - 3, 186f, y - 3, 196f, y) } }
    }
    if (k.sacTuru == Sac.BASORTU) hortum(lerp(sac, Color.White, .45f), 3f) { moveTo(143f, 118f); cubicTo(144f, 88f, 160f, 79f, 180f, 79f); cubicTo(200f, 79f, 216f, 88f, 217f, 118f); cubicTo(217f, 150f, 202f, 174f, 180f, 174f); cubicTo(158f, 174f, 143f, 150f, 143f, 118f) }
    val kas = if (k.sacTuru == Sac.BASORTU) Color(0xFF6B5A52) else sac
    val acik = !h.gozKapali && !arrest
    for (s in listOf(-1f, 1f)) {
        val x = 180f + s * 16
        val ic = if (bar < 62f) 4f else 0f
        val dusuk = if (h.agizKayik && s > 0) 3f else 0f
        hortum(kas, if (k.sacTuru == Sac.KISA || k.sacTuru == Sac.KEL) 3.6f else 2.6f) { moveTo(x - s * 7, 105f - ic + dusuk); lineTo(x + s * 9, 104f + ic * .4f + dusuk) }
        if (acik) {
            val ry = if (bar < 55f || dusuk > 0) 3.6f else 5.4f
            oval(Color(0xFFFDF8F2), x, 118f, 7.6f, ry); oval(Kontur, x, 118.6f, 3f, ry.coerceAtMost(3.4f))
        }
        hortum(Kontur, 2.2f) { moveTo(x - 8, 118f); cubicTo(x - 4, if (acik) 111f + dusuk else 121f, x + 4, if (acik) 111f + dusuk else 121f, x + 8, 118f) }
        if (dokuntu > .25f || k.yasli) hortum(golge, 1.8f) { moveTo(x - 6, 126f); cubicTo(x - 2, 129f, x + 2, 129f, x + 6, 126f) }
        if (k.yasli) hortum(golge, 1.6f) { moveTo(180f + s * 14, 138f); cubicTo(180f + s * 19, 143f, 180f + s * 20, 150f, 180f + s * 19, 156f) }
    }
    hortum(golge, 2.4f) { moveTo(181f, 120f); lineTo(176f, 136f); lineTo(184f, 137f) }
    // Dudaklar şişliği, morarmayı ve inmede kaymayı gösterir.
    val dudak = lerp(Color(0xFF7F6B8C), Color(0xFFC4635A), ((bar - 15f) / 40f).coerceIn(0f, 1f))
    if (h.agizKayik) {
        val m = yol { moveTo(166f, 148f); cubicTo(174f, 146f, 186f, 149f, 197f, 159f); cubicTo(188f, 158f, 176f, 156f, 166f, 148f); close() }
        dolgu(m, dudak)
    } else {
        val dh = 3f + dokuntu * 3.6f
        oval(dudak, 180f, 151f, 12f + dokuntu * 2, dh, true)
        if (bar < 62f || arrest) oval(Color(0xFF3B1C20), 180f, 151f, 8f, dh * .42f)
        else hortum(Kontur, 1.6f) { moveTo(171f, 151f); lineTo(189f, 151f) }
    }
    if (h.titreme) for ((x, y, r) in listOf(Triple(172f, 158f, 4f), Triple(179f, 160f, 5f), Triple(187f, 158f, 3.6f))) oval(Color(0xEEFFFFFF), x, y, r, r * .8f)
    if (!arrest && bar < 60f) for ((x, y) in listOf(154f to 98f, 208f to 114f, 150f to 142f)) oval(Color(0xCCE8F6FF), x, y, 2f, 3f)
}

private fun DrawScope.maske(nebul: Boolean, z: Float) {
    hortum(Color(0xFF3F9A72), 2.6f) { moveTo(143f, 126f); lineTo(163f, 138f); moveTo(217f, 126f); lineTo(197f, 138f) }
    hortum(Color(0xFF9FD8BE), 3.4f) { moveTo(180f, 168f); cubicTo(186f, 206f, 270f, 170f, 372f, 176f) }
    val m = yol { moveTo(180f, 124f); cubicTo(196f, 128f, 202f, 148f, 198f, 162f); cubicTo(192f, 172f, 168f, 172f, 162f, 162f); cubicTo(158f, 148f, 164f, 128f, 180f, 124f); close() }
    drawPath(m, Color(0x99D4F3E6)); drawPath(m, Color(0xFF2F7D5B), style = Stroke(2.2f))
    val s = 1.5f * sin(z * 3.4f)
    drawRoundRect(Color(0xAADFF5EC), Offset(170f, 168f), Size(20f, 30f + s), CornerRadius(8f)); drawRoundRect(Color(0xFF2F7D5B), Offset(170f, 168f), Size(20f, 30f + s), CornerRadius(8f), style = Stroke(2f))
    if (nebul) for (i in 0..3) { val f = (z * .6f + i * .25f) % 1f; oval(Color.White.copy(alpha = .5f * (1 - f)), 200f + f * 26, 150f - f * 24 + i * 3, 4f + f * 6, 4f + f * 5) }
}

private fun DrawScope.masaj(z: Float) {
    val b = kotlin.math.abs(sin(z * PI.toFloat() * 1.8f)) * 5f
    val eldiven = Color(0xFF4C8FD0)
    for (s in listOf(-1f, 1f)) dolgu(yol {
        moveTo(180f + s * 8, 246f + b); lineTo(180f + s * 92, 176f); lineTo(180f + s * 106, 200f); lineTo(180f + s * 14, 272f + b); close()
    }, Color(0xFFD8323A))
    for (s in listOf(-1f, 1f)) hortum(Color(0xFFF2F2E6), 5f) { moveTo(180f + s * 62, 203f + b * .4f); lineTo(180f + s * 74, 220f + b * .4f) }
    oval(eldiven, 180f, 260f + b, 22f, 17f, true)
    for (i in -1..1) hortum(Kontur, 1.8f) { moveTo(180f + i * 9, 262f + b); lineTo(180f + i * 9, 274f + b) }
}

/** Yola çıkış sahnesi, yandan görünüş. */
internal fun DrawScope.yolCiz(z: Float) {
    val g = size.width; val yer = size.height * .64f; val b = g / 360f
    drawRect(Brush.verticalGradient(listOf(Color(0xFF0B1728), Color(0xFF274468), Color(0xFFD98A5B)), endY = yer), size = Size(g, yer))
    fun tepe(c: Color, hiz: Float, boy: Float, dalga: Float) {
        val p = Path().apply { moveTo(0f, yer) }
        var x = 0f
        while (x <= g + 8) { p.lineTo(x, yer - boy * b * (1.1f + sin((x / b + z * hiz) / dalga) * .6f + sin((x / b + z * hiz) / (dalga * .43f)) * .25f)); x += 6f }
        p.lineTo(g + 8, yer); p.close(); drawPath(p, c)
    }
    tepe(Color(0xFF31506F), 12f, 62f, 70f); tepe(Color(0xFF1D3A4C), 34f, 30f, 44f)
    drawRect(Color(0xFF10202C), Offset(0f, yer), Size(g, size.height - yer))
    drawRect(Color(0xFF26313D), Offset(0f, yer + 14 * b), Size(g, 86 * b))
    var x = -((z * 260f) % 80f) * b
    while (x < g) { drawRect(Color(0xFFE9D9A6), Offset(x, yer + 55 * b), Size(40 * b, 4 * b)); x += 80 * b }
    val s = sin(z * 17f) * 1.2f * b
    translate(g / 2 - 105 * b, yer - 62 * b + s) { scale(b, b, Offset.Zero) { ambulans(z) } }
}

private fun DrawScope.ambulans(z: Float) {
    drawPath(yol { moveTo(196f, 70f); lineTo(330f, 52f); lineTo(330f, 104f); lineTo(196f, 80f); close() }, Brush.horizontalGradient(listOf(Color(0x99FFF1C0), Color.Transparent), 196f, 330f))
    dolgu(yol {
        moveTo(6f, 14f); lineTo(138f, 14f); cubicTo(158f, 16f, 172f, 40f, 178f, 50f); cubicTo(196f, 54f, 204f, 62f, 204f, 74f); lineTo(204f, 94f); lineTo(4f, 94f); lineTo(4f, 18f); close()
    }, Color(0xFFF7F4EC))
    drawRect(Color(0xFFD8323A), Offset(5f, 62f), Size(198f, 11f))
    drawRect(Color(0xFF17355C), Offset(5f, 75f), Size(198f, 4f))
    dolgu(yol { moveTo(134f, 24f); lineTo(144f, 24f); cubicTo(156f, 28f, 164f, 42f, 168f, 51f); lineTo(134f, 51f); close() }, Color(0xFF9CC6DD))
    drawRoundRect(Color(0xFF9CC6DD), Offset(96f, 26f), Size(28f, 24f), CornerRadius(4f)); drawRoundRect(Kontur, Offset(96f, 26f), Size(28f, 24f), CornerRadius(4f), style = Stroke(2.2f))
    // Yaşam işareti yerine sade nabız çizgisi
    drawPath(yol { moveTo(18f, 40f); lineTo(34f, 40f); lineTo(41f, 26f); lineTo(51f, 52f); lineTo(57f, 40f); lineTo(78f, 40f) }, Color(0xFFD8323A), style = Stroke(4f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    // Işık yavaş söner ve yanar; hızlı çakma kullanılmaz.
    val i = (sin(z * 5f) + 1) / 2
    drawCircle(Color(0xFF4AA3FF).copy(alpha = .15f + .35f * i), 26f, Offset(118f, 8f))
    drawRoundRect(lerp(Color(0xFF1E4C85), Color(0xFF7CC0FF), i), Offset(100f, 5f), Size(36f, 9f), CornerRadius(4f))
    drawRoundRect(Color(0xFFFFE08A), Offset(192f, 66f), Size(12f, 9f), CornerRadius(3f))
    for (x in listOf(46f, 162f)) { oval(Color(0xFF17191F), x, 95f, 17f, 17f); oval(Color(0xFFB9C2CB), x, 95f, 8f, 8f)
        rotate(z * 700f % 360f, Offset(x, 95f)) { drawLine(Color(0xFF59626C), Offset(x - 7, 95f), Offset(x + 7, 95f), 2.4f) } }
}
