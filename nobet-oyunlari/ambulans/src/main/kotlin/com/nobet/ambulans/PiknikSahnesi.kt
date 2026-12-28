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

/** Hastayı tepeden gösteren, duruma göre değişen katmanlı çizim. 360 x 560 birim. */
val PiknikSahnesi = Sahne(
    360f, 560f,
    listOf(
        Bolge("gogus", "Göğüs", Rect(138f, 196f, 222f, 292f)),
        Bolge("kol", "Kol", Rect(224f, 210f, 284f, 350f)),
        Bolge("yuz", "Yüz", Rect(136f, 72f, 224f, 180f)),
        Bolge("uyluk", "Uyluk", Rect(130f, 330f, 226f, 412f)),
        Bolge("bacak", "Bacaklar", Rect(130f, 420f, 230f, 540f)),
    ),
) { d, z -> piknik(d, z) }

private val Kontur = Color(0xFF2A2030)

private fun yol(f: Path.() -> Unit) = Path().apply(f)

private fun DrawScope.dolgu(p: Path, c: Color, k: Float = 2.2f) {
    drawPath(p, c)
    drawPath(p, Kontur, style = Stroke(k, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.oval(c: Color, x: Float, y: Float, rx: Float, ry: Float, kontur: Boolean = false) {
    drawOval(c, Offset(x - rx, y - ry), Size(rx * 2, ry * 2))
    if (kontur) drawOval(Kontur, Offset(x - rx, y - ry), Size(rx * 2, ry * 2), style = Stroke(2.2f))
}

private fun DrawScope.hortum(c: Color, k: Float, f: Path.() -> Unit) = drawPath(yol(f), c, style = Stroke(k, cap = StrokeCap.Round))

private fun DrawScope.piknik(d: OyunDurumu?, z: Float) {
    fun v(o: String) = d?.var_(o) == true
    val bar = (d?.bar ?: 50.0).toFloat()
    val arrest = v("arrest")
    // Kan dolaşımı bozuldukça ten soluklaşır, düzeldikçe döküntü ve şişlik azalır.
    val saglik = (bar / 100f).coerceIn(0f, 1f)
    val ten = lerp(Color(0xFFC9B3AC), Color(0xFFE3AC85), (saglik * 1.3f).coerceAtMost(1f))
    val tenGolge = lerp(ten, Color(0xFF8A4E3C), .28f)
    val dokuntu = ((95f - bar) / 60f).coerceIn(0f, 1f)
    val nefes = if (arrest) 0f else sin(z * 2 * PI.toFloat() * (if (bar < 60) .55f else .32f)) * 1.6f

    zemin(); ortu()
    if (!v("cevre")) { translate(-32f, -14f) { yuva() }; arilar(z) }

    // Bacaklar
    val kalkik = v("bacak")
    val ayak = if (kalkik) 478f else 516f
    if (kalkik) {
        drawRoundRect(Color(0xFFD9772B), Offset(112f, 424f), Size(136f, 58f), CornerRadius(12f))
        drawRoundRect(Kontur, Offset(112f, 424f), Size(136f, 58f), CornerRadius(12f), style = Stroke(2.2f))
        drawRect(Color(0xFFFFE9C9), Offset(112f, 446f), Size(136f, 7f))
    }
    val pant = Color(0xFF5B6B52)
    for (s in listOf(-1f, 1f)) {
        val x = 180f
        dolgu(yol {
            moveTo(x + s * 2, 330f); lineTo(x + s * 45, 324f)
            cubicTo(x + s * 50, 380f, x + s * 46, 430f, x + s * 40, ayak - 12)
            lineTo(x + s * 14, ayak - 12)
            cubicTo(x + s * 12, 440f, x + s * 5, 390f, x + s * 2, 346f); close()
        }, pant)
        hortum(Color(0xFF46543F), 2f) { moveTo(x + s * 22, 360f); cubicTo(x + s * 26, 400f, x + s * 26, 430f, x + s * 25, ayak - 20) }
        dolgu(yol {
            moveTo(x + s * 13, ayak - 14); lineTo(x + s * 42, ayak - 14)
            cubicTo(x + s * 50, ayak + 8, x + s * 46, ayak + 24, x + s * 32, ayak + 24)
            cubicTo(x + s * 16, ayak + 24, x + s * 11, ayak + 6, x + s * 13, ayak - 14); close()
        }, Color(0xFFE9E3D6))
        hortum(Color(0xFFB4483A), 3f) { moveTo(x + s * 19, ayak - 2); lineTo(x + s * 39, ayak - 2) }
    }
    if (v("adrenalin")) flaster(216f, 366f)
    if (v("adrenalin2")) flaster(144f, 366f)

    // Kollar. İzleyene göre sağdaki kol hastanın sol koludur.
    for (s in listOf(-1f, 1f)) {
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
    // Arı iğnesinin yeri
    oval(Color(0xFFD9423A).copy(alpha = .55f), 256f, 296f, 9f, 9f)
    oval(Color(0xFFF2C9B5), 256f, 296f, 3.4f, 3.4f)
    if (!v("igne")) hortum(Kontur, 2f) { moveTo(256f, 296f); lineTo(262f, 289f) }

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
    }, Color(0xFFE8D9B8))
    // Çizgili tişört
    clipPath(yol { addRect(Rect(134f, 214f, 226f, 334f)) }) {
        for (i in 0..5) hortum(Color(0xFF3E7C86), 6f) { val y = 222f + i * 20; moveTo(128f, y); cubicTo(150f, y + 5 + n, 210f, y + 5 + n, 232f, y) }
    }
    hortum(Color(0xFFB9A77E), 2f) { moveTo(134f, 260f); lineTo(137f, 236f); moveTo(226f, 260f); lineTo(223f, 236f) }

    yuz(ten, tenGolge, dokuntu, bar, arrest, v("rosc"))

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
    if (v("maske") && !v("kpr")) maske(v("nebul"), z)
    if (v("kpr")) masaj(z)
}

private fun DrawScope.zemin() {
    drawRect(Color(0xFF7FA653), Offset(-200f, -200f), Size(760f, 960f))
    for (i in 0 until 46) {
        val x = (i * 97 % 400) - 20f; val y = (i * 151 % 600) - 20f
        hortum(Color(0xFF668C41), 2f) { moveTo(x, y); lineTo(x - 4, y - 9); moveTo(x, y); lineTo(x + 1, y - 11); moveTo(x, y); lineTo(x + 6, y - 8) }
    }
    for (i in 0 until 9) { val x = (i * 131 % 360).toFloat(); val y = (i * 211 % 560).toFloat(); oval(Color(0xFFF7F1D8), x, y, 3.4f, 3.4f); oval(Color(0xFFE7B53C), x, y, 1.4f, 1.4f) }
}

private fun DrawScope.ortu() = rotate(-4f, Offset(180f, 290f)) {
    drawRect(Color(0x33203A18), Offset(52f, 40f), Size(270f, 514f))
    drawRect(Color(0xFFF1E6D2), Offset(46f, 32f), Size(270f, 514f))
    clipRect(46f, 32f, 316f, 546f) {
        for (i in 0..5) drawRect(Color(0x66BF4A3F), Offset(58f + i * 48, 32f), Size(22f, 514f))
        for (i in 0..10) drawRect(Color(0x66BF4A3F), Offset(46f, 44f + i * 48), Size(270f, 22f))
    }
    drawRect(Color(0xFF8E3A32), Offset(46f, 32f), Size(270f, 514f), style = Stroke(2.4f))
}

private fun DrawScope.yuva() {
    oval(Color(0xFFB98A4E), 306f, 78f, 24f, 28f, true)
    for (i in 0..3) hortum(Color(0xFF8A6231), 2f) { moveTo(285f, 64f + i * 10); cubicTo(298f, 70f + i * 10, 314f, 70f + i * 10, 327f, 64f + i * 10) }
    oval(Color(0xFF3C2A18), 306f, 92f, 5f, 5f)
}

private fun DrawScope.arilar(z: Float) {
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

private fun DrawScope.yuz(ten: Color, golge: Color, dokuntu: Float, bar: Float, arrest: Boolean, rosc: Boolean) {
    val sac = Color(0xFF3A2A25)
    val sis = dokuntu * 3f
    oval(ten, 142f - sis * .4f, 124f, 8f, 13f, true); oval(ten, 218f + sis * .4f, 124f, 8f, 13f, true)
    dolgu(yol { moveTo(140f, 116f); cubicTo(134f, 66f, 160f, 58f, 182f, 60f); cubicTo(210f, 58f, 226f, 74f, 220f, 116f); close() }, sac)
    val yuz = yol {
        moveTo(144f - sis, 116f); cubicTo(144f, 86f, 160f, 80f, 180f, 80f); cubicTo(200f, 80f, 216f, 86f, 216f + sis, 116f)
        cubicTo(217f + sis, 148f, 202f, 172f, 180f, 172f); cubicTo(158f, 172f, 143f - sis, 148f, 144f - sis, 116f); close()
    }
    dolgu(yuz, ten)
    clipPath(yuz) {
        // Kirli sakal
        drawPath(yol { moveTo(140f, 134f); cubicTo(156f, 146f, 160f, 140f, 180f, 140f); cubicTo(200f, 140f, 204f, 146f, 220f, 134f); lineTo(220f, 180f); lineTo(140f, 180f); close() }, sac.copy(alpha = .16f))
        oval(Color(0xFFD5453C).copy(alpha = .30f * dokuntu), 157f, 134f, 14f, 10f); oval(Color(0xFFD5453C).copy(alpha = .30f * dokuntu), 203f, 134f, 14f, 10f)
        benek(dokuntu, 170f, 94f, 8f); benek(dokuntu, 198f, 100f, 6f)
        // Perçem
        drawPath(yol { moveTo(140f, 100f); cubicTo(150f, 78f, 176f, 92f, 196f, 84f); cubicTo(208f, 82f, 216f, 90f, 222f, 104f); lineTo(222f, 74f); lineTo(140f, 74f); close() }, sac)
    }
    for (s in listOf(-1f, 1f)) {
        val x = 180f + s * 16
        val ic = if (bar < 62f) 4f else 0f
        hortum(sac, 3.6f) { moveTo(x - s * 7, 105f - ic); lineTo(x + s * 9, 104f + ic * .4f) }
        val acik = !arrest && bar >= 30f
        if (acik) {
            oval(Color(0xFFFDF8F2), x, 118f, 7.6f, if (bar < 55f) 3.6f else 5.4f); oval(Kontur, x, 118.6f, 3f, if (bar < 55f) 3f else 3.4f)
        }
        hortum(Kontur, 2.2f) { moveTo(x - 8, 118f); cubicTo(x - 4, if (acik) 111f else 121f, x + 4, if (acik) 111f else 121f, x + 8, 118f) }
        if (dokuntu > .25f) hortum(golge, 1.8f) { moveTo(x - 6, 126f); cubicTo(x - 2, 129f, x + 2, 129f, x + 6, 126f) }
    }
    hortum(golge, 2.4f) { moveTo(181f, 120f); lineTo(176f, 136f); lineTo(184f, 137f) }
    // Dudaklar şişliği ve morarmayı gösterir.
    val dudak = lerp(Color(0xFF7F6B8C), Color(0xFFC4635A), ((bar - 15f) / 40f).coerceIn(0f, 1f))
    val dh = 3f + dokuntu * 3.6f
    oval(dudak, 180f, 151f, 12f + dokuntu * 2, dh, true)
    if (bar < 62f || arrest) oval(Color(0xFF3B1C20), 180f, 151f, 8f, dh * .42f)
    else hortum(Kontur, 1.6f) { moveTo(171f, 151f); lineTo(189f, 151f) }
    if (!arrest && bar < 60f) for ((x, y) in listOf(154f to 96f, 208f to 114f, 150f to 142f)) oval(Color(0xCCE8F6FF), x, y, 2f, 3f)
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
