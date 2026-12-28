package com.nobet.arayuz

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.nobet.motor.SoruBankasi
import com.nobet.motor.SoruTuru

@Composable
private fun OranCizgisi(oran: Float) = Box(Modifier.fillMaxWidth().height(6.dp).clip(Kose).background(renk.kartUst)) {
    if (oran > 0) Box(Modifier.fillMaxWidth(oran).fillMaxHeight().clip(Kose).background(renk.iyi))
}

@Composable
private fun Satir(isaret: String, ad: String, alt: String, oran: Float?, etiket: String, etkin: Boolean = true, tik: () -> Unit) =
    Row(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(enabled = etkin, onClickLabel = etiket, role = Role.Button, onClick = tik).padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        Icon(simge(isaret), null, Modifier.size(28.dp), if (etkin) renk.metin else renk.soluk)
        Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
            Metin(ad, Yazi.alt, r = if (etkin) renk.metin else renk.soluk)
            Metin(alt, Yazi.kucuk, r = renk.soluk)
            if (oran != null) OranCizgisi(oran)
        }
    }

/** Ana ekrandaki giriş. */
@Composable
internal fun SoruBankasiKarti(vm: OyunVM, b: SoruBankasi) =
    Satir("soru", "Soru bankası", "${b.sorular.size} sorudan ${vm.bilinen(b.sorular)} tanesini bildin", vm.bilinen(b.sorular) / b.sorular.size.toFloat(), "Soru bankasını aç", tik = vm::sorulariAc)

@Composable
internal fun SorularEkrani(vm: OyunVM, b: SoruBankasi) = Column(Modifier.fillMaxSize()) {
    UstBar("Soru bankası", vm::anaya)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(12.dp)) {
        Metin("Her turda en fazla 10 soru gelir. Yanlış yaptıkların öne alınır.", Yazi.govde, r = renk.soluk)
        if (b.sorular.any { it.uzmanOnayi == null }) Metin("Taslak: soruların tıbbi içeriğini henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
        val yanlis = b.sorular.count { it.id in vm.yanlisSorular }
        Satir("ipucu", "Yanlışlarım", if (yanlis == 0) "Tekrar edilecek yanlışın yok" else "$yanlis soru seni bekliyor", null, "Yanlışlarımı çalış", yanlis > 0, vm::yanlislariCalis)
        b.konular.forEach { k ->
            val s = b.sorular.filter { it.konu == k.id }; val n = vm.bilinen(s)
            Satir(k.simge, k.ad, "${s.size} sorudan $n tanesini bildin", n / s.size.toFloat(), "Konuyu çalış") { vm.turBaslat(k.id) }
        }
    }
    AnaDugme("Karışık 10 soru", Modifier.fillMaxWidth().padding(16.dp)) { vm.turBaslat(null) }
}

@Composable
internal fun SoruEkrani(vm: OyunVM, t: SoruTuru) = Column(Modifier.fillMaxSize()) {
    val s = t.simdiki; val cevap = t.cevap
    val kaydir = rememberScrollState()
    LaunchedEffect(t.konum) { kaydir.scrollTo(0) }
    // Açıklama ekranın altında kalmasın.
    LaunchedEffect(cevap) { if (cevap != null) kaydir.animateScrollTo(kaydir.maxValue) }
    UstBar(t.ad, vm::sorulariAc)
    Column(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        Metin("Soru ${t.konum + 1} / ${t.sorular.size}", Yazi.kutu, r = renk.soluk)
        OranCizgisi((t.konum + if (cevap != null) 1 else 0) / t.sorular.size.toFloat())
    }
    Column(Modifier.weight(1f).verticalScroll(kaydir).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Metin(s.soru.soru, Yazi.baslik, Modifier.padding(vertical = 8.dp))
        s.secenekler.forEach { o ->
            val dogru = cevap != null && o == s.soru.dogru
            val yanlis = o == cevap && !dogru
            val r = if (dogru) renk.iyi else if (yanlis) renk.kotu else renk.kart
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(Kose).background(renk.kart).border(2.dp, r, Kose)
                .clickable(enabled = cevap == null, role = Role.Button) { vm.soruCevapla(o) }
                .semantics { if (dogru) stateDescription = "Doğru cevap" else if (yanlis) stateDescription = "Senin cevabın, yanlış" }
                .padding(16.dp, 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                Metin(o, Yazi.alt, Modifier.weight(1f), if (cevap == null || dogru || yanlis) renk.metin else renk.soluk)
                if (dogru || yanlis) Icon(simge(if (dogru) "tamam" else "kapat"), null, Modifier.size(22.dp), r)
            }
        }
        if (cevap != null) Column(Modifier.fillMaxWidth().padding(top = 4.dp).semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(6.dp)) {
            val bildi = cevap == s.soru.dogru
            Metin(if (bildi) "Doğru" else "Yanlış", Yazi.baslik, r = if (bildi) renk.iyi else renk.kotu)
            if (!bildi) Metin("Doğrusu: ${s.soru.dogru}", Yazi.govdeKalin, r = renk.iyi)
            Metin(s.soru.aciklama, Yazi.govde)
            Metin("Kaynak: ${s.soru.kaynak}", Yazi.kucuk, r = renk.soluk)
        }
    }
    AnaDugme(if (t.sonSoru) "Sonucu gör" else "Sonraki soru", Modifier.fillMaxWidth().padding(16.dp), cevap != null, vm::sonrakiSoru)
}

@Composable
internal fun TurSonuEkrani(vm: OyunVM, t: SoruTuru) = Column(Modifier.fillMaxSize()) {
    val n = t.dogruSayisi; val toplam = t.sorular.size
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(14.dp)) {
        Metin(t.ad, Yazi.dev)
        Row(Modifier.semantics(true) { contentDescription = "$toplam sorudan $n doğru" }, Arrangement.spacedBy(8.dp), Alignment.Bottom) {
            Metin("$n", Yazi.dev.copy(fontSize = Yazi.dev.fontSize * 2, lineHeight = Yazi.dev.lineHeight * 2), r = barRengi(100.0 * n / toplam))
            Metin("/ $toplam doğru", Yazi.baslik, Modifier.padding(bottom = 14.dp), renk.soluk)
        }
        if (t.yanlislar.isEmpty()) Metin("Hepsini bildin.", Yazi.govde, r = renk.iyi)
        t.yanlislar.forEach { (s, c) -> Blok(s.soru.soru) {
            Metin("Senin cevabın: $c", Yazi.govde, r = renk.kotu)
            Metin("Doğrusu: ${s.soru.dogru}", Yazi.govdeKalin, r = renk.iyi)
            Metin(s.soru.aciklama, Yazi.govde)
        } }
    }
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        YanDugme("Konular", Modifier.weight(1f), vm::sorulariAc)
        AnaDugme("Yeni tur", Modifier.weight(1f)) { vm.turBaslat(t.konu) }
    }
}
