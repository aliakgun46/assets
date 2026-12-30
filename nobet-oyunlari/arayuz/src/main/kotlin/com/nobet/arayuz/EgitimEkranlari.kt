package com.nobet.arayuz

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import com.nobet.motor.*

private fun <T> adet(l: Collection<T>, f: (T) -> Boolean) = l.count(f)

@Composable
internal fun Resim(ad: String, modifier: Modifier = Modifier) {
    val r = remember(ad) { Gorseller.resim(ad) }
    if (r != null) Image(r, null, modifier.fillMaxWidth().aspectRatio(1.5f).clip(Kose), contentScale = ContentScale.Crop)
}

@Composable
private fun Kart(modifier: Modifier = Modifier, icerik: @Composable ColumnScope.() -> Unit) =
    Column(modifier.fillMaxWidth().clip(Kose).background(renk.kart).padding(16.dp), Arrangement.spacedBy(12.dp), content = icerik)

/** Ana ekranda sıradaki eğitim adımı ve kısa yollar. */
@Composable
internal fun EgitimBlogu(vm: OyunVM, e: EgitimDurumu) {
    val s = e.siradaki
    if (e.seviyeNotu == null && e.bitenSayisi == 0) Kart {
        Metin("Önce seviyeni gör", Yazi.baslik)
        Metin("${e.dersSayisi} kısa soru. Zayıf olduğun dersler öne alınır.", Yazi.govde, r = renk.soluk)
        AnaDugme("Seviye testine başla", Modifier.fillMaxWidth()) { e.sinavAc(SinavTuru.SEVIYE) }
        YanDugme("Testi geç, derslere başla", Modifier.fillMaxWidth(), e::derslerAc)
    } else if (s != null) Kart {
        Resim(s.gorsel)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { Etiket("Sıradaki ders"); if (s.id in e.zayif) Etiket("Testte yanlış yaptın", true) }
        Metin(s.baslik, Yazi.baslik); Metin(s.ozet, Yazi.govde, r = renk.soluk)
        AnaDugme("Derse başla", Modifier.fillMaxWidth()) { e.dersAc(s) }
    } else Kart {
        Metin(if (e.gecti) "Son sınavı geçtin" else "Son sınava hazırsın", Yazi.baslik)
        Metin(if (e.gecti) "En iyi notun ${e.sinavNotu}. İstersen yeniden dene." else "Bütün dersler bitti. Geçmek için 100 üzerinden $GECME_NOTU gerekir.", Yazi.govde, r = renk.soluk)
        AnaDugme(if (e.gecti) "Sınavı yeniden çöz" else "Son sınava başla", Modifier.fillMaxWidth()) { e.sinavAc(SinavTuru.SON) }
    }
    val karolar: @Composable (Modifier) -> Unit = { m ->
        Karo("kitap", "Dersler", "${e.bitenSayisi}/${e.dersSayisi} bitti", m, e::derslerAc)
        Karo("goz", "Tehlike avı", "${adet(e.egitim.avlar) { e.avPuani(it.id) != null }}/${e.egitim.avlar.size} oynandı", m, e::avlarAc)
    }
    if (LocalDensity.current.fontScale > 1.25f) karolar(Modifier.fillMaxWidth())
    else Row(Modifier.height(IntrinsicSize.Max), Arrangement.spacedBy(12.dp)) { karolar(Modifier.weight(1f).fillMaxHeight()) }
}

@Composable
internal fun DerslerEkrani(vm: OyunVM, e: EgitimDurumu) = Column(Modifier.fillMaxSize()) {
    UstBar("Dersler", vm::anaya)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(14.dp)) {
        OranCizgisi(e.bitenSayisi / e.dersSayisi.toFloat())
        Metin("${e.dersSayisi} dersten ${e.bitenSayisi} tanesi bitti. Dersler bittikçe vakalar açılır.", Yazi.govde, r = renk.soluk)
        if (e.tekrar.isNotEmpty()) Metin("Sınav hakların bitti. Yeniden sınava girmek için ${e.tekrar.size} dersi tekrar bitir.", Yazi.govde, r = renk.uyari)
        e.egitim.bolumler.forEach { b ->
            Row(Modifier.padding(top = 6.dp).semantics { heading() }, Arrangement.spacedBy(10.dp), Alignment.CenterVertically) { Icon(simge(b.simge), null, Modifier.size(24.dp), renk.metin); Metin(b.ad, Yazi.baslik) }
            b.dersler.forEach { d ->
                val bitti = e.bitti(d.id)
                Row(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Dersi aç", role = Role.Button) { e.dersAc(d) }
                    .semantics { stateDescription = if (bitti) "Bitti" else "Bitmedi" }.padding(16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), Arrangement.spacedBy(3.dp)) {
                        Metin(d.baslik, Yazi.alt); Metin(d.ozet, Yazi.kucuk, r = renk.soluk)
                        if (!bitti && d.id in e.zayif) Metin("Testte yanlış yaptın", Yazi.kucuk, r = renk.uyari)
                    }
                    if (bitti) Icon(simge("tamam"), null, Modifier.size(24.dp), renk.iyi)
                }
            }
        }
        AnaDugme(if (e.sinavAcik) "Son sınava başla" else "Son sınav: önce ${e.dersSayisi - e.bitenSayisi} ders", Modifier.fillMaxWidth(), e.sinavAcik) { e.sinavAc(SinavTuru.SON) }
        if (e.egitim.dersler.any { it.uzmanOnayi == null }) Metin("Taslak: derslerin içeriğini henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
        Spacer(Modifier.height(8.dp))
    }
}

/** Cevap şıkkı. [r] çerçeve rengidir, null ise nötr. */
@Composable
private fun Sik(ad: String, r: androidx.compose.ui.graphics.Color?, isaret: String?, durum: String?, etkin: Boolean, secili: Boolean = false, tik: () -> Unit) =
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(Kose).background(if (secili) renk.kartUst else renk.kart).border(2.dp, r ?: renk.kart, Kose)
        .clickable(enabled = etkin, role = Role.Button, onClick = tik).semantics { if (durum != null) stateDescription = durum }.padding(16.dp, 12.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        Metin(ad, Yazi.alt, Modifier.weight(1f), if (etkin || r != null) renk.metin else renk.soluk)
        if (isaret != null) Icon(simge(isaret), null, Modifier.size(22.dp), r ?: renk.metin)
    }

@Composable
internal fun DersEkrani(e: EgitimDurumu) = Column(Modifier.fillMaxSize()) {
    val d = e.ders ?: return@Column
    val kaydir = rememberScrollState()
    LaunchedEffect(e.adim) { kaydir.scrollTo(0) }
    LaunchedEffect(e.cozuldu, e.denenen) { if (e.cozuldu || e.denenen.isNotEmpty()) kaydir.animateScrollTo(kaydir.maxValue) }
    UstBar(d.baslik, e::dersGeri)
    Column(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        Metin("${e.adim + 1} / ${e.adimSayisi}", Yazi.kutu, r = renk.soluk)
        OranCizgisi((e.adim + 1) / e.adimSayisi.toFloat())
    }
    val soru = e.araSoru
    Column(Modifier.weight(1f).verticalScroll(kaydir).padding(16.dp), Arrangement.spacedBy(14.dp)) {
        if (soru == null) {
            val s = d.sayfalar[e.adim]
            (s.gorsel ?: d.gorsel.takeIf { e.adim == 0 })?.let { Resim(it) }
            Metin(s.baslik, Yazi.baslik, Modifier.semantics { heading() }); Metin(s.metin, Yazi.govde)
            if (s.maddeler.isNotEmpty()) Kart { s.maddeler.forEach { m -> Row(Modifier.semantics(true) {}, Arrangement.spacedBy(10.dp)) {
                Icon(simge("tamam"), null, Modifier.padding(top = 2.dp).size(18.dp), renk.iyi); Metin(m, Yazi.govde, Modifier.weight(1f))
            } } }
            if (e.adim == d.sayfalar.lastIndex) {
                Metin("Kaynak: ${d.kaynak}", Yazi.kucuk, r = renk.soluk)
                if (d.uzmanOnayi == null) Metin("Taslak: bu dersin içeriğini henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
            }
        } else {
            Metin("Kontrol sorusu", Yazi.kutu, r = renk.soluk)
            Metin(soru.soru.soru, Yazi.baslik)
            soru.siklar.forEach { o ->
                val dogru = e.cozuldu && o == soru.soru.dogru; val yanlis = o in e.denenen
                Sik(o, if (dogru) renk.iyi else if (yanlis) renk.kotu else null, if (dogru) "tamam" else if (yanlis) "kapat" else null, if (dogru) "Doğru" else if (yanlis) "Yanlış" else null, !e.cozuldu && !yanlis) { e.araCevapla(o) }
            }
            if (e.cozuldu || e.denenen.isNotEmpty()) Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(6.dp)) {
                Metin(if (e.cozuldu) "Doğru" else "Bu değil, bir daha dene", Yazi.baslik, r = if (e.cozuldu) renk.iyi else renk.kotu)
                if (e.cozuldu) Metin(soru.soru.aciklama, Yazi.govde)
            }
        }
    }
    AnaDugme(if (e.adim == e.adimSayisi - 1) "Dersi bitir" else "Devam", Modifier.fillMaxWidth().padding(16.dp), soru == null || e.cozuldu, e::dersIleri)
}

@Composable
internal fun DersBittiEkrani(vm: OyunVM, e: EgitimDurumu, x: Ekran.DersBitti) = Column(Modifier.fillMaxSize()) {
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(16.dp)) {
        Metin("Ders bitti", Yazi.dev)
        Metin(e.egitim.ders(x.dersId)?.baslik.orEmpty(), Yazi.baslik, r = renk.soluk)
        OranCizgisi(e.bitenSayisi / e.dersSayisi.toFloat()); Metin("${e.dersSayisi} dersten ${e.bitenSayisi} tanesi bitti", Yazi.govde, r = renk.soluk)
        val acilan = x.acilanVakalar.mapNotNull(vm::vakaBul)
        if (acilan.isNotEmpty()) Blok(if (acilan.size == 1) "Yeni vaka açıldı" else "Yeni vakalar açıldı") { acilan.forEach { v -> BaglantiSatiri(v.baslik, v.kategori) { vm.vakaAc(v) } } }
        e.siradaki?.let { s -> Blok("Sıradaki ders") { Metin(s.baslik, Yazi.alt); Metin(s.ozet, Yazi.govde, r = renk.soluk) } } ?: Metin("Bütün dersler bitti. Son sınav açıldı.", Yazi.alt, r = renk.iyi)
    }
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        YanDugme("Ana ekran", Modifier.weight(1f), vm::anaya)
        val s = e.siradaki
        AnaDugme(if (s != null) "Sıradaki ders" else "Son sınav", Modifier.weight(1f)) { if (s != null) e.dersAc(s) else e.sinavAc(SinavTuru.SON) }
    }
}

@Composable
internal fun SinavEkrani(vm: OyunVM, e: EgitimDurumu) = Column(Modifier.fillMaxSize()) {
    val s = e.sinav ?: return@Column
    var cikis by remember { mutableStateOf(false) }
    BackHandler { cikis = true }
    val kaydir = rememberScrollState()
    LaunchedEffect(s.konum) { kaydir.scrollTo(0) }
    UstBar(if (s.tur == SinavTuru.SEVIYE) "Seviye testi" else "Son sınav") { cikis = true }
    Column(Modifier.padding(horizontal = 16.dp), Arrangement.spacedBy(8.dp)) {
        Metin("Soru ${s.konum + 1} / ${s.sorular.size}", Yazi.kutu, r = renk.soluk); OranCizgisi(s.cevaplar.size / s.sorular.size.toFloat())
    }
    Column(Modifier.weight(1f).verticalScroll(kaydir).padding(16.dp), Arrangement.spacedBy(12.dp)) {
        Metin(s.simdiki.soru.soru.soru, Yazi.baslik, Modifier.padding(vertical = 8.dp))
        s.simdiki.soru.siklar.forEach { o -> val sec = s.cevaplar[s.konum] == o; Sik(o, if (sec) renk.ana else null, null, if (sec) "Seçildi" else null, true, sec) { e.sinavCevapla(o) } }
        Metin("Doğru cevaplar sınav bitince gösterilir.", Yazi.kucuk, r = renk.soluk)
    }
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        if (s.konum > 0) YanDugme("Önceki", Modifier.weight(1f)) { e.sinavGit(s.konum - 1) }
        val son = s.konum == s.sorular.lastIndex
        AnaDugme(if (son) "Sınavı bitir" else "Sonraki", Modifier.weight(1f), if (son) s.bitebilir else s.konum in s.cevaplar) { if (son) e.sinavBitir() else e.sinavGit(s.konum + 1) }
    }
    if (cikis) AlertDialog({ cikis = false }, title = { Metin("Sınavdan çıkılsın mı?", Yazi.baslik) }, text = { Metin("Verdiğin cevaplar kaydedilmez. Bu deneme haklarından düşmez.", Yazi.govde) },
        confirmButton = { TextButton(vm::anaya) { Metin("Çık", Yazi.alt, r = renk.kotu) } }, dismissButton = { TextButton({ cikis = false }) { Metin("Sınava dön", Yazi.alt, r = renk.ana) } })
}

@Composable
internal fun SinavSonuEkrani(t: UygulamaTanimi, vm: OyunVM, e: EgitimDurumu) = Column(Modifier.fillMaxSize()) {
    val s = e.sinav ?: return@Column
    val son = s.tur == SinavTuru.SON
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp), Arrangement.spacedBy(14.dp)) {
        Metin(if (!son) "Seviye testi bitti" else if (s.gecti) "Sınavı geçtin" else "Bu kez olmadı", Yazi.dev)
        Row(Modifier.semantics(true) { contentDescription = "100 üzerinden ${s.not}" }, Arrangement.spacedBy(8.dp), Alignment.Bottom) {
            Metin("${s.not}", Yazi.dev.copy(fontSize = Yazi.dev.fontSize * 2, lineHeight = Yazi.dev.lineHeight * 2), r = if (son && !s.gecti) renk.kotu else barRengi(s.not.toDouble()))
            Metin("/ 100", Yazi.baslik, Modifier.padding(bottom = 14.dp), renk.soluk)
        }
        Metin("${s.sorular.size} sorudan ${s.dogruSayisi} doğru" + if (son) ". Geçme notu $GECME_NOTU." else ".", Yazi.govde, r = renk.soluk)
        if (son && s.gecti) Metin("${t.ad} eğitimini tamamladın. Bu ekran resmî belge değildir ve işverenin vermesi gereken İSG eğitiminin yerini tutmaz.", Yazi.govde)
        if (son && !s.gecti && !e.gecti) Metin(if (e.tekrar.isNotEmpty()) "Hakların bitti. Sınava yeniden girmek için dersleri tekrar bitir." else "Kalan hakkın: ${TEKRAR_HAKKI - e.basarisiz + 1}.", Yazi.govde, r = renk.uyari)
        if (s.dogruSayisi == s.sorular.size) Metin("Hepsini bildin.", Yazi.govde, r = renk.iyi)
        else Metin(if (son) "Yanlışların" else "Zayıf olduğun dersler öne alındı", Yazi.baslik)
        s.sorular.forEachIndexed { i, q -> if (!s.dogruMu(i)) Blok(q.soru.soru.soru) {
            Metin("Senin cevabın: ${s.cevaplar[i]}", Yazi.govde, r = renk.kotu); Metin("Doğrusu: ${q.soru.soru.dogru}", Yazi.govdeKalin, r = renk.iyi); Metin(q.soru.soru.aciklama, Yazi.govde)
            e.egitim.ders(q.ders)?.let { d -> BaglantiSatiri(d.baslik, "Dersi aç") { e.dersAc(d) } }
        } }
    }
    Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        YanDugme("Ana ekran", Modifier.weight(1f), vm::anaya)
        val d = e.siradaki
        if (d != null) AnaDugme("Sıradaki ders", Modifier.weight(1f)) { e.dersAc(d) } else if (!s.gecti) AnaDugme("Yeniden dene", Modifier.weight(1f)) { e.sinavAc(SinavTuru.SON) }
    }
}

@Composable
internal fun KilitliEkrani(vm: OyunVM, e: EgitimDurumu, v: Vaka) = Column(Modifier.fillMaxSize()) {
    val eksik = e.eksikDersler(v.id)
    UstBar("Kilitli vaka", vm::anaya)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(16.dp)) {
        Metin(v.baslik, Yazi.dev); Metin("Bu vakada doğru karar vermek için önce şu dersleri bitir.", Yazi.govde, r = renk.soluk)
        Blok("Eksik dersler") { eksik.forEach { d -> BaglantiSatiri(d.baslik, d.ozet) { e.dersAc(d) } } }
    }
    eksik.firstOrNull()?.let { d -> AnaDugme("Derse başla", Modifier.fillMaxWidth().padding(16.dp)) { e.dersAc(d) } }
}

@Composable
internal fun AvlarEkrani(vm: OyunVM, e: EgitimDurumu) = Column(Modifier.fillMaxSize()) {
    UstBar("Tehlike avı", vm::anaya)
    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), Arrangement.spacedBy(14.dp)) {
        Metin("İşyerine bak, tehlikeye dokun, en etkili önlemi seç.", Yazi.govde, r = renk.soluk)
        e.egitim.avlar.forEach { a ->
            Column(Modifier.fillMaxWidth().clip(Kose).background(renk.kart).clickable(onClickLabel = "Avı aç", role = Role.Button) { e.avAc(a) }) {
                val r = remember(a.id) { Gorseller.resim("${a.id}-kotu", 2) }
                if (r != null) Image(r, null, Modifier.fillMaxWidth().aspectRatio(1.7f), contentScale = ContentScale.Crop)
                Row(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) { Metin(a.baslik, Yazi.baslik); Metin("${a.yer} · ${a.tehlikeler.size} tehlike", Yazi.govde, r = renk.soluk) }
                    e.avPuani(a.id)?.let { Metin("$it", Yazi.baslik, Modifier.semantics { contentDescription = "En iyi puan $it" }, barRengi(it.toDouble())) }
                }
            }
        }
        if (e.egitim.avlar.any { it.uzmanOnayi == null }) Metin("Taslak: içeriği henüz bir uzman onaylamadı.", Yazi.kucuk, r = renk.uyari)
        Spacer(Modifier.height(8.dp))
    }
}

/** Dokunulan yerdeki en küçük bölge; iç içe tehlikelerde öndeki seçilir. */
internal fun bolgeBul(b: Map<String, List<Float>>, x: Float, y: Float) =
    b.filterValues { r -> x in r[0]..r[2] && y in r[1]..r[3] }.minByOrNull { (_, r) -> (r[2] - r[0]) * (r[3] - r[1]) }?.key

@Composable
internal fun AvEkrani(e: EgitimDurumu) = Column(Modifier.fillMaxSize()) {
    val d = e.av ?: return@Column; val a = d.av
    val sahne = remember(a.id) { Gorseller.oku().getValue(a.id) }
    val bolgeler = sahne.kareler.getValue("kotu").bolgeler
    val iyi = renk.iyi; val uyari = renk.uyari; val kotu = renk.kotu
    val kaydir = rememberScrollState()
    LaunchedEffect(d.bekleyen, d.bitti) { if (d.bekleyen != null) kaydir.animateScrollTo(kaydir.maxValue) else kaydir.animateScrollTo(0) }
    UstBar(a.baslik, e::avlarAc)
    Column(Modifier.weight(1f).verticalScroll(kaydir).padding(horizontal = 16.dp), Arrangement.spacedBy(12.dp)) {
        if (!d.bitti) Metin("${d.av.tehlikeler.size} tehlikeden ${d.bulunan.size} tanesini buldun", Yazi.alt, Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        else {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Metin("${d.puan}", Yazi.dev, r = barRengi(d.puan.toDouble())); Metin("puan", Yazi.baslik, r = renk.soluk) }
            Metin(if ("iyi" in sahne.kareler) "Önlemler alınınca aynı yer böyle görünür." else "Tehlikelerin yeri işaretlendi.", Yazi.govde, r = renk.soluk)
        }
        // Resim ekrandan uzun olmasın: önlem sorusu da görünebilsin.
        Canvas(Modifier.fillMaxWidth().aspectRatio(SAHNE_EN / SAHNE_BOY).clip(Kose)
            .semantics { contentDescription = "${a.yer} görüntüsü" }
            .pointerInput(a.id) { detectTapGestures { p -> e.avDokun(bolgeBul(bolgeler, p.x / size.width * SAHNE_EN, p.y / size.height * SAHNE_BOY)) } }) {
            val k = size.width / SAHNE_EN
            scale(k, k, Offset.Zero) {
                resimCiz("${a.id}-${if (d.bitti && "iyi" in sahne.kareler) "iyi" else "kotu"}")
                if (!d.bitti || "iyi" !in sahne.kareler) a.tehlikeler.forEach { t ->
                    val r = bolgeler.getValue(t.id)
                    val c = when { t.id == d.bekleyen?.id || t.id == e.avIpucu -> uyari; t.id in d.bulunan -> if (d.dogruMu(t)) iyi else kotu; d.bitti -> kotu; else -> null }
                    if (c != null) drawRoundRect(c, Offset(r[0], r[1]), Size(r[2] - r[0], r[3] - r[1]), androidx.compose.ui.geometry.CornerRadius(8f), Stroke(3f))
                }
            }
        }
        d.bekleyen?.let { t -> Column(Modifier.semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(10.dp)) {
            Metin(t.ad, Yazi.baslik); Metin(t.neden, Yazi.govde); Metin("En etkili önlem hangisi?", Yazi.alt)
            d.onlemler.getValue(t.id).forEach { o -> Sik(o, null, null, null, true) { e.avOnlem(o) } }
        } }
        if (d.bitti) a.tehlikeler.forEach { t -> Blok(t.ad) {
            Metin(if (t.id !in d.bulunan) "Gözünden kaçtı" else if (d.dogruMu(t)) "Buldun, önlemin doğru" else "Buldun, önlemin yetersiz: ${d.secilen[t.id]}", Yazi.govde, r = if (d.dogruMu(t)) renk.iyi else renk.kotu)
            Metin("Önlem: ${t.onlem}", Yazi.govdeKalin); Metin(t.aciklama, Yazi.govde)
            e.egitim.ders(t.ders)?.let { x -> BaglantiSatiri(x.baslik, "Dersi aç") { e.dersAc(x) } }
        } }
        if (d.bitti) Metin("Kaynak: ${a.kaynak}", Yazi.kucuk, r = renk.soluk)
        Spacer(Modifier.height(4.dp))
    }
    if (d.bekleyen == null) Row(Modifier.padding(16.dp), Arrangement.spacedBy(8.dp)) {
        if (d.bitti) { YanDugme("Bütün avlar", Modifier.weight(1f), e::avlarAc); AnaDugme("Yeniden oyna", Modifier.weight(1f)) { e.avAc(a) } }
        else { YanDugme("İpucu", Modifier.weight(1f), e::avIpucuVer); AnaDugme("Avı bitir", Modifier.weight(1f), tik = e::avBitir) }
    }
}
