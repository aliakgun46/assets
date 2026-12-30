package com.nobet.arayuz

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

private val yollar = mapOf(
    "geri" to "M15 5L8 12L15 19",
    "kapat" to "M6 6L18 18M18 6L6 18",
    "duraklat" to "M9 5V19M15 5V19",
    "devam" to "M8 5L18 12L8 19Z",
    "ses" to "M4 10V14H8L13 18V6L8 10ZM16 9A4 4 0 0 1 16 15M18.5 6.5A8 8 0 0 1 18.5 17.5",
    "sessiz" to "M4 10V14H8L13 18V6L8 10ZM16 10L20 14M20 10L16 14",
    "ipucu" to "M9 17H15M10 20H14M8 14A6 6 0 1 1 16 14C15 15 15 16 15 17H9C9 16 9 15 8 14Z",
    "tamam" to "M5 12.5L10 17.5L19 7",
    "cevre" to "M12 4L21 20H3ZM12 10V14.5M12 17V17.2",
    "stetoskop" to "M6 4V9A4 4 0 0 0 14 9V4M10 13V15A5 5 0 0 0 19 15V13M17 11A2 2 0 1 0 21 11A2 2 0 1 0 17 11",
    "tansiyon" to "M4 12A8 8 0 1 1 20 12A8 8 0 1 1 4 12M12 12L16 8M8 12A4 4 0 0 1 12 8",
    "monitor" to "M3 5H21V17H3ZM6 11H9L11 8L13 14L14.5 11H18M9 20H15",
    "damla" to "M12 4C9 8.5 6.5 11 6.5 14.5A5.5 5.5 0 0 0 17.5 14.5C17.5 11 15 8.5 12 4Z",
    "oksijen" to "M3 9H14A3 3 0 1 0 11 6M3 13H18A3 3 0 1 1 15 16M3 17H9A2 2 0 1 1 7 19",
    "serum" to "M8 3H16V11A4 4 0 0 1 8 11ZM12 15V21M8 8H16M10 3V2H14V3",
    "ilac" to "M14 4L20 10M17 7L9 15L6 18L4 20M8 11L13 16M11 8L16 13L10 19L5 14Z",
    "hasta" to "M3 6V19M3 15H21V19M21 15V12A3 3 0 0 0 18 9H10V15M5 11A1.5 1.5 0 1 0 8 11A1.5 1.5 0 1 0 5 11",
    "kalp" to "M12 20C5 15 3 12 3 8.5A4.5 4.5 0 0 1 12 7A4.5 4.5 0 0 1 21 8.5C21 12 19 15 12 20ZM5 12H9L11 9L13 15L14.5 12H18",
    "konus" to "M4 5H20V16H11L7 20V16H4ZM8 9H16M8 12H13",
    "bandaj" to "M5 13L13 5A4 4 0 0 1 19 11L11 19A4 4 0 0 1 5 13M9 9L15 15M11.5 12H12.5",
    "telefon" to "M6 4H10L12 9L9.5 11A11 11 0 0 0 13 14.5L15 12L20 14V18A2 2 0 0 1 18 20A14 14 0 0 1 4 6A2 2 0 0 1 6 4",
    "kisi" to "M12 11A3.5 3.5 0 1 0 12 4A3.5 3.5 0 1 0 12 11M5 20C5 15.5 8 14 12 14C16 14 19 15.5 19 20",
    "kitap" to "M12 6C10 4.5 7 4 3 4V18C7 18 10 18.5 12 20C14 18.5 17 18 21 18V4C17 4 14 4.5 12 6M12 6V20",
    "takvim" to "M4 6H20V20H4ZM4 10H20M8 3V7M16 3V7M9 15L11 17L15 13",
    "rozet" to "M12 3A6 6 0 1 0 12 15A6 6 0 1 0 12 3M8.5 14L7 21L12 18.5L17 21L15.5 14",
    "soru" to "M12 3A9 9 0 1 0 12 21A9 9 0 1 0 12 3M9.5 9.5A2.5 2.5 0 1 1 13 11.8C12.3 12.2 12 12.7 12 13.5M12 16.8V17",
    "alev" to "M12 3C13 7 18 9 18 14.5A6 6 0 0 1 6 14.5C6 12 7.5 10.5 8.5 9C9 11 10 11.5 10.5 11.5C11.5 9 10.5 6 12 3",
    "ekip" to "M9 11A3 3 0 1 0 9 5A3 3 0 1 0 9 11M3 19C3 15 6 14 9 14C12 14 15 15 15 19M16 11A2.5 2.5 0 1 0 16 6M17 14C20 14 21 16 21 19",
    "baret" to "M4 16C4 10 7.5 6 12 6C16.5 6 20 10 20 16ZM2.5 16H21.5V18.5H2.5ZM10 6V12M14 6V12",
    "simsek" to "M13 3L5 14H11L10 21L19 10H13Z",
    "tup" to "M8 9A4 4 0 0 1 16 9V20H8ZM12 5V3M9 3H15M12 4C8 4 5 5 4 8M8 13H16",
    "kurtarma" to "M12 3V10M12 10A4 4 0 1 1 8 14M5 3H19",
    "kilit" to "M6 11H18V20H6ZM8.5 11V8A3.5 3.5 0 0 1 15.5 8V11M12 14.5V16.5",
    "goz" to "M2.5 12C6 6.5 18 6.5 21.5 12C18 17.5 6 17.5 2.5 12M12 9A3 3 0 1 0 12 15A3 3 0 1 0 12 9",
    "belge" to "M6 3H15L19 7V21H6ZM9 11H16M9 15H16M9 7H11",
    "terazi" to "M12 4V20M8 20H16M5 7H19M5 7L2.5 13H7.5ZM19 7L16.5 13H21.5Z",
    "carkli" to "M12 8.5A3.5 3.5 0 1 0 12 15.5A3.5 3.5 0 1 0 12 8.5M12 3V6M12 18V21M3 12H6M18 12H21M5.6 5.6L7.8 7.8M16.2 16.2L18.4 18.4M18.4 5.6L16.2 7.8M7.8 16.2L5.6 18.4",
    "canta" to "M4 8H20V19H4ZM9 8V5H15V8M12 11V16M9.5 13.5H14.5",
)

private val bellek = HashMap<String, ImageVector>()

fun simge(ad: String): ImageVector = bellek.getOrPut(ad) {
    ImageVector.Builder(ad, 24.dp, 24.dp, 24f, 24f).addPath(
        PathParser().parsePathString(yollar[ad] ?: yollar.getValue("tamam")).toNodes(),
        stroke = SolidColor(Color.White), strokeLineWidth = 1.8f, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round,
    ).build()
}

fun simgeVar(ad: String) = ad in yollar
