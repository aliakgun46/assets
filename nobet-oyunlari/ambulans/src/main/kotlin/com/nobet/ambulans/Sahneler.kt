package com.nobet.ambulans

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.*
import com.nobet.arayuz.Bolge
import com.nobet.arayuz.Sahne
import com.nobet.motor.OyunDurumu
import kotlin.math.sin

private val Bugday = Color(0xFFE3AC85)
private val Acik = Color(0xFFF0C3A0)
private val Esmer = Color(0xFFC98C62)
private val Siyah = Color(0xFF3A2A25)

private fun OyunDurumu?.v(o: String) = this?.var_(o) == true
private fun OyunDurumu?.bar(ilk: Float) = this?.bar?.toFloat() ?: ilk

private fun kisiSahnesi(kisi: Kisi, oturan: Boolean = false, arka: DrawScope.(OyunDurumu?, Float) -> Unit, hal: (OyunDurumu?) -> Hal, on: DrawScope.(OyunDurumu?, Float) -> Unit = { _, _ -> }) =
    Sahne(360f, 560f, hastaBolgeleri(oturan)) { d, z -> arka(d, z); hasta(d, z, kisi, hal(d)); on(d, z) }

/** Vaka dosyasındaki "sahne" alanı bu adlardan biridir. */
val Sahneler: Map<String, Sahne> by lazy { mapOf(
    "ari_sokmasi" to kisiSahnesi(
        Kisi(Bugday, Siyah, ust = Color(0xFFE8D9B8), ust2 = Color(0xFF3E7C86), desen = Desen.CIZGI, alt = Color(0xFF5B6B52), sakal = true),
        arka = { d, z -> cimen(); piknikOrtusu(); if (!d.v("cevre")) { translate(-32f, -14f) { yuva() }; arilar(z) } },
        hal = { d -> val b = d.bar(50f); Hal(b, gozKapali = b < 30, dokuntu = ((95f - b) / 60f).coerceIn(0f, 1f), solumuyor = d.v("arrest")) },
        on = { d, _ -> igneYeri(d.v("igne")) },
    ),
    "halisaha_arrest" to kisiSahnesi(
        Kisi(Bugday, Color(0xFF4A4340), ust = Color(0xFFF2C230), ust2 = Color(0xFF1E4F8C), alt = Color(0xFF1E4F8C), ayakkabi = Color(0xFFE8562A), sakal = true),
        arka = { _, _ -> halisaha() },
        hal = { d -> val a = d == null || d.v("arrest"); Hal(d.bar(40f), gozKapali = d == null || d.bar < 85, solumuyor = a) },
        on = { d, _ -> if (d.v("ped")) for ((x, y) in listOf(136f to 206f, 200f to 274f)) { drawRoundRect(Color.White, Offset(x, y), Size(28f, 34f), CornerRadius(6f)); drawRoundRect(Color(0xFFE94B4B), Offset(x, y), Size(28f, 34f), CornerRadius(6f), style = Stroke(2.4f)) } },
    ),
    "gogus_agrisi" to kisiSahnesi(
        Kisi(Bugday, Color(0xFF8B8784), Sac.KEL, ust = Color(0xFF7D9BB5), ust2 = Color(0xFFEFF3F6), desen = Desen.GOMLEK, alt = Color(0xFF4B4239), ayakkabi = Color(0xFF3A2C24), sakal = true, yasli = true),
        oturan = true, arka = { _, _ -> bakkal(); sandalye(Color(0xFF9A5B32)) },
        hal = { d -> val b = d.bar(58f); Hal(b, gozKapali = b < 20, oturan = true, elGogus = !d.v("rahat")) },
    ),
    "spor_hipoglisemi" to kisiSahnesi(
        Kisi(Acik, Color(0xFF6B3F2A), Sac.UZUN, ust = Color(0xFF6A4BA3), ust2 = Color(0xFFE9A6C8), alt = Color(0xFF2C2F3A), ayakkabi = Color(0xFFF2F2F2)),
        arka = { d, _ -> sporSalonu(!d.v("cevre")) },
        hal = { d -> Hal(d.bar(45f), gozKapali = !d.v("bilinc_acildi")) },
        on = { _, _ -> oval(Color(0xFFF4F4F4), 106f, 250f, 7f, 7f, true); oval(Color(0xFFB9C2CB), 106f, 250f, 2f, 2f) },
    ),
    "astim_atagi" to kisiSahnesi(
        Kisi(Acik, Color(0xFF2E2320), Sac.UZUN, ust = Color(0xFFD96C4F), ust2 = Color(0xFFF6D9A8), alt = Color(0xFF44648A), ayakkabi = Color(0xFFF1EDE4)),
        oturan = true, arka = { d, z -> boyaliOda(d.v("cevre"), z); sandalye(Color(0xFF7C6A58)) },
        hal = { d -> val b = d.bar(48f); Hal(b, gozKapali = b < 22, oturan = true, elGogus = b < 60) },
    ),
    "otobus_nobet" to kisiSahnesi(
        Kisi(Esmer, Color(0xFF241B18), ust = Color(0xFF4D6B57), ust2 = Color(0xFFDDE5DC), desen = Desen.GOMLEK, alt = Color(0xFF39445A), ayakkabi = Color(0xFF6B4A34), sakal = true),
        arka = { d, _ -> otogar(!d.v("cevre")); if (d.v("bas")) { drawRoundRect(Color(0xFF8E5A3C), Offset(126f, 56f), Size(108f, 96f), CornerRadius(24f)); drawRoundRect(Kontur, Offset(126f, 56f), Size(108f, 96f), CornerRadius(24f), style = Stroke(2.2f)) } },
        hal = { d -> Hal(d.bar(48f), gozKapali = !d.v("nobet_durdu") || d.bar(0f) < 85, titreme = !d.v("nobet_durdu")) },
    ),
    "kahvalti_inme" to kisiSahnesi(
        Kisi(Acik, Color(0xFF5E7F6B), Sac.BASORTU, ust = Color(0xFF9B5C6E), ust2 = Color(0xFFE8CDD2), desen = Desen.GOMLEK, alt = Color(0xFF4C4458), ayakkabi = Color(0xFF7B5A4A), etek = true, yasli = true),
        oturan = true, arka = { d, _ -> yemekOdasi(!d.v("cevre")); sandalye(Color(0xFFB07A45)) },
        hal = { d -> Hal(d.bar(60f), oturan = true, agizKayik = true) },
    ),
    "motosiklet_kanama" to kisiSahnesi(
        Kisi(Bugday, Siyah, ust = Color(0xFF3A3D45), ust2 = Color(0xFFD8323A), desen = Desen.DUZ, alt = Color(0xFF3F587C), ayakkabi = Color(0xFF2B2B2F)),
        arka = { d, _ -> asfalt(); motosiklet(); if (d.v("cevre")) for (x in listOf(72f, 288f)) koni(x, 500f) },
        hal = { d -> val b = d.bar(50f); Hal(b, gozKapali = b < 28, yaraliBacak = true, kask = !d.v("kask_cikti")) },
    ),
    "soba_zehirlenmesi" to kisiSahnesi(
        Kisi(Acik, Color(0xFF7A4B34), Sac.UZUN, ust = Color(0xFF5F8F93), ust2 = Color(0xFFD9ECEA), alt = Color(0xFF6D5A78), ayakkabi = Color(0xFFC98F6B), etek = true),
        arka = { d, z -> if (d.v("disari")) balkon() else sobaliOda(d.v("cevre"), z) },
        hal = { d -> val b = d.bar(48f); Hal(b, gozKapali = b < 62, alYanak = true) },
    ),
    "minibus_triyaj" to triyajSahnesi(),
) }

// ---- Ortak zemin parçaları

private fun DrawScope.zeminRengi(c: Color) = drawRect(c, Offset(-200f, -200f), Size(760f, 960f))

private fun DrawScope.kutu(c: Color, x: Float, y: Float, g: Float, b: Float, r: Float = 4f) {
    drawRoundRect(c, Offset(x, y), Size(g, b), CornerRadius(r)); drawRoundRect(Kontur, Offset(x, y), Size(g, b), CornerRadius(r), style = Stroke(2.2f))
}

private fun DrawScope.parke(c: Color, koyu: Color) {
    zeminRengi(c)
    for (i in -4..15) { val y = i * 42f; drawLine(koyu, Offset(-200f, y), Offset(560f, y), 2f); for (j in -2..4) drawLine(koyu, Offset(j * 130f + i % 2 * 65f, y), Offset(j * 130f + i % 2 * 65f, y + 42f), 2f) }
}

/** Oturan hastada duvar ve zemin birleşir. */
private fun DrawScope.duvar(duvar: Color, zemin: Color, supurgelik: Color) {
    zeminRengi(duvar); drawRect(zemin, Offset(-200f, 400f), Size(760f, 400f)); drawRect(supurgelik, Offset(-200f, 390f), Size(760f, 12f))
}

private fun DrawScope.sandalye(c: Color) {
    val koyu = androidx.compose.ui.graphics.lerp(c, Color.Black, .3f)
    drawOval(Color(0x33000000), Offset(96f, 494f), Size(168f, 44f))
    for (x in listOf(112f, 236f)) kutu(koyu, x, 340f, 12f, 176f)
    kutu(c, 112f, 196f, 136f, 150f, 14f); kutu(c, 108f, 330f, 144f, 40f, 10f)
}

// ---- Mekânlar

private fun DrawScope.halisaha() {
    for (i in -3..9) drawRect(if (i % 2 == 0) Color(0xFF4E9A52) else Color(0xFF458C4A), Offset(-200f, i * 70f), Size(760f, 70f))
    drawCircle(Color(0xCCFFFFFF), 150f, Offset(180f, 280f), style = Stroke(5f)); drawLine(Color(0xCCFFFFFF), Offset(-200f, 280f), Offset(560f, 280f), 5f)
    oval(Color.White, 86f, 452f, 17f, 17f, true); dolgu(yol { moveTo(86f, 443f); lineTo(94f, 449f); lineTo(91f, 459f); lineTo(81f, 459f); lineTo(78f, 449f); close() }, Kontur, 1f)
}

private fun DrawScope.bakkal() {
    duvar(Color(0xFFF1DFBE), Color(0xFFB9A98C), Color(0xFF8B6B47))
    val u = listOf(Color(0xFFD8543F), Color(0xFF3E8C7A), Color(0xFFE6B33C), Color(0xFF4F78B5), Color(0xFFB46A9B))
    for (r in 0..3) {
        val y = 62f + r * 78
        for (i in 0..13) { val b = 34f + (i * 7 + r * 5) % 18; kutu(u[(i * 3 + r) % 5], -20f + i * 30, y - b, 22f, b, 5f); drawRect(Color(0xBBFFFFFF), Offset(-17f + i * 30, y - b * .62f), Size(16f, 9f)) }
        kutu(Color(0xFF9A7048), -60f, y, 480f, 10f, 2f)
    }
}

private fun DrawScope.sporSalonu(daginik: Boolean) {
    zeminRengi(Color(0xFF565C68))
    for (i in 0..60) oval(Color(0xFF6C7380), (i * 83 % 400) - 10f, (i * 137 % 600) - 10f, 2f, 2f)
    kutu(Color(0xFF2FA39A), 76f, 34f, 208f, 510f, 18f); drawRoundRect(Color(0x55FFFFFF), Offset(86f, 44f), Size(188f, 490f), CornerRadius(12f), style = Stroke(2f))
    fun dambil(x: Float, y: Float, a: Float) = rotate(a, Offset(x, y)) { kutu(Color(0xFFC9CED6), x - 18, y - 4, 36f, 8f); for (s in listOf(-1f, 1f)) kutu(Color(0xFF25282F), x + s * 22 - 8, y - 14, 16f, 28f) }
    if (daginik) { dambil(92f, 410f, 30f); dambil(276f, 450f, -40f); dambil(268f, 96f, 80f) } else { dambil(40f, 500f, 0f); dambil(40f, 532f, 0f) }
    kutu(Color(0xFF7CC2E8), 84f, 470f, 16f, 40f, 6f); kutu(Color(0xFF33526B), 87f, 462f, 10f, 9f, 2f)
}

private fun DrawScope.boyaliOda(havali: Boolean, z: Float) {
    duvar(Color(0xFFEDE7DC), Color(0xFFC9A77C), Color(0xFFFFFFFF))
    dolgu(yol { moveTo(-60f, -20f); lineTo(246f, -20f); lineTo(232f, 60f); lineTo(246f, 150f); lineTo(226f, 250f); lineTo(240f, 390f); lineTo(-60f, 390f); close() }, Color(0xFF7FB2A6), 0.1f)
    kutu(Color.White, 236f, 46f, 100f, 130f); drawRect(if (havali) Color(0xFFBDE4F7) else Color(0xFF93B9CC), Offset(244f, 54f), Size(84f, 114f))
    if (havali) kutu(Color(0xEEFFFFFF), 222f, 40f, 20f, 142f) else drawLine(Color.White, Offset(286f, 54f), Offset(286f, 168f), 6f)
    for (x in listOf(72f, 262f)) {
        kutu(Color(0xFFD5DADF), x, 462f, 40f, 42f, 5f)
        if (havali) kutu(Color(0xFF9AA3AB), x - 3, 456f, 46f, 9f, 4f) else {
            oval(Color(0xFF7FB2A6), x + 20, 464f, 20f, 7f, true)
            for (i in 0..2) { val f = (z * .3f + i * .33f) % 1f; oval(Color(0xFF7FB2A6).copy(alpha = .35f * (1 - f)), x + 20 + sin(z + i * 2) * 7, 450f - f * 60, 7f + f * 9, 5f + f * 7) }
        }
    }
}

private fun DrawScope.otogar(daginik: Boolean) {
    zeminRengi(Color(0xFFC7C2B8))
    for (i in -4..12) { drawLine(Color(0xFFB0AAA0), Offset(i * 60f, -200f), Offset(i * 60f, 760f), 2f); drawLine(Color(0xFFB0AAA0), Offset(-200f, i * 60f), Offset(560f, i * 60f), 2f) }
    drawRect(Color(0xFFF0C33C), Offset(-200f, 12f), Size(760f, 16f)); drawRect(Color(0xFF6D7179), Offset(-200f, -200f), Size(760f, 206f))
    fun bavul(c: Color, x: Float, y: Float, a: Float) = rotate(a, Offset(x, y)) { kutu(Color(0xFF3B3F47), x - 9, y - 42, 18f, 16f); kutu(c, x - 24, y - 32, 48f, 64f, 8f); for (i in -1..1) drawLine(Color(0x66000000), Offset(x + i * 11, y - 24), Offset(x + i * 11, y + 24), 2f) }
    if (daginik) { bavul(Color(0xFFCB4B4B), 90f, 392f, 14f); bavul(Color(0xFF3E78A8), 274f, 430f, -20f) } else { bavul(Color(0xFFCB4B4B), 24f, 480f, 0f); bavul(Color(0xFF3E78A8), 340f, 480f, 0f) }
}

private fun DrawScope.yemekOdasi(kirik: Boolean) {
    duvar(Color(0xFFE6D3C3), Color(0xFFA9764B), Color(0xFFF6ECE2))
    for (i in -2..9) for (j in 0..7) oval(Color(0x33B4705A), i * 48f + j % 2 * 24, 20f + j * 48, 5f, 5f)
    kutu(Color(0xFF8B5E3C), 70f, 34f, 56f, 70f); drawRect(Color(0xFFBFD8C8), Offset(77f, 41f), Size(42f, 56f)); dolgu(yol { moveTo(77f, 97f); lineTo(94f, 66f); lineTo(104f, 82f); lineTo(110f, 74f); lineTo(119f, 97f); close() }, Color(0xFF5E8F76), 1f)
    // Masa ve kahvaltılıklar
    kutu(Color(0xFFF5EFE4), -40f, 300f, 118f, 16f); kutu(Color(0xFF8B5E3C), 54f, 316f, 12f, 190f)
    oval(Color(0xFFC0392B), 62f, 288f, 8f, 12f, true); hortum(Color(0xFFDDE6EA), 3f) { moveTo(54f, 276f); lineTo(54f, 300f); lineTo(70f, 300f); lineTo(70f, 276f) }
    if (kirik) { oval(Color(0x99A6421F), 274f, 512f, 30f, 11f); for ((x, y) in listOf(262f to 502f, 280f to 516f, 292f to 504f, 272f to 520f)) dolgu(yol { moveTo(x, y); lineTo(x + 9, y - 6); lineTo(x + 6, y + 5); close() }, Color(0xDDE8F4F8), 1.4f) }
}

private fun DrawScope.asfalt() {
    zeminRengi(Color(0xFF5A5E66))
    for (i in 0..90) oval(Color(0xFF6A6F78), (i * 71 % 400) - 20f, (i * 113 % 620) - 30f, 1.8f, 1.8f)
    drawRect(Color(0xFFF1EFE6), Offset(66f, -200f), Size(8f, 960f)); for (i in -1..5) drawRect(Color(0xFFF1EFE6), Offset(296f, i * 120f), Size(8f, 66f))
}

private fun DrawScope.motosiklet() = rotate(-24f, Offset(262f, 74f)) {
    oval(Color(0xFF1D1F24), 212f, 86f, 24f, 24f, true); oval(Color(0xFF9AA3AD), 212f, 86f, 11f, 11f, true)
    oval(Color(0xFF1D1F24), 312f, 86f, 24f, 24f, true); oval(Color(0xFF9AA3AD), 312f, 86f, 11f, 11f, true)
    dolgu(yol { moveTo(218f, 74f); lineTo(244f, 46f); lineTo(286f, 50f); lineTo(306f, 76f); lineTo(282f, 92f); lineTo(240f, 92f); close() }, Color(0xFFD9542B))
    dolgu(yol { moveTo(272f, 46f); lineTo(312f, 40f); lineTo(306f, 54f); lineTo(276f, 58f); close() }, Color(0xFF2B2D33)); hortum(Kontur, 5f) { moveTo(240f, 48f); lineTo(230f, 28f); lineTo(218f, 30f) }
}

private fun DrawScope.koni(x: Float, y: Float) {
    kutu(Color(0xFFE8622C), x - 16, y + 24, 32f, 7f, 2f); dolgu(yol { moveTo(x - 4, y - 14); lineTo(x + 4, y - 14); lineTo(x + 12, y + 24); lineTo(x - 12, y + 24); close() }, Color(0xFFE8622C)); drawRect(Color.White, Offset(x - 8, y + 3), Size(16f, 8f))
}

private fun DrawScope.sobaliOda(havali: Boolean, z: Float) {
    parke(Color(0xFFB98754), Color(0xFF9C6E40))
    kutu(Color(0xFF8F3B3B), 84f, 40f, 192f, 500f, 4f); drawRect(Color(0xFFE2C48F), Offset(96f, 52f), Size(168f, 476f), style = Stroke(5f)); drawRect(Color(0xFF2F4A63), Offset(108f, 64f), Size(144f, 452f), style = Stroke(4f))
    kutu(Color(0xFF4C5A6B), -40f, 30f, 116f, 170f, 16f)
    // Soba
    kutu(Color(0xFF3B3532), 262f, 36f, 64f, 74f, 10f); kutu(Color(0xFF6C625C), 284f, -30f, 18f, 70f, 2f)
    val isi = .7f + .3f * sin(z * 4f)
    drawRoundRect(if (havali) Color(0xFF241F1D) else Color(0xFFF08A32).copy(alpha = isi), Offset(276f, 66f), Size(36f, 24f), CornerRadius(4f))
    if (!havali) for (i in 0..3) { val f = (z * .16f + i * .25f) % 1f; oval(Color(0xFF6E6A68).copy(alpha = .28f * (1 - f)), 270f - f * 150 + sin(z + i) * 8, 60f + f * 60 + i * 12, 26f + f * 40, 16f + f * 20) }
}

private fun DrawScope.balkon() {
    zeminRengi(Color(0xFFD8CFC2))
    for (i in -4..12) { drawLine(Color(0xFFBFB4A5), Offset(i * 46f, -200f), Offset(i * 46f, 760f), 2f); drawLine(Color(0xFFBFB4A5), Offset(-200f, i * 46f), Offset(560f, i * 46f), 2f) }
    drawRect(Color(0xFFBFE1F2), Offset(-200f, -200f), Size(760f, 226f)); for (i in -4..18) drawRect(Color(0xFF55606C), Offset(i * 24f, -20f), Size(4f, 50f)); drawRect(Color(0xFF55606C), Offset(-200f, 26f), Size(760f, 8f))
    kutu(Color(0xFFB5583A), 74f, 38f, 34f, 28f, 4f); for (s in listOf(-10f, 0f, 10f)) oval(Color(0xFF4E8C4F), 91f + s, 34f, 9f, 11f, true)
}

// ---- Çok yaralılı sahne

private val Yaralilar = listOf(
    Triple(Kisi(Bugday, Color(0xFF5A4C44), Sac.KEL, ust = Color(0xFF5B7DA8), desen = Desen.GOMLEK, alt = Color(0xFF3A3F4B), sakal = true), 62f, 120f),
    Triple(Kisi(Acik, Color(0xFF8A4F2C), Sac.UZUN, ust = Color(0xFFD98BA0), alt = Color(0xFF4A5E86)), 178f, 120f),
    Triple(Kisi(Bugday, Color(0xFFC9C6C2), ust = Color(0xFF7B6A4E), desen = Desen.GOMLEK, alt = Color(0xFF55504A), yasli = true, sakal = true), 62f, 268f),
    Triple(Kisi(Esmer, Color(0xFF241B18), ust = Color(0xFF6B8F5E), alt = Color(0xFF44403C), sakal = true), 178f, 268f),
    Triple(Kisi(Acik, Color(0xFF33241F), ust = Color(0xFFF0EDE6), ust2 = Color(0xFF2D4C86), desen = Desen.CIZGI, alt = Color(0xFF2D3A5C)), 120f, 414f),
)

private fun triyajSahnesi() = Sahne(
    240f, 560f,
    listOf("Şoför", "Genç kadın", "Yaşlı adam", "Orta yaşlı adam", "Öğrenci").mapIndexed { i, ad -> Yaralilar[i].let { (_, x, y) -> Bolge("y${i + 1}", ad, Rect(x - 52, y, x + 52, y + 142)) } },
) { d, z ->
    zeminRengi(Color(0xFF8FA765)); drawRect(Color(0xFF63676E), Offset(-200f, -200f), Size(760f, 306f)); drawRect(Color(0xFFEDE9DC), Offset(-200f, 100f), Size(760f, 5f))
    // Yan yatmış minibüs
    drawOval(Color(0x44000000), Offset(16f, 82f), Size(210f, 24f))
    kutu(Color(0xFFF0EEE7), 24f, 28f, 186f, 62f, 12f); drawRect(Color(0xFF2F78B7), Offset(26f, 62f), Size(182f, 9f))
    for (i in 0..3) kutu(Color(0xFF8DB7CC), 38f + i * 38, 38f, 30f, 19f, 4f); hortum(Color.White, 1.6f) { moveTo(120f, 40f); lineTo(130f, 48f); lineTo(126f, 56f); moveTo(130f, 48f); lineTo(140f, 44f) }
    for (x in listOf(62f, 172f)) { oval(Color(0xFF1D1F24), x, 26f, 17f, 15f, true); oval(Color(0xFF9AA3AD), x, 26f, 7f, 6f) }
    if (d.v("cevre")) { translate(-46f, 0f) { scale(.8f, .8f, Offset(72f, 96f)) { koni(72f, 84f) } } }
    val haller = listOf(
        Hal(95f), Hal(38f, elGogus = false), Hal(72f),
        Hal(6f, gozKapali = true, solumuyor = true),
        Hal(if (d.v("y5_hava")) 45f else 12f, gozKapali = true, solumuyor = !d.v("y5_hava")),
    )
    val renkler = mapOf("kirmizi" to Color(0xFFE0313A), "sari" to Color(0xFFF5C332), "yesil" to Color(0xFF38A65A), "siyah" to Color(0xFF17191F))
    Yaralilar.forEachIndexed { i, (kisi, x, y) ->
        val n = i + 1
        drawOval(Color(0x33000000), Offset(x - 32, y + 14), Size(64f, 128f))
        // Ortak araç gereç çizimleri görünmesin diye yaralılara oyun durumu verilmez.
        translate(x - 180f * .27f, y - 50f * .27f) { scale(.27f, .27f, Offset.Zero) { hasta(null, z + i, kisi, haller[i]) } }
        if (i == 2) oval(Color(0x88C2413A), x + 8, y + 98, 8f, 11f)
        val renk = renkler.entries.firstOrNull { d.v("y${n}_${it.key}") }?.value
        if (renk != null) { kutu(renk, x - 12, y + 46, 24f, 30f, 4f); drawCircle(Color.White, 2.6f, Offset(x, y + 52)) }
        else if (d.v("y${n}_bak")) { kutu(Color.White, x - 12, y + 46, 24f, 30f, 4f); hortum(Kontur, 2f) { moveTo(x - 6, y + 58); lineTo(x + 6, y + 58); moveTo(x - 6, y + 66); lineTo(x + 3, y + 66) } }
    }
}
