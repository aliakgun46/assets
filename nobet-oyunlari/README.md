# Nöbet oyunları

Ortak motorlu, sektör başına ayrı Android vaka oyunları: Ambulans Nöbeti ve Şantiye Nöbeti.

- `motor`: oyun kuralları (saf Kotlin) · `veri`: vaka okuma ve kayıt · `arayuz`: ortak ekranlar · `ambulans`, `santiye`: uygulamalar, görseller ve vakalar · `araclar/gorsel`: 3B görsel üretimi
- Test ve APK: `./gradlew test :ambulans:assembleDebug :santiye:assembleDebug` (JDK 17+, Android SDK 36)
- Ekran görüntüleri test sırasında `<uygulama>/build/ekranlar` içine yazılır.
- Uzman onayı olmayan vaka, soru ya da kütüphane kartı varken yayın derlemesi bilerek durur.
- Yazı tipleri: Saira Semi Condensed ve Mulish (SIL Open Font License 1.1).
- Uzman onayı: `python araclar/uzman_dosyasi.py yaz santiye dosya.docx` inceleme dosyasını üretir, `aktar santiye dosya.docx --kaydet` doldurulmuş dosyadaki onayları işler (`python-docx` gerekir). Metni sonradan değişen madde onaylı sayılmaz.
