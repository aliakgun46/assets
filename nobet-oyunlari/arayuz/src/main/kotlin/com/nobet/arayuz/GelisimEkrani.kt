package com.nobet.arayuz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.nobet.motor.Basari
import com.nobet.motor.RUTBE_SAYISI
import com.nobet.motor.rozetler
import com.nobet.motor.sonrakiRutbePuani

/** Bulunulan rütbeden sonrakine ne kadar yol alındığı. */
private fun rutbeOrani(b: Basari): Float {
    val adim = b.vakaSayisi * 100 / RUTBE_SAYISI
    return if (sonrakiRutbePuani(b.rutbe, b.vakaSayisi) == null || adim == 0) 1f else (b.toplamPuan - b.rutbe * adim) / adim.toFloat()
}

private fun kalanMetni(t: UygulamaTanimi, b: Basari) =
    sonrakiRutbePuani(b.rutbe, b.vakaSayisi)?.let { "${t.rutbeler[b.rutbe + 1]} için ${it - b.toplamPuan} puan" } ?: "En yüksek rütbedesin"

@Composable
private fun RozetSimgesi(isaret: String, kazanildi: Boolean) = Box(Modifier.size(44.dp).clip(CircleShape).background(if (kazanildi) renk.uyari else renk.kartUst), Alignment.Center) {
    Icon(simge(isaret), null, Modifier.size(24.dp), if (kazanildi) renk.zemin else renk.soluk)
}

@Composable
internal fun RutbeSatiri(t: UygulamaTanimi, vm: OyunVM) =
    Row(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Rütbe ve rozetleri aç", role = Role.Button, onClick = vm::gelisimAc).padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        RozetSimgesi("rozet", true)
        Column(Modifier.weight(1f), Arrangement.spacedBy(6.dp)) {
            Metin(t.rutbeler[vm.basari.rutbe], Yazi.alt)
            OranCizgisi(rutbeOrani(vm.basari))
            Metin("${kalanMetni(t, vm.basari)} · ${vm.rozetler.size}/${rozetler(vm.basari).size} rozet", Yazi.kucuk, r = renk.soluk)
        }
    }

@Composable
internal fun YenilikBlogu(t: UygulamaTanimi, y: Yenilik) {
    if (y.rutbe == null && y.seri == null && y.rozetler.isEmpty()) return
    Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kartUst).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        @Composable fun satir(isaret: String, ad: String, alt: String) = Row(Modifier.semantics(true) {}, Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
            RozetSimgesi(isaret, true); Column(Modifier.weight(1f)) { Metin(ad, Yazi.alt); Metin(alt, Yazi.kucuk, r = renk.soluk) }
        }
        y.rutbe?.let { satir("rozet", "Yeni rütbe: ${t.rutbeler[it]}", "Toplam puanınla yükseldin") }
        y.seri?.let { satir("takvim", "Günün vakası tamam", "Seri: $it gün") }
        y.rozetler.forEach { satir(it.simge, "Yeni rozet: ${it.ad}", it.aciklama) }
    }
}

@Composable
internal fun GelisimEkrani(t: UygulamaTanimi, vm: OyunVM) = Column(Modifier.fillMaxSize()) {
    val b = vm.basari
    UstBar("Rütbe ve rozetler", vm::anaya)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(14.dp)) {
        Metin(t.rutbeler[b.rutbe], Yazi.dev)
        OranCizgisi(rutbeOrani(b))
        Metin("${kalanMetni(t, b)}. Her vakanın en iyi puanı toplanır: ${b.toplamPuan} / ${b.vakaSayisi * 100}", Yazi.govde, r = renk.soluk)
        Blok("Rütbeler") {
            t.rutbeler.forEachIndexed { i, ad -> Row(Modifier.fillMaxWidth().semantics(true) {}, Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
                if (i <= b.rutbe) Icon(simge("tamam"), "Açıldı", Modifier.size(20.dp), renk.iyi) else Spacer(Modifier.size(20.dp))
                Metin(ad, if (i == b.rutbe) Yazi.govdeKalin else Yazi.govde, Modifier.weight(1f), if (i <= b.rutbe) renk.metin else renk.soluk)
                Metin("${i * b.vakaSayisi * 100 / RUTBE_SAYISI} puan", Yazi.kutu, r = renk.soluk)
            } }
            Metin("Rütbeler oyuna özeldir, meslekî unvan değildir.", Yazi.kucuk, r = renk.soluk)
        }
        Metin("Rozetler (${vm.rozetler.size}/${rozetler(vm.basari).size})", Yazi.baslik)
        rozetler(vm.basari).sortedBy { it.id !in vm.rozetler }.forEach { x ->
            val var_ = x.id in vm.rozetler; val hedef = x.hedef(b); val deger = x.deger(b).coerceAtMost(hedef)
            Row(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).semantics(true) { stateDescription = if (var_) "Kazanıldı" else "$hedef üzerinden $deger" }.padding(14.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
                RozetSimgesi(x.simge, var_)
                Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) { Metin(x.ad, Yazi.alt); Metin(x.aciklama, Yazi.kucuk, r = renk.soluk) }
                if (!var_ && hedef > 1) Metin("$deger/$hedef", Yazi.kutu, r = renk.soluk)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
