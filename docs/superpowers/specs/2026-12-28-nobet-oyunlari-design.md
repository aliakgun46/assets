# Nöbet oyunları: tasarım

Durum: onaylandı (28 Aralık 2026). Kullanıcı önce Ambulans Nöbeti ile başlanmasını istedi. "Öneri" yazan yerler benim kararım, değiştirilebilir.

## Amaç
vaka112.com ile aynı konseptte, daha detaylı Android vaka oyunları yapmak. Her sektör ayrı bir uygulama. İlk iki uygulama İnşaat ve Acil Sağlık.
Varsayım (doğrulanmadı): uygulamalar Google Play'de herkese açık yayınlanacak.

## Kapsam
**İlk sürümde var:** iki ayrı uygulama, her birinde 10 vaka, üç zorluk, ipucu, soru bankası, kütüphane, rütbe, rozet, günlük vaka. İnternetsiz ve üyeliksiz çalışır.
**İlk sürümde yok:** rakibe karşı mod, eğitmen sınıfları, hesap, reklam, satın alma, iOS, diğer sektörler.
**Olmaması gerekenler:**
- Referans sitenin çizimi, metni, kodu, adı veya logosu kullanılmaz.
- Resmî bir kurum uygulaması gibi görünmez.
- Uzman onayı almamış klinik ya da İSG içeriği yayınlanmaz.

## Yaklaşımlar
| Yol | Artısı | Eksisi |
|---|---|---|
| **A. Ortak motor, sektör başına ayrı uygulama (öneri)** | Bir düzeltme hepsine gider, yeni sektör ağırlıkla içerik işidir | Ortak kısım baştan düzgün ayrılmalı |
| B. Birbirinden bağımsız projeler | Her oyun serbestçe farklılaşır | Aynı iş ve aynı hata her uygulamada tekrarlanır |
| C. Web oyunu yapıp Android'e sarmak | Web sürümü de olur | Akıcılık ve telefona uyum daha zayıf |

Kullanıcı ayrı uygulama istedi. Bunun nasıl yapılacağı (A) benim önerim.

## Uygulamalar ve sıra
| Sıra | Çalışma adı (öneri) | Oyuncunun rolü | Bar | Paket |
|---|---|---|---|---|
| 1 | Ambulans Nöbeti | Paramedik | Hasta Durumu | `com.nobet.ambulans` |
| 2 | Şantiye Nöbeti | İş güvenliği uzmanı | Şantiye Güvenliği | `com.nobet.santiye` |

Sırayı kullanıcı seçti. Ad ve paket uygunluğu yayından önce kontrol edilecek.
Sonraki sektörler: itfaiye, elektrik ve enerji, oto servis, fabrika ve bakım, mutfak ve gıda, güvenlik ve afet.

## Oyun akışı
1. **Anons:** kısa çağrı metni, yer, ilk bilgi, zorluk seçimi.
2. **Hazırlık:** ekip ve sınırlı sayıda malzeme seçilir. Eksik malzeme sahada istenir, süre kaybettirir.
3. **Yola çıkış:** atlanabilen kısa sahne.
4. **Olay yeri güvenliği:** kişisel koruyucu ve çevre kontrolü. Atlamak puan kaybettirir, bazı vakalarda yeni bir olay başlatır.
5. **İnceleme:** ölçüm ve gözlem yapılmadan değerler `--` görünür.
6. **Müdahale:** her işlem süre alır; durumu, barı ve sonraki olayları değiştirir.
7. **Teslim:** oyuncu ön tanısını ya da kök nedeni seçer.
8. **Sonuç:** puan, atlanan ve zararlı adımlar, doğru sıra ve gerekçeleri.

```
+--------------------------------+
| X  İskele çökmesi  İpucu 01:24 |
| Güvenlik [#######-----] %58    |
+------+------------------+------+
|Gözlem|                  |Çevre |
|Ölçüm |   OLAY YERİ      |Enerji|
|Tanık |  (dokunulabilir  |Destek|
|Belge |     noktalar)    |KKD   |
+------+------------------+------+
| Ekip: 2 boşta | Çanta: 4 parça |
| Son: Alan şeritle çevrildi     |
|        [ Teslim et ]           |
+--------------------------------+
```

## Kurallar
- Bar 0-100. Başlangıç değeri ve saniyelik düşüş vakada yazılıdır. 0 olursa vaka kaybedilir.
- Vaka saati gerçek sürenin 3 katı hızla akar. Duraklatınca, uygulama arka plana geçince durur.
- Olaylar süreye, bara veya yapılan/yapılmayan işleme bağlı tetiklenir. Rastgelelik tohumludur; aynı tohum aynı vakayı üretir.
- Aynı anda en fazla boştaki ekip sayısı kadar işlem yürür.
- Puan 100 üzerinden: zorunlu adımlar 50, doğru sıra 15, süre 15, teslim kararı 10, olay yeri güvenliği 10. Her zararlı işlem -10. Alt sınır 0. Kaybedilen vakada en fazla 40.

| Zorluk | Düşüş | İpucu | Hazırlık ve ekip |
|---|---|---|---|
| Kolay | x0,7 | Sınırsız, gerekçeli | Önerilen çanta hazır |
| Orta | x1 | 3 adet, her biri -3 puan | Oyuncu seçer |
| Zor | x1,4 | Yok | Oyuncu seçer, ek olay çıkar |

- **Rütbe:** her vakanın en iyi puanları toplanır; toplam puanın %0, 20, 40, 60 ve 80'inde beş rütbe açılır. Bütün vakalar baştan açıktır.
- **Günlük vaka:** tarih tohumuyla seçilir, internet gerekmez. Seri, telefonun yerel gününe göre sayılır.

## Vakalar
**Şantiye Nöbeti:** iskele çökmesi; kazı göçmesi; kule vinçte sallanan yük; elektrik çarpması; beton dökümünde kalıp açılması; kapalı alanda gaz; çatı kenarında korumasız çalışma; iş makinesi ve yaya çakışması; kaynak kıvılcımından yangın; sıcakta fenalaşan işçi.

**Ambulans Nöbeti:** kardiyak arrest; göğüs ağrısı; hipoglisemi; astım atağı; anafilaksi; nöbet; inme; motosiklet kazasında masif kanama; karbonmonoksit zehirlenmesi; çok yaralılı kazada triyaj.

Bu başlıklar yaygın eğitim konularıdır. Kişi, öykü, metin ve değerler sıfırdan yazılır.

## İçerik doğruluğu
- Her vaka ve soru `kaynak`, `uzmanOnayi` (ad, unvan, tarih) alanı taşır.
- İnşaat kaynağı: 6331 sayılı Kanun ve Yapı İşlerinde İSG Yönetmeliği. Sağlık kaynağı: Sağlık Bakanlığı acil sağlık algoritmaları. Metin yazılırken güncel sürüm açılıp kontrol edilir.
- Onaysız içerik deneme sürümünde "taslak" etiketiyle görünür. Yayın derlemesi onaysız içerik bulursa durur.
- Açılışta ve Hakkında'da: eğitim amaçlıdır, resmî değildir, gerçek acil durumda 112 aranır.

## Yapı
- Kotlin ve Jetpack Compose, en düşük Android 8.0 (API 26), dikey ekran, Türkçe.
- `:motor` saf Kotlin oyun kuralları, Android'e bağımlı değil. `:arayuz` ortak ekranlar. `:veri` kayıt ve içerik okuma. `:santiye` ve `:ambulans` uygulamalar: tema, çizim, vaka dosyaları.
- Vakalar JSON dosyasıdır: başlangıç durumu, ölçümler, işlemler, olaylar, adımlar, puan, kaynak. Sektöre özgü ad ve grup içerikten gelir, motorda sektör adı geçmez.
- İlerleme telefonda saklanır. İnternet izni istenmez.
- Görseller özgün, fotoğrafa yakın 3B görüntüdür (Blender Cycles, `araclar/gorsel`). Durum değişince başka kare gösterilir, takılan malzeme ayrı katman olarak eklenir. Hazır fotoğraf ve başka oyundan görsel kullanılmaz. İnşaat sarı-antrasit, ambulans kırmızı-lacivert.
- Dokunma alanı en az 48dp, ekran okuyucu etiketleri var, renk tek başına bilgi taşımaz, sesler kapatılabilir.

## Hata durumları
- Bozuk vaka dosyası derlemede testle yakalanır; cihazda okunamazsa o vaka listede kapalı görünür, uygulama çökmez.
- Uygulama vaka ortasında kapanırsa açılışta "Devam et" ya da "Baştan" sorulur.

## Kontrol
- Motor testleri: bar, zaman, olay, ekip, puan, tohum.
- Her vaka için otomatik oynatma: doğru sıra en az 90 puanla kazanır, hiçbir şey yapmamak kaybettirir.
- Her uygulamada açılıştan sonuca bir vaka emülatörde ya da telefonda oynanır.

## Teslim sırası
1. Motor ve tek vakayla (piknikte arı sokması) oynanabilir Ambulans Nöbeti APK'sı. **Burada durulur, oynanış denenir.**
2. Ambulans Nöbeti'nin kalan 9 vakası, soru bankası (60 soru), kütüphane, rütbe ve rozetler.
3. Aynı motorla Şantiye Nöbeti.
4. Uzman onayı ve Google Play hazırlığı.

## Yapana bırakılan
Metinlerin üslubu, rozet adları, geçiş animasyonları, vaka başına düşüş hızı ve ekip sayısı.
