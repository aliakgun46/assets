package com.nobet.arayuz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nobet.motor.BlokTuru
import com.nobet.motor.Kutuphane
import com.nobet.motor.Madde
import com.nobet.motor.MaddeBlogu

@Composable
internal fun BaglantiSatiri(ad: String, alt: String, tik: () -> Unit) =
    Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable(role = Role.Button, onClick = tik).padding(vertical = 6.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) { Metin(ad, Yazi.govdeKalin); if (alt.isNotEmpty()) Metin(alt, Yazi.kucuk, r = renk.soluk) }
        Icon(simge("geri"), null, Modifier.size(18.dp).rotate(180f), renk.soluk)
    }

@Composable
internal fun KutuphaneEkrani(vm: OyunVM, k: Kutuphane) = Column(Modifier.fillMaxSize()) {
    UstBar("Kütüphane", vm::anaya)
    OutlinedTextField(vm.arama, { vm.arama = it }, Modifier.fillMaxWidth().padding(horizontal = 16.dp), singleLine = true, shape = Kose, textStyle = Yazi.govde,
        label = { androidx.compose.material3.Text("Ara", style = Yazi.govde) },
        trailingIcon = if (vm.arama.isEmpty()) null else { { SimgeDugme("kapat", "Aramayı temizle") { vm.arama = "" } } },
        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = renk.metin, focusedLabelColor = renk.metin, cursorColor = renk.metin, unfocusedBorderColor = renk.soluk, unfocusedLabelColor = renk.soluk))
    Column(Modifier.weight(1f).verticalScroll(vm.kutuphaneKaydir).padding(16.dp), Arrangement.spacedBy(14.dp)) {
        val aranan = vm.arama.trim()
        val bolumler = k.bolumler.map { b -> b to b.maddeler.filter { aranan.isEmpty() || it.icerir(aranan) } }.filter { it.second.isNotEmpty() }
        if (bolumler.isEmpty()) Metin("Sonuç yok. Başka bir kelime dene.", Yazi.govde, r = renk.soluk)
        bolumler.forEach { (b, m) -> Blok(b.ad) { m.forEach { x -> BaglantiSatiri(x.baslik, x.ozet) { vm.maddeAc(x.id) } } } }
        if (k.maddeler.any { it.uzmanOnayi == null }) Metin("Taslak: kartların tıbbi içeriğini henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
    }
}

@Composable
private fun Egri(b: MaddeBlogu) {
    val c = renk.iyi
    Canvas(Modifier.fillMaxWidth().height(64.dp).clip(Kose).background(Color(0xFF04090F)).clipToBounds()) {
        val y = Path(); var x = 0f
        while (x <= size.width) {
            val yy = size.height * (.74f - .55f * dalga(b.ritim, x / size.width * 5f, b.nabiz))
            if (x == 0f) y.moveTo(x, yy) else y.lineTo(x, yy)
            x += 1f
        }
        drawPath(y, c, style = Stroke(2.dp.toPx()))
    }
}

@Composable
internal fun MaddeEkrani(vm: OyunVM, m: Madde, geri: () -> Unit) = Column(Modifier.fillMaxSize()) {
    UstBar(m.baslik, geri)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(14.dp)) {
        Metin(m.ozet, Yazi.govde, r = renk.soluk)
        m.bloklar.forEach { b -> Blok(b.ad) {
            if (b.ritim != null) Egri(b)
            b.satirlar.forEachIndexed { i, s -> when (b.tur) {
                BlokTuru.TABLO -> Row(Modifier.fillMaxWidth().semantics(true) {}, Arrangement.spacedBy(12.dp)) {
                    Metin(s.substringBefore("|"), Yazi.govde, Modifier.weight(1f), renk.soluk)
                    Metin(s.substringAfter("|"), Yazi.govdeKalin, Modifier.weight(1.2f), hiza = TextAlign.End)
                }
                BlokTuru.SIRALI -> Row(Modifier.semantics(true) {}, Arrangement.spacedBy(10.dp)) { Metin("${i + 1}", Yazi.sayi, Modifier.widthIn(min = 18.dp), renk.soluk); Metin(s, Yazi.govde, Modifier.weight(1f)) }
                BlokTuru.LISTE -> Metin(s, Yazi.govde)
            } }
        } }
        val vakalar = m.vakalar.mapNotNull(vm::vakaBul)
        if (vakalar.isNotEmpty()) Blok("Vakada dene") { vakalar.forEach { v -> BaglantiSatiri(v.baslik, v.kategori) { vm.vakaAc(v) } } }
        if (m.uzmanOnayi == null) Metin("Taslak: bu kartın tıbbi içeriğini henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
        Metin("Kaynak: ${m.kaynak}", Yazi.kucuk, Modifier.padding(bottom = 16.dp), renk.soluk)
    }
}
