package com.nobet.ambulans

import com.nobet.motor.*
import com.nobet.veri.VakaGirdisi
import com.nobet.veri.vakaCoz
import java.io.File
import org.junit.Assert.*
import org.junit.Test

/** Her vaka dosyası için geçerli olması gereken kurallar. */
class IcerikTest {
    private val vakalar = File("src/main/assets/vakalar").listFiles()!!.filter { it.extension == "json" }.map {
        when (val g = vakaCoz(it.name, it.readText())) {
            is VakaGirdisi.Hazir -> g.vaka
            is VakaGirdisi.Bozuk -> throw AssertionError("${it.name}: ${g.neden}")
        }
    }

    private fun Oyun.ipuclariniIzle(): Oyun {
        while (durum.son == Son.SURUYOR && durum.sure < 1200) {
            while (siradaki().islem?.let { baslat(it.id) is Baslatma.Basladi } == true) Unit
            if (siradaki().islem == null && durum.surenler.isEmpty() && teslimEngeli() == null)
                teslimEt(vaka.teslim.secenekler.first { it.dogru }.id)
            else tik()
        }
        return this
    }

    private fun Vaka.onerilen() = malzemeler.filter { it.onerilen }.map { it.id }.toSet()

    @Test fun `dogru sira her zorlukta en az 90 alir`() = vakalar.forEach { v ->
        Zorluk.entries.forEach { z -> (1L..20L).forEach { t ->
            val o = Oyun(v, z, v.onerilen(), t).ipuclariniIzle()
            assertEquals("${v.id} $z", Son.TESLIM, o.durum.son)
            assertTrue("${v.id} $z $t: ${o.puanla()}", o.puanla().toplam >= 90)
        } }
    }

    @Test fun `mudahalesiz vaka kaybedilir`() = vakalar.forEach { v ->
        Zorluk.entries.forEach { z ->
            val o = Oyun(v, z, v.onerilen(), 1).apply { baslat(v.islemler.first { i -> v.girisOlgusu in i.etki.ekle }.id); repeat(1200) { tik() } }
            assertEquals("${v.id} $z", Son.KAYIP, o.durum.son)
            println("${v.id} $z müdahalesiz: ${o.durum.sure} vaka saniyesi")
        }
    }

    @Test fun `arrest dogru mudahaleyle doner`() {
        val v = vakalar.first { it.id == "ari_sokmasi" }
        Zorluk.entries.forEach { z ->
            val o = Oyun(v, z, v.onerilen(), 1)
            o.baslat("yaklas")
            while (!o.durum.var_("arrest")) o.tik()
            assertNotNull(o.teslimEngeli())
            o.ipuclariniIzle()
            assertTrue("$z", o.durum.satirlar.any { it.metin.startsWith("Nabız geri geldi") })
            assertEquals("$z", Son.TESLIM, o.durum.son)
        }
    }

    @Test fun `cevre guvenligi atlaninca ekip azalir`() {
        val v = vakalar.first { it.id == "ari_sokmasi" }
        val o = Oyun(v, Zorluk.KOLAY, v.onerilen(), 1).apply { baslat("yaklas"); repeat(7) { tik() } }
        assertEquals(1, o.durum.ekip)
    }

    @Test fun `bozuk dosya cokertmez`() {
        assertTrue(vakaCoz("x", "{bozuk") is VakaGirdisi.Bozuk)
        assertTrue(vakaCoz("x", "{}") is VakaGirdisi.Bozuk)
    }
}
