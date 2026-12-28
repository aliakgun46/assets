package com.nobet.santiye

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

val SantiyeNobeti by lazy { UygulamaTanimi(
    ad = "Şantiye Nöbeti",
    slogan = "Telsizden ses geldi. İş güvenliği uzmanı sensin.",
    barAdi = "Şantiye güvenliği",
    uyari = "Bu oyun eğitim amaçlıdır. Resmî bir kurum uygulaması değildir, iş güvenliği eğitiminin ve yetkili uzmanın yerini tutmaz. Gerçek acil durumda 112'yi ara.",
    kisiBasligi = "Etkilenen", geriDon = "Sahaya dön", zorAciklama = "İpucu yok, durum daha hızlı kötüleşir", ilkIpucu = "Önce kendini ve çevreyi güvene al. Sahneye dokunarak ya da düğmelerden işlem seç.",
    teslimDugmesi = "Olayı kapat", yolMetni = "Olay yerine gidiyorsun", kayipBasligi = "Müdahale yetişmedi", teslimBasligi = "Olay kontrol altında",
    renkler = Renkler(
        zemin = Color(0xFF17181A), kart = Color(0xFF242629), kartUst = Color(0xFF33363A), metin = Color(0xFFF8F6F0), soluk = Color(0xFFBDBAB2),
        ana = Color(0xFFF5B800), anaUstu = Color(0xFF17181A), iyi = Color(0xFF5FD39B), uyari = Color(0xFFFFA04D), kotu = Color(0xFFFF7B6E),
    ),
    sahneler = Sahneler,
    rutbeler = listOf("Stajyer", "Saha gözlemcisi", "Güvenlik uzmanı", "Kıdemli uzman", "Şantiye güvenlik şefi"),
    yolSahnesi = { z -> yolCiz(z) },
) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Gorseller.ac = assets::open
        val koyu = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(koyu, koyu)
        val vm: OyunVM by viewModels { viewModelFactory { initializer { OyunVM(application) } } }
        setContent { NobetUygulamasi(SantiyeNobeti, vm) }
    }
}
