package com.nobet.ambulans

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nobet.arayuz.*

val AmbulansNobeti by lazy { UygulamaTanimi(
    ad = "Ambulans Nöbeti",
    slogan = "Anons geldi. Kararları sen ver.",
    barAdi = "Hasta durumu",
    uyari = "Bu oyun eğitim amaçlıdır. Resmî bir kurum uygulaması ya da tıbbi cihaz değildir, gerçek hastada karar vermek için kullanılmaz. Gerçek acil durumda 112'yi ara.",
    kisiBasligi = "Hasta", geriDon = "Hastaya dön", zorAciklama = "İpucu yok, hasta daha hızlı kötüleşir", ilkIpucu = "Önce olay yerini değerlendir. Hastaya dokunarak ya da düğmelerden işlem seç.",
    teslimDugmesi = "Hastaneye naklet", yolMetni = "Yoldasın", kayipBasligi = "Müdahale yetişmedi", teslimBasligi = "Nakil başladı",
    renkler = Renkler(
        zemin = Color(0xFF0B1728), kart = Color(0xFF15253C), kartUst = Color(0xFF223650), metin = Color(0xFFF4F7FB), soluk = Color(0xFFA9B9CE),
        ana = Color(0xFFD8323A), anaUstu = Color.White, iyi = Color(0xFF4FD1A5), uyari = Color(0xFFF5B83D), kotu = Color(0xFFFF7A78),
    ),
    sahneler = Sahneler,
    rutbeler = listOf("Stajyer", "Teknisyen", "Paramedik", "Kıdemli paramedik", "Ekip lideri"),
    yolSahnesi = { z -> yolCiz(z) },
) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Gorseller.ac = assets::open
        val koyu = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(koyu, koyu)
        val vm: OyunVM by viewModels { viewModelFactory { initializer { OyunVM(application) } } }
        setContent { NobetUygulamasi(AmbulansNobeti, vm) }
    }
}
