package com.nobet.arayuz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
internal fun Blok(ad: String, icerik: @Composable ColumnScope.() -> Unit) =
    Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).padding(16.dp), Arrangement.spacedBy(10.dp)) { Metin(ad, Yazi.alt); icerik() }

@Composable
private fun Kalem(ad: String, deger: String, r: Color = renk.metin) = Row(Modifier.semantics(true) {}, verticalAlignment = Alignment.CenterVertically) {
    Metin(ad, Yazi.govde, Modifier.weight(1f), renk.soluk); Metin(deger, Yazi.sayi, r = r)
}

@Composable
internal fun SonucEkrani(t: UygulamaTanimi, vm: OyunVM, e: Ekran.Sonuc) {
    val p = e.puan
    val v = vm.oyun?.vaka ?: return
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(14.dp)) {
            Metin(if (p.kayip) t.kayipBasligi else t.teslimBasligi, Yazi.dev)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.semantics(true) { contentDescription = "100 üzerinden ${p.toplam} puan" }) {
                Metin("${p.toplam}", Yazi.dev.copy(fontSize = Yazi.dev.fontSize * 2, lineHeight = Yazi.dev.lineHeight * 2), r = barRengi(p.toplam.toDouble()))
                Metin("/ 100", Yazi.baslik, Modifier.padding(bottom = 14.dp), renk.soluk)
                if (e.rekor) Box(Modifier.padding(bottom = 16.dp)) { Etiket("Yeni rekor", true) }
            }
            YenilikBlogu(t, e.yeni)
            Blok("Puanın nereden geldi") {
                Kalem("Zorunlu adımlar", "${p.adimlar} / 50"); Kalem("Doğru sıra", "${p.sira} / 15"); Kalem("Süre", "${p.sure} / 15")
                Kalem(v.teslim.ad, "${p.teslim} / 10"); Kalem("Olay yeri güvenliği", "${p.guvenlik} / 10")
                if (p.zararCezasi > 0) Kalem("Zararlı müdahale", "-${p.zararCezasi}", renk.kotu)
                if (p.ipucuCezasi > 0) Kalem("İpucu", "-${p.ipucuCezasi}", renk.uyari)
                if (p.kayip) Metin("Kaybedilen vakada en fazla 40 puan alınır.", Yazi.kucuk, r = renk.soluk)
            }
            p.secim?.let { s -> Blok("${v.teslim.ad} ${if (s.dogru) "doğru" else "yanlış"}: ${s.metin}") {
                Metin(s.aciklama, Yazi.govde)
                if (!s.dogru) v.teslim.secenekler.first { it.dogru }.let { Metin("Doğrusu: ${it.metin}. ${it.aciklama}", Yazi.govde, r = renk.iyi) }
            } }
            if (p.zararlar.isNotEmpty()) Blok("Zararlı müdahaleler") {
                p.zararlar.forEach { Column { Metin(it.ad, Yazi.govdeKalin, r = renk.kotu); Metin(it.aciklama, Yazi.govde) } }
            }
            Blok("Doğru yaklaşım") {
                p.dogruSira.forEach { a -> Row(Modifier.semantics(true) {}, Arrangement.spacedBy(10.dp)) {
                    Icon(simge(if (a.yapildi) "tamam" else "kapat"), if (a.yapildi) "Yapıldı" else "Atlandı", Modifier.size(22.dp), if (a.yapildi) renk.iyi else renk.kotu)
                    Column(Modifier.weight(1f)) { Metin(a.islem.ad, Yazi.govdeKalin); Metin(a.islem.gerekce, Yazi.kucuk, r = renk.soluk) }
                    Metin(a.sure?.let(::saat) ?: "Atlandı", Yazi.kutu, r = renk.soluk)
                } }
            }
            val okunacak = vm.kutuphane?.maddeler.orEmpty().filter { v.id in it.vakalar }
            if (okunacak.isNotEmpty()) Blok("Kütüphanede oku") { okunacak.forEach { m -> BaglantiSatiri(m.baslik, m.ozet) { vm.maddeAc(m.id) } } }
            Metin("Kaynak: ${v.kaynak}", Yazi.kucuk, r = renk.soluk)
        }
        Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            YanDugme("Ana ekran", Modifier.weight(1f), vm::anaya)
            AnaDugme("Tekrar oyna", Modifier.weight(1f)) { vm.vakaAc(v) }
        }
    }
}
