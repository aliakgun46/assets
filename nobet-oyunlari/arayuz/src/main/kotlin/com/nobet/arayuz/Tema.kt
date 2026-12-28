package com.nobet.arayuz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Her uygulama kendi renklerini verir. */
data class Renkler(
    val zemin: Color, val kart: Color, val kartUst: Color, val metin: Color, val soluk: Color,
    val ana: Color, val anaUstu: Color, val iyi: Color, val uyari: Color, val kotu: Color,
)

val LocalRenkler = staticCompositionLocalOf<Renkler> { error("Renkler verilmedi") }
val renk @Composable get() = LocalRenkler.current

val Saira = FontFamily(Font(R.font.saira_yari, FontWeight.SemiBold), Font(R.font.saira_kalin, FontWeight.Bold))
val Mulish = FontFamily(Font(R.font.mulish_orta, FontWeight.Medium), Font(R.font.mulish_kalin, FontWeight.Bold))

object Yazi {
    val dev = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 34.sp, lineHeight = 38.sp)
    val baslik = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 23.sp, lineHeight = 28.sp)
    val alt = TextStyle(fontFamily = Saira, fontWeight = FontWeight.SemiBold, fontSize = 17.sp, lineHeight = 22.sp)
    val govde = TextStyle(fontFamily = Mulish, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp)
    val govdeKalin = govde.copy(fontWeight = FontWeight.Bold)
    val kucuk = TextStyle(fontFamily = Mulish, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp)
    val kutu = TextStyle(fontFamily = Saira, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 15.sp)
    val sayi = TextStyle(fontFamily = Saira, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum")
}

@Composable
fun NobetTema(renkler: Renkler, icerik: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRenkler provides renkler) {
        MaterialTheme(
            colorScheme = darkColorScheme(
                primary = renkler.ana, onPrimary = renkler.anaUstu, background = renkler.zemin, onBackground = renkler.metin,
                surface = renkler.kart, onSurface = renkler.metin, surfaceContainerHigh = renkler.kart, surfaceContainerLow = renkler.kart,
                onSurfaceVariant = renkler.soluk, error = renkler.kotu,
            ),
            content = icerik,
        )
    }
}

@Composable
fun Metin(t: String, stil: TextStyle, modifier: Modifier = Modifier, r: Color = renk.metin, hiza: TextAlign? = null, satir: Int = Int.MAX_VALUE) =
    Text(t, modifier, color = r, style = stil, textAlign = hiza, maxLines = satir, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)

val Kose = RoundedCornerShape(14.dp)

@Composable
fun AnaDugme(ad: String, modifier: Modifier = Modifier, etkin: Boolean = true, tik: () -> Unit) =
    Button(tik, modifier.heightIn(min = 54.dp), etkin, Kose, ButtonDefaults.buttonColors(renk.ana, renk.anaUstu, renk.kartUst, renk.soluk)) {
        Text(ad, style = Yazi.alt, textAlign = TextAlign.Center)
    }

@Composable
fun YanDugme(ad: String, modifier: Modifier = Modifier, tik: () -> Unit) =
    Button(tik, modifier.heightIn(min = 54.dp), true, Kose, ButtonDefaults.buttonColors(renk.kartUst, renk.metin)) {
        Text(ad, style = Yazi.alt, textAlign = TextAlign.Center)
    }

@Composable
fun SimgeDugme(simge: String, ad: String, modifier: Modifier = Modifier, tik: () -> Unit) =
    Box(modifier.size(48.dp).clip(Kose).background(renk.kart).clickable(onClickLabel = ad, role = Role.Button, onClick = tik), Alignment.Center) {
        Icon(simge(simge), ad, Modifier.size(24.dp), renk.metin)
    }
