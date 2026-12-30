package com.nobet.arayuz

import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.nobet.motor.OyunDurumu
import com.nobet.motor.VakaJson
import java.io.InputStream
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.serialization.Serializable

/** Kare üzerine takılan malzeme görseli. Konum 360 x 560 birimlik sahneye göredir. */
@Serializable data class Parca(val ad: String, val x: Float, val y: Float, val en: Float, val boy: Float)
@Serializable data class Kare(val bolgeler: Map<String, List<Float>>, val parcalar: List<Parca> = emptyList())
@Serializable data class GorselSahne(val kareler: Map<String, Kare>)

/** assets/gorsel içindeki fotoğraf gibi üretilmiş sahneler. [ac] uygulama başlarken bağlanır. */
object Gorseller {
    var ac: (String) -> InputStream = { error("Görsel kaynağı bağlanmadı") }
    private val bellek by lazy { object : LruCache<String, ImageBitmap>((Runtime.getRuntime().maxMemory() / 5).coerceIn(24L shl 20, 80L shl 20).toInt()) {
        override fun sizeOf(key: String, value: ImageBitmap) = value.width * value.height * 4
    } }

    fun oku(): Map<String, GorselSahne> = VakaJson.decodeFromString(ac("gorsel/sahneler.json").bufferedReader().use { it.readText() })

    /** [kucult] 2 ise yarı boyutta açılır; listedeki küçük resimler için. */
    fun resim(ad: String, kucult: Int = 1): ImageBitmap? = bellek.get("$ad@$kucult") ?: runCatching {
        ac("gorsel/$ad.webp").use { BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = kucult }) }!!.asImageBitmap()
    }.getOrNull()?.also { bellek.put("$ad@$kucult", it) }
}

const val SAHNE_EN = 360f
const val SAHNE_BOY = 560f

fun DrawScope.resimCiz(ad: String, x: Float = 0f, y: Float = 0f, en: Float = SAHNE_EN, boy: Float = SAHNE_BOY, saydamlik: Float = 1f, kucult: Int = 1) {
    val r = Gorseller.resim(ad, kucult) ?: return
    // Tam sayı hedef boyut kenarda yarım birimlik boşluk bırakmasın diye ölçek büyütülerek çizilir.
    withScale(1 / 16f) { drawImage(r, dstOffset = IntOffset((x * 16).roundToInt(), (y * 16).roundToInt()), dstSize = IntSize((en * 16).roundToInt(), (boy * 16).roundToInt()), alpha = saydamlik, filterQuality = FilterQuality.Medium) }
}

private inline fun DrawScope.withScale(k: Float, blok: DrawScope.() -> Unit) {
    drawContext.canvas.save(); drawContext.canvas.scale(k, k); blok(); drawContext.canvas.restore()
}

/**
 * [kare] duruma göre gösterilecek kareyi, [parcalar] her malzemenin ne zaman göründüğünü söyler. Durum yokken (kapak) başlangıç karesi çizilir.
 * [ustune] sahnenin üstüne eklenecek çizimler içindir.
 */
fun gorselSahne(
    id: String, g: GorselSahne, adlar: Map<String, String>, ilk: String = "kotu", kare: (OyunDurumu) -> String = { ilk },
    parcalar: Map<String, (OyunDurumu?) -> Boolean> = emptyMap(), oynak: Set<String> = emptySet(), odak: String? = null,
    ustune: DrawScope.(OyunDurumu?, Map<String, Rect>) -> Unit = { _, _ -> },
): Sahne {
    val bolgeler = g.kareler.mapValues { (_, k) -> k.bolgeler.map { (b, r) -> Bolge(b, adlar[b] ?: b, Rect(r[0], r[1], r[2], r[3])) } }
    val alanlar = bolgeler.getValue(ilk).associate { it.id to it.alan }
    var simdi = ilk; var onceki: String? = null; var degisim = 0L
    fun DrawScope.ciz(ad: String, d: OyunDurumu?, z: Float, a: Float, kucult: Int) {
        resimCiz("$id-$ad", saydamlik = a, kucult = kucult)
        g.kareler.getValue(ad).parcalar.sortedBy { p -> parcalar.keys.indexOf(p.ad) }.forEach { p ->
            if (parcalar[p.ad]?.invoke(d) == true) {
                val s = if (p.ad in oynak && d != null) 5f else 0f
                resimCiz("$id-$ad-${p.ad}", p.x + s * sin(z * 2.3f), p.y + s * sin(z * 3.1f), p.en, p.boy, a, kucult)
            }
        }
    }
    return Sahne(SAHNE_EN, SAHNE_BOY, bolgeler.getValue(ilk), kucuk = { ciz(ilk, null, 0f, 1f, 2); ustune(null, alanlar) }, simdikiBolgeler = { bolgeler.getValue(kare(it)) }, odakY = odak?.let(alanlar::get)?.center?.y) { d, z ->
        val yeni = d?.let(kare) ?: ilk
        if (d == null) { onceki = null; simdi = ilk } else if (yeni != simdi) { onceki = simdi.takeIf { d.sure > 0 }; simdi = yeni; degisim = System.nanoTime() }
        // Gerçek saat: telefonda animasyonlar kapalıysa z ilerlemez ama görüntü yine değişmelidir.
        val a = if (onceki == null) 1f else ((System.nanoTime() - degisim) / 7e8f).coerceIn(0f, 1f)
        if (a < 1f) ciz(onceki!!, d, z, 1f, 1) else onceki = null
        ciz(simdi, d, z, a, 1)
        ustune(d, alanlar)
    }
}
