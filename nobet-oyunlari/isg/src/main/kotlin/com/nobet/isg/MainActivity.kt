package com.nobet.isg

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

val IsgNobeti by lazy { UygulamaTanimi(
    ad = "İSG Nöbeti",
    slogan = "Önce öğren, sonra nöbeti devral.",
    barAdi = "Durum",
    uyari = "Bu uygulama eğitim amaçlıdır. Resmî bir kurum uygulaması değildir. İşverenin vermesi gereken iş sağlığı ve güvenliği eğitiminin yerini tutmaz, belge vermez. Gerçek acil durumda 112'yi ara.",
    kisiBasligi = "Etkilenen", geriDon = "Olaya dön", zorAciklama = "İpucu yok, durum daha hızlı kötüleşir", ilkIpucu = "Önce kendini ve çevreyi güvene al. Sahneye dokunarak ya da düğmelerden işlem seç.",
    teslimDugmesi = "Olayı kapat", yolMetni = "Olay yerine gidiyorsun", kayipBasligi = "Müdahale yetişmedi", teslimBasligi = "Olay kontrol altında",
    renkler = Renkler(
        zemin = Color(0xFF0E1F18), kart = Color(0xFF183027), kartUst = Color(0xFF244437), metin = Color(0xFFF2F7F3), soluk = Color(0xFFB3C7BC),
        ana = Color(0xFFEAF5EE), anaUstu = Color(0xFF0F4F35), iyi = Color(0xFF6FDDA3), uyari = Color(0xFFFFC05C), kotu = Color(0xFFFF8A7D),
    ),
    sahneler = Sahneler,
    rutbeler = listOf("Yeni çalışan", "Dikkatli göz", "Çalışan temsilcisi", "Güvenlik sorumlusu", "Nöbet şefi"),
    yolSahnesi = { z -> yolCiz(z) },
) }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Gorseller.ac = assets::open
        val koyu = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        enableEdgeToEdge(koyu, koyu)
        val vm: OyunVM by viewModels { viewModelFactory { initializer { OyunVM(application) } } }
        setContent { NobetUygulamasi(IsgNobeti, vm) }
    }
}
