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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.nobet.motor.*
import com.nobet.veri.VakaGirdisi
import kotlinx.coroutines.delay

/** [oran] 1 ise sahnenin tam genişliği, küçükse ortasına yakınlaşmış hâli görünür. */
@Composable
fun Kapak(s: Sahne?, modifier: Modifier, oran: Float = 1f) = Canvas(modifier.clipToBounds()) {
    if (s != null) { val k = size.width / (s.en * oran); translate(-s.en * (1 - oran) / 2 * k, s.odakY?.let { (size.height / 2 - it * k).coerceIn(minOf(0f, size.height - s.boy * k), 0f) } ?: if (oran < 1) -40f * k else 0f) { scale(k, k, Offset.Zero) { val kucuk = s.kucuk; if (oran < 1 && kucuk != null) kucuk(this) else s.ciz(this, null, 0f) } } }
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
    val hazir = vm.vakalar.filterIsInstance<VakaGirdisi.Hazir>().map { it.vaka }
    val siradaki = hazir.firstOrNull { vm.ilerleme.enIyi(it.id) == null && vm.acik(it) }
    vm.egitim?.let { EgitimBlogu(vm, it) }
    RutbeSatiri(t, vm)
    siradaki?.let { v -> VakaKarti(t, v, "Sıradaki vaka") { vm.vakaAc(v) } }
    vm.gunluk?.let { v -> if (siradaki == null) { VakaKarti(t, v, "Günün vakası") { vm.vakaAc(v) }; Metin(seriMetni(vm), Yazi.govde, r = renk.soluk) } else GunlukSatiri(vm, v) { vm.vakaAc(v) } }
    // Büyük yazıda kutular yan yana sığmaz.
    val karolar: @Composable (Modifier) -> Unit = { m ->
        vm.sorular?.let { b -> Karo("soru", "Soru bankası", "${vm.basari.dogruSoru}/${b.sorular.size} bildin", m, vm::sorulariAc) }
        vm.kutuphane?.let { k -> Karo("kitap", "Kütüphane", "${k.maddeler.size} bilgi kartı", m, vm::kutuphaneAc) }
    }
    if (LocalDensity.current.fontScale > 1.25f) karolar(Modifier.fillMaxWidth())
    else Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(12.dp)) { karolar(Modifier.weight(1f).fillMaxHeight()) }
    Metin("Bütün vakalar (${hazir.count { vm.ilerleme.enIyi(it.id) != null }}/${hazir.size} oynandı)", Yazi.baslik)
    vm.vakalar.sortedBy { (it as? VakaGirdisi.Hazir)?.vaka?.kategori ?: "~" }.forEach { g ->
        when (g) {
            is VakaGirdisi.Hazir -> VakaSatiri(t, g.vaka, vm.ilerleme.enIyi(g.id), vm.egitim?.eksikDersler(g.id).orEmpty().size) { vm.vakaAc(g.vaka) }
            is VakaGirdisi.Bozuk -> Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).padding(16.dp)) {
                Metin("Bu vaka açılamadı", Yazi.alt, r = renk.soluk)
                Metin("Uygulamayı güncellemeyi dene.", Yazi.kucuk, r = renk.soluk)
            }
        }
    }
    Metin(t.uyari, Yazi.kucuk, r = renk.soluk)
}

@Composable
internal fun Karo(isaret: String, ad: String, alt: String, modifier: Modifier, tik: () -> Unit) =
    Column(modifier.clip(Kose).background(renk.kart).clickable(onClickLabel = "Aç", role = Role.Button, onClick = tik).padding(16.dp), Arrangement.spacedBy(6.dp)) {
        Icon(simge(isaret), null, Modifier.size(28.dp), renk.metin)
        Metin(ad, Yazi.alt); Metin(alt, Yazi.kucuk, r = renk.soluk)
    }

private fun seriMetni(vm: OyunVM): String {
    val s = vm.basari.seri; val n = s.gecerli(vm.bugun)
    return if (s.bugunBitti(vm.bugun)) "Bugünkü tamam. Seri: $n gün" else if (n > 0) "$n günlük serini bugün sürdür" else "Bugün tamamla, seriyi başlat"
}

@Composable
private fun GunlukSatiri(vm: OyunVM, v: Vaka, tik: () -> Unit) =
    Row(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Vakayı aç", role = Role.Button, onClick = tik).padding(16.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        val bitti = vm.basari.seri.bugunBitti(vm.bugun)
        Icon(simge(if (bitti) "tamam" else "takvim"), null, Modifier.size(28.dp), if (bitti) renk.iyi else renk.uyari)
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Metin("Günün vakası", Yazi.kutu, r = renk.soluk); Metin(v.baslik, Yazi.alt); Metin(seriMetni(vm), Yazi.kucuk, r = renk.soluk)
        }
    }

@Composable
private fun VakaSatiri(t: UygulamaTanimi, v: Vaka, enIyi: Int?, eksikDers: Int, tik: () -> Unit) =
    Row(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Vakayı aç", role = Role.Button, onClick = tik), verticalAlignment = Alignment.CenterVertically) {
        Kapak(t.sahneler[v.sahne], Modifier.size(104.dp, 92.dp), .52f)
        Column(Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 10.dp), Arrangement.spacedBy(4.dp)) {
            Metin(v.baslik, Yazi.alt)
            Metin(if (eksikDers > 0) "Önce $eksikDers ders" else if (v.taslak) "${v.kategori} · Taslak" else v.kategori, Yazi.kucuk, r = renk.soluk)
        }
        if (eksikDers > 0) Icon(simge("kilit"), "Kilitli", Modifier.padding(end = 16.dp).size(24.dp), renk.soluk)
        if (enIyi != null) Metin("$enIyi", Yazi.baslik, Modifier.padding(end = 16.dp).semantics { contentDescription = "En iyi puan $enIyi" }, barRengi(enIyi.toDouble()))
    }

@Composable
private fun VakaKarti(t: UygulamaTanimi, v: Vaka, etiket: String, tik: () -> Unit) =
    Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Vakayı aç", role = Role.Button, onClick = tik)) {
        Kapak(t.sahneler[v.sahne], Modifier.fillMaxWidth().height(230.dp))
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiket(etiket); Etiket(v.kategori)
                if (v.taslak) Etiket("Taslak", true)
            }
            Metin(v.baslik, Yazi.baslik)
            Metin(v.anons, Yazi.govde, r = renk.soluk)
        }
    }

@Composable
internal fun UstBar(ad: String, geri: () -> Unit) = Row(Modifier.fillMaxWidth().padding(12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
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
        Bilgi("Yer", v.yer); Bilgi(t.kisiBasligi, v.kisi); Bilgi("İlk bakışta", v.ilkBakis)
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
                    Zorluk.ZOR -> t.zorAciklama
                }, Yazi.kucuk, r = renk.soluk)
            }
        }
        if (v.taslak) Metin("Taslak vaka: içeriğini henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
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
        Canvas(Modifier.fillMaxSize()) {
            t.yolSahnesi(this, z)
            // Yazılar her görselin üstünde okunsun.
            drawRect(Brush.verticalGradient(0f to t.renkler.zemin.copy(alpha = .88f), .34f to Color.Transparent, .8f to Color.Transparent, 1f to t.renkler.zemin.copy(alpha = .85f)))
        }
        Column(Modifier.align(Alignment.TopCenter).padding(top = 72.dp, start = 24.dp, end = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Metin(t.yolMetni, Yazi.dev)
            Metin(vm.oyun?.vaka?.yer.orEmpty(), Yazi.alt)
        }
        Metin("Atlamak için dokun", Yazi.govde, Modifier.align(Alignment.BottomCenter).padding(32.dp))
    }
}
