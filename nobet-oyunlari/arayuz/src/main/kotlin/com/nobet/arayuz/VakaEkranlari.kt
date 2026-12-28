package com.nobet.arayuz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.nobet.motor.*
import com.nobet.veri.VakaGirdisi
import kotlinx.coroutines.delay

@Composable
fun Kapak(s: Sahne?, modifier: Modifier) = Canvas(modifier.clipToBounds()) {
    if (s != null) { val k = size.width / s.en; scale(k, k, androidx.compose.ui.geometry.Offset.Zero) { s.ciz(this, null, 0f) } }
}

@Composable
fun Etiket(t: String, uyari: Boolean = false) = Metin(t, Yazi.kutu, Modifier.clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
    .background(if (uyari) renk.uyari else renk.kartUst).padding(horizontal = 8.dp, vertical = 4.dp), if (uyari) renk.zemin else renk.metin)

@Composable
internal fun AnaEkran(t: UygulamaTanimi, vm: OyunVM) = Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(16.dp)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Metin(t.ad, Yazi.dev)
            Metin(t.slogan, Yazi.govde, r = renk.soluk)
        }
        SimgeDugme(if (vm.ses) "ses" else "sessiz", if (vm.ses) "Sesi kapat" else "Sesi aç", tik = vm::sesDegistir)
    }
    vm.yarimKalan?.let { k ->
        Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).padding(16.dp), Arrangement.spacedBy(12.dp)) {
            Metin("Yarım kalan vaka", Yazi.alt)
            Metin("${vm.vakaBul(k.vakaId)?.baslik.orEmpty()}, ${saat(k.sure)}", Yazi.govde, r = renk.soluk)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnaDugme("Devam et", Modifier.weight(1f), tik = vm::devamEt)
                YanDugme("Sil", tik = vm::kayitSil)
            }
        }
    }
    vm.vakalar.forEach { g ->
        when (g) {
            is VakaGirdisi.Hazir -> VakaKarti(t, g.vaka, vm.ilerleme.enIyi(g.id)) { vm.vakaAc(g.vaka) }
            is VakaGirdisi.Bozuk -> Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).padding(16.dp)) {
                Metin("Bu vaka açılamadı", Yazi.alt, r = renk.soluk)
                Metin("Uygulamayı güncellemeyi dene.", Yazi.kucuk, r = renk.soluk)
            }
        }
    }
    Metin(t.uyari, Yazi.kucuk, r = renk.soluk)
}

@Composable
private fun VakaKarti(t: UygulamaTanimi, v: Vaka, enIyi: Int?, tik: () -> Unit) =
    Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Vakayı aç", role = Role.Button, onClick = tik)) {
        Kapak(t.sahneler[v.sahne], Modifier.fillMaxWidth().height(230.dp))
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiket(v.kategori)
                if (v.taslak) Etiket("Taslak", true)
                if (enIyi != null) Etiket("En iyi $enIyi")
            }
            Metin(v.baslik, Yazi.baslik)
            Metin(v.anons, Yazi.govde, r = renk.soluk)
        }
    }

@Composable
private fun UstBar(ad: String, geri: () -> Unit) = Row(Modifier.fillMaxWidth().padding(12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
    SimgeDugme("geri", "Geri", tik = geri)
    Metin(ad, Yazi.baslik)
}

@Composable
private fun Bilgi(ad: String, metin: String) = Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Metin(ad, Yazi.kutu, r = renk.soluk); Metin(metin, Yazi.govde)
}

@Composable
internal fun BrifingEkrani(t: UygulamaTanimi, vm: OyunVM, v: Vaka) = Column(Modifier.fillMaxSize()) {
    UstBar("Anons", vm::anaya)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(16.dp)) {
        Metin(v.baslik, Yazi.dev)
        Metin(v.anons, Yazi.alt, r = renk.uyari)
        Bilgi("Yer", v.yer); Bilgi("Hasta", v.kisi); Bilgi("İlk bakışta", v.ilkBakis)
        Metin("Zorluk", Yazi.kutu, r = renk.soluk)
        Zorluk.entries.forEach { z ->
            val secili = vm.zorluk == z
            Row(Modifier.fillMaxWidth().clip(Kose).background(if (secili) renk.kartUst else renk.kart)
                .border(2.dp, if (secili) renk.ana else renk.kart, Kose)
                .selectable(secili, role = Role.RadioButton) { vm.zorluk = z }.padding(14.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Metin(when (z) { Zorluk.KOLAY -> "Kolay"; Zorluk.ORTA -> "Orta"; Zorluk.ZOR -> "Zor" }, Yazi.alt, Modifier.width(64.dp))
                Metin(when (z) {
                    Zorluk.KOLAY -> "Sınırsız ipucu, hazır çanta"
                    Zorluk.ORTA -> "3 ipucu, her biri 3 puan. Çantayı sen seçersin"
                    Zorluk.ZOR -> "İpucu yok, hasta daha hızlı kötüleşir"
                }, Yazi.kucuk, r = renk.soluk)
            }
        }
        if (v.taslak) Metin("Taslak vaka: tıbbi içeriği henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
        Spacer(Modifier.height(4.dp))
    }
    AnaDugme(if (vm.zorluk == Zorluk.KOLAY) "Yola çık" else "Çantayı hazırla", Modifier.fillMaxWidth().padding(16.dp)) {
        if (vm.zorluk == Zorluk.KOLAY) vm.yolaCik(v, v.malzemeler.filter { it.onerilen }.map { it.id }.toSet()) else vm.hazirlik(v)
    }
}

@Composable
internal fun HazirlikEkrani(vm: OyunVM, v: Vaka) {
    var secili by rememberSaveable { mutableStateOf(listOf<String>()) }
    Column(Modifier.fillMaxSize()) {
        UstBar("Çantayı hazırla") { vm.vakaAc(v) }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
            Metin("En fazla ${v.cantaSiniri} parça taşıyabilirsin. Eksik kalanı araçtan getirmek $EKSIK_MALZEME_SURESI saniye sürer.", Yazi.govde, r = renk.soluk)
            Metin("${secili.size} / ${v.cantaSiniri} parça", Yazi.alt)
            v.malzemeler.forEach { m ->
                val var_ = m.id in secili
                val dolu = !var_ && secili.size >= v.cantaSiniri
                Row(Modifier.fillMaxWidth().heightIn(min = 52.dp).clip(Kose).background(if (var_) renk.kartUst else renk.kart)
                    .border(2.dp, if (var_) renk.iyi else renk.kart, Kose)
                    .toggleable(var_, enabled = !dolu, role = Role.Checkbox) { secili = if (it) secili + m.id else secili - m.id }
                    .padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Metin(m.ad, Yazi.govde, Modifier.weight(1f), if (dolu) renk.soluk else renk.metin)
                    if (var_) Icon(simge("tamam"), null, Modifier.size(22.dp), renk.iyi)
                }
            }
        }
        AnaDugme("Yola çık", Modifier.fillMaxWidth().padding(16.dp)) { vm.yolaCik(v, secili.toSet()) }
    }
}

@Composable
internal fun YolEkrani(t: UygulamaTanimi, vm: OyunVM) {
    LaunchedEffect(Unit) { delay(3500); vm.ulastin() }
    val z by zaman()
    Box(Modifier.fillMaxSize().clickable(onClickLabel = "Atla", onClick = vm::ulastin)) {
        Canvas(Modifier.fillMaxSize()) { t.yolSahnesi(this, z) }
        Column(Modifier.align(Alignment.TopCenter).padding(top = 72.dp, start = 24.dp, end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Metin(t.yolMetni, Yazi.dev)
            Metin(vm.oyun?.vaka?.yer.orEmpty(), Yazi.alt, r = renk.soluk)
        }
        Metin("Atlamak için dokun", Yazi.govde, Modifier.align(Alignment.BottomCenter).padding(32.dp))
    }
}
