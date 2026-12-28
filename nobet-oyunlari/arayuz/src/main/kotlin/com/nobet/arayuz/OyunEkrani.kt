package com.nobet.arayuz

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.nobet.motor.*
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin

/** Sürekli artan saniye; yalnızca çizim hareketi için. */
@Composable
internal fun zaman(): State<Float> = rememberInfiniteTransition(label = "zaman")
    .animateFloat(0f, 3600f, infiniteRepeatable(tween(3_600_000, easing = LinearEasing)), label = "sn")

private data class Menu(val baslik: String, val islemler: List<Islem>)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OyunEkrani(t: UygulamaTanimi, vm: OyunVM) {
    val d = vm.durum ?: return
    val oyun = vm.oyun ?: return
    val v = oyun.vaka
    var menu by remember { mutableStateOf<Menu?>(null) }
    var kayitAcik by remember { mutableStateOf(false) }
    val z by zaman()

    // Alfabetik sıra: dosyadaki sıra doğru cevabı ele verirdi.
    fun ac(baslik: String, l: List<Islem>) {
        if (l.size == 1) vm.islem(l[0].id) else menu = Menu(baslik, l.sortedBy { it.ad })
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 8.dp), Arrangement.spacedBy(8.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            SimgeDugme("duraklat", "Duraklat") { vm.duraklat(true) }
            Metin(v.baslik, Yazi.alt, Modifier.weight(1f), satir = 2)
            if (oyun.zorluk != Zorluk.ZOR) Row(Modifier.height(48.dp).clip(Kose).background(renk.kart)
                .clickable(role = Role.Button, onClick = vm::ipucuAl).padding(horizontal = 12.dp), Arrangement.spacedBy(6.dp), Alignment.CenterVertically) {
                Icon(simge("ipucu"), null, Modifier.size(20.dp), renk.uyari)
                Metin(if (oyun.zorluk == Zorluk.KOLAY) "İpucu" else "İpucu ${oyun.kalanIpucu}", Yazi.kutu)
            }
            Metin(saat(d.sure), Yazi.baslik.copy(fontFeatureSettings = "tnum"), Modifier.semantics { contentDescription = "Vaka saati ${saat(d.sure)}" })
        }
        DurumBari(v.barAdi ?: t.barAdi, d.bar)
        if (d.olculen.containsKey("nabiz")) Monitor(d, z)

        Row(Modifier.weight(1f).fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
            DarYazi { GrupSutunu(v, Taraf.SOL, d, ::ac) }
            SahneAlani(t.sahneler[v.sahne], v, d, z, Modifier.weight(1f).fillMaxHeight()) { b ->
                ac(b.ad, v.islemler.filter { it.bolge == b.id && oyun.saglaniyor(it.kosul) }.ifEmpty { v.islemler.filter { it.bolge == b.id } })
            }
            DarYazi { GrupSutunu(v, Taraf.SAG, d, ::ac) }
        }
        EkipSatiri(d)
        SonKayit(d, t.ilkIpucu) { kayitAcik = true }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            v.gruplar.filter { it.taraf == Taraf.ALT }.forEach { g ->
                YanDugme(g.ad, Modifier.weight(1f)) { ac(g.ad, v.islemler.filter { it.grup == g.id }) }
            }
            AnaDugme(t.teslimDugmesi, Modifier.weight(1.4f), tik = vm::teslimSor)
        }
    }

    menu?.let { m ->
        ModalBottomSheet({ menu = null }, containerColor = renk.kart, contentColor = renk.metin) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), Arrangement.spacedBy(8.dp)) {
                Metin(m.baslik, Yazi.baslik)
                m.islemler.forEach { i -> IslemSatiri(oyun, d, i) { vm.islem(i.id); menu = null } }
            }
        }
    }
    if (kayitAcik) ModalBottomSheet({ kayitAcik = false }, containerColor = renk.kart, contentColor = renk.metin) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), Arrangement.spacedBy(12.dp)) {
            Metin("Müdahale kaydı", Yazi.baslik)
            if (d.satirlar.isEmpty()) Metin("Henüz bir işlem yapmadın.", Yazi.govde, r = renk.soluk)
            d.satirlar.asReversed().forEach { s -> KayitSatiri(s) }
        }
    }
    vm.mesaj?.let { m ->
        AlertDialog(vm::mesajiKapat, { TextButton(vm::mesajiKapat) { Metin("Tamam", Yazi.alt, r = renk.ana) } }, text = { Metin(m, Yazi.govde) })
    }
    if (vm.teslimSoruluyor) AlertDialog(
        vm::teslimVazgec, { TextButton(vm::teslimVazgec) { Metin(t.geriDon, Yazi.alt, r = renk.soluk) } },
        title = { Metin(v.teslim.soru, Yazi.baslik) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), Arrangement.spacedBy(8.dp)) {
                Metin(v.teslim.aciklama, Yazi.govde, r = renk.soluk)
                v.teslim.secenekler.forEach { s -> YanDugme(s.metin, Modifier.fillMaxWidth()) { vm.teslimEt(s.id) } }
            }
        },
    )
    if (vm.duraklatildi) AlertDialog(
        { vm.duraklat(false) }, { TextButton({ vm.duraklat(false) }) { Metin("Devam et", Yazi.alt, r = renk.ana) } },
        dismissButton = { TextButton(vm::anaya) { Metin("Ana ekrana dön", Yazi.alt, r = renk.soluk) } },
        title = { Metin("Duraklatıldı", Yazi.baslik) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Metin("Vaka saati durdu. Ana ekrana dönersen kaldığın yerden sürdürebilirsin.", Yazi.govde)
                YanDugme(if (vm.ses) "Sesi kapat" else "Sesi aç", Modifier.fillMaxWidth(), vm::sesDegistir)
            }
        },
    )
}

@Composable
internal fun barRengi(bar: Double) = if (bar < 35) renk.kotu else if (bar < 65) renk.uyari else renk.iyi

@Composable
private fun DurumBari(ad: String, bar: Double) = Row(
    Modifier.fillMaxWidth().semantics(true) { contentDescription = "$ad yüzde ${bar.roundToInt()}" },
    Arrangement.spacedBy(10.dp), Alignment.CenterVertically,
) {
    Metin(ad, Yazi.kutu, r = renk.soluk)
    val oran by animateFloatAsState((bar / 100).toFloat(), label = "bar")
    Box(Modifier.weight(1f).height(12.dp).clip(RoundedCornerShape(6.dp)).background(renk.kartUst)) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(oran).clip(RoundedCornerShape(6.dp)).background(barRengi(bar)))
    }
    Metin("%${bar.roundToInt()}", Yazi.sayi, Modifier.width(46.dp), hiza = TextAlign.End)
}

/** Vaka dosyasındaki "ritim" değerine göre monitör eğrisi. [t] saniye, [nabiz] dakikadaki atım. */
internal fun dalga(ritim: String?, t: Float, nabiz: Int): Float = when (ritim) {
    "vf" -> .28f + .22f * sin(t * 27f) * (.6f + .4f * sin(t * 3.1f)) + .14f * sin(t * 41f + 2 * sin(t * 1.7f)) + .07f * sin(t * 13f)
    // Atriyal fibrilasyon: P dalgası yok, atım aralıkları düzensiz.
    "af" -> atim(((t * nabiz / 60f + .16f * sin(t * 2.3f) + .11f * sin(t * 5.1f)) % 1f).coerceAtLeast(.24f)) + .035f * sin(t * 44f)
    "st" -> atim((t * nabiz / 60f) % 1f).let { y -> y + .34f * exp(-(((t * nabiz / 60f) % 1f - .47f) / .1f).let { it * it }) }
    "nea" -> .6f * atim((t * .75f) % 1f)
    else -> if (nabiz == 0) 0f else atim((t * nabiz / 60f) % 1f)
}

/** Bir kalp atımının 0..1 aralığındaki sadeleştirilmiş eğrisi. */
private fun atim(x: Float): Float {
    fun tepe(m: Float, g: Float, h: Float) = h * exp(-((x - m) / g) * ((x - m) / g))
    return tepe(.18f, .035f, .14f) + tepe(.29f, .012f, -.12f) + tepe(.33f, .014f, 1f) + tepe(.37f, .013f, -.26f) + tepe(.60f, .06f, .26f)
}

@Composable
private fun Monitor(d: OyunDurumu, z: Float) {
    val nabiz = d.olculen["nabiz"]?.toIntOrNull() ?: 0
    val arrest = nabiz == 0
    Row(Modifier.fillMaxWidth().height(64.dp).clip(Kose).background(androidx.compose.ui.graphics.Color(0xFF04090F)).padding(horizontal = 12.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        val c = renk.iyi
        Canvas(Modifier.weight(1f).fillMaxHeight().clipToBounds()) {
            val saniye = 4f
            val y = Path()
            var x = 0f
            while (x <= size.width) {
                val yy = size.height * (.72f - .5f * dalga(d.olculen["ritim"], z % 600f + x / size.width * saniye, nabiz))
                if (x == 0f) y.moveTo(x, yy) else y.lineTo(x, yy)
                x += 1f
            }
            drawPath(y, c, style = Stroke(2.dp.toPx()))
        }
        Column(Modifier.semantics(true) {}) { Metin("Nabız", Yazi.kutu, r = renk.soluk); Metin("$nabiz", Yazi.baslik, r = if (arrest) renk.kotu else renk.iyi) }
        Column(Modifier.semantics(true) {}) { Metin("SpO2 %", Yazi.kutu, r = renk.soluk); Metin(d.olculen["spo2"] ?: "--", Yazi.baslik, r = renk.uyari) }
    }
}

/** Dar düğmelerde kelimeler bölünmesin diye yazı büyütmeyi sınırlar. */
@Composable
private fun DarYazi(icerik: @Composable () -> Unit) {
    val y = LocalDensity.current
    CompositionLocalProvider(LocalDensity provides Density(y.density, y.fontScale.coerceAtMost(1.15f)), content = icerik)
}

@Composable
private fun GrupSutunu(v: Vaka, taraf: Taraf, d: OyunDurumu, ac: (String, List<Islem>) -> Unit) =
    Column(Modifier.width(76.dp).fillMaxHeight().verticalScroll(rememberScrollState()), Arrangement.spacedBy(6.dp)) {
        v.gruplar.filter { it.taraf == taraf }.forEach { g ->
            val l = v.islemler.filter { it.grup == g.id }
            val suruyor = d.surenler.any { it.islem.grup == g.id }
            Column(Modifier.fillMaxWidth().heightIn(min = 66.dp).clip(Kose).background(renk.kart)
                .border(2.dp, if (suruyor) renk.uyari else renk.kart, Kose)
                .clickable(role = Role.Button) { ac(g.ad, l) }.padding(6.dp),
                Arrangement.spacedBy(3.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
                Icon(simge(g.simge), null, Modifier.size(22.dp), renk.metin)
                Metin(g.ad, Yazi.kutu, hiza = TextAlign.Center)
                g.olcum?.let { o ->
                    val olcum = v.olcumler.first { it.id == o }
                    Metin(d.olculen[o] ?: "--", Yazi.sayi, r = d.olculen[o].let { v -> if (v == null) renk.soluk else if (v == "0") renk.kotu else if (v.any(Char::isDigit)) renk.iyi else renk.metin })
                    Metin(olcum.birim, Yazi.kutu.copy(fontSize = Yazi.kutu.fontSize * .85f), r = renk.soluk)
                }
            }
        }
    }

@Composable
private fun SahneAlani(s: Sahne?, v: Vaka, d: OyunDurumu, z: Float, modifier: Modifier, dokun: (Bolge) -> Unit) = BoxWithConstraints(modifier.clip(Kose).background(renk.kart)) {
    if (s == null) return@BoxWithConstraints
    // Sahne alanı tümüyle doldurur; taşan kenarlar kırpılır.
    val g = constraints.maxWidth.toFloat(); val y = constraints.maxHeight.toFloat()
    val k = max(g / s.en, y / s.boy)
    val sola = (g - s.en * k) / 2; val yukari = (y - s.boy * k) / 2
    Canvas(Modifier.fillMaxSize().clipToBounds()) { translate(sola, yukari) { scale(k, k, Offset.Zero) { s.ciz(this, d, z) } } }
    val yogunluk = LocalDensity.current
    s.simdikiBolgeler(d).filter { b -> v.islemler.any { it.bolge == b.id } }.forEach { b ->
        with(yogunluk) {
            Box(Modifier.offset((sola + b.alan.left * k).toDp(), (yukari + b.alan.top * k).toDp())
                .size(max(b.alan.width * k, 48.dp.toPx()).toDp(), max(b.alan.height * k, 48.dp.toPx()).toDp())
                .clip(Kose).clickable(onClickLabel = "Seçenekleri aç", role = Role.Button) { dokun(b) }
                .semantics { contentDescription = b.ad })
        }
    }
}

@Composable
private fun EkipSatiri(d: OyunDurumu) = Column(Modifier.heightIn(min = 40.dp), Arrangement.spacedBy(6.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(simge("ekip"), null, Modifier.size(18.dp), renk.soluk)
        Metin(if (d.bosEkip == 0) "Ekip meşgul" else "${d.bosEkip} kişi boşta", Yazi.kutu, r = if (d.bosEkip == 0) renk.uyari else renk.soluk)
    }
    d.surenler.forEach { s ->
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Metin(s.islem.ad, Yazi.kucuk, Modifier.weight(1f), satir = 1)
            LinearProgressIndicator({ 1f - s.kalan / s.toplam.toFloat() }, Modifier.width(90.dp).height(6.dp), renk.uyari, renk.kartUst, drawStopIndicator = {})
        }
    }
}

@Composable
private fun turRengi(t: KayitTuru) = when (t) { KayitTuru.BILGI -> renk.soluk; KayitTuru.IYI -> renk.iyi; KayitTuru.ZARAR -> renk.kotu; KayitTuru.OLAY -> renk.uyari }

private fun turAdi(t: KayitTuru) = when (t) { KayitTuru.BILGI -> "Bilgi"; KayitTuru.IYI -> "Yapıldı"; KayitTuru.ZARAR -> "Hata"; KayitTuru.OLAY -> "Olay" }

@Composable
private fun SonKayit(d: OyunDurumu, ilk: String, tik: () -> Unit) {
    val s = d.satirlar.lastOrNull()
    Column(Modifier.fillMaxWidth().heightIn(min = 62.dp).clip(Kose).background(renk.kart).clickable(onClickLabel = "Kaydı aç", role = Role.Button, onClick = tik)
        .semantics { liveRegion = LiveRegionMode.Polite }.padding(horizontal = 12.dp, vertical = 8.dp), Arrangement.Center) {
        if (s == null) Metin(ilk, Yazi.kucuk, r = renk.soluk)
        else {
            Metin("${turAdi(s.tur)} · ${saat(s.sure)}", Yazi.kutu, r = turRengi(s.tur))
            Metin(s.metin, Yazi.kucuk, satir = 3)
        }
    }
}

@Composable
private fun KayitSatiri(s: Satir) = Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
    Metin(saat(s.sure), Yazi.sayi, r = renk.soluk)
    Column { Metin(turAdi(s.tur), Yazi.kutu, r = turRengi(s.tur)); Metin(s.metin, Yazi.govde) }
}

@Composable
private fun IslemSatiri(o: Oyun, d: OyunDurumu, i: Islem, tik: () -> Unit) {
    val yapildi = o.engel(i.id) == "Bu işlem yapıldı."
    val eksik = i.malzeme != null && i.malzeme !in o.canta
    Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).clip(Kose).background(renk.kartUst)
        .clickable(enabled = !yapildi, role = Role.Button, onClick = tik).padding(horizontal = 14.dp, vertical = 10.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Metin(i.ad, Yazi.govdeKalin, r = if (yapildi) renk.soluk else renk.metin)
            i.olcumler.mapNotNull { id -> d.olculen[id]?.let { x -> o.vaka.olcumler.first { it.id == id }.let { "${it.ad} $x ${it.birim}".trim() } } }
                .takeIf { it.isNotEmpty() }?.let { Metin(it.joinToString(", "), Yazi.kucuk, r = renk.iyi) }
            if (eksik && !yapildi) Metin("Çantada yok, araçtan getirilecek", Yazi.kucuk, r = renk.uyari)
        }
        if (yapildi) Icon(simge("tamam"), "Yapıldı", Modifier.size(22.dp), renk.iyi)
        else Metin("${i.sure + if (eksik) EKSIK_MALZEME_SURESI else 0} sn", Yazi.kutu, r = renk.soluk)
    }
}
