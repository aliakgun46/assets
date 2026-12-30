# Nöbet oyunları

Ortak motorlu, sektör başına ayrı Android vaka oyunları: Ambulans Nöbeti, Şantiye Nöbeti ve İSG Nöbeti.

- `motor`: oyun kuralları (saf Kotlin) · `veri`: vaka okuma ve kayıt · `arayuz`: ortak ekranlar · `ambulans`, `santiye`, `isg`: uygulamalar, görseller ve vakalar · `araclar/gorsel`: 3B görsel üretimi
- Test ve APK: `./gradlew test :ambulans:assembleDebug :santiye:assembleDebug :isg:assembleDebug` (JDK 17+, Android SDK 36)
- Ekran görüntüleri test sırasında `<uygulama>/build/ekranlar` içine yazılır.
- Uzman onayı olmayan vaka, soru, kütüphane kartı, ders ya da tehlike avı varken yayın derlemesi bilerek durur.
- Yazı tipleri: Saira Semi Condensed ve Mulish (SIL Open Font License 1.1).
- Uzman onayı: `python araclar/uzman_dosyasi.py yaz santiye dosya.docx` (`ambulans` ve `isg` de olur) inceleme dosyasını üretir, `aktar santiye dosya.docx --kaydet` doldurulmuş dosyadaki onayları işler (`python-docx` gerekir). Metni sonradan değişen madde onaylı sayılmaz.
- İSG Nöbeti'nin dersleri, soruları ve avları `isg/src/main/assets/egitim.json` dosyasındadır. Mevzuat dayanakları `docs/isg-mevzuat-ozeti.md`, tasarım `docs/isg-nobeti-tasarim.md`.
- Yeni sahne: `python isg3d.py <sahne> [kare] [-h]` (kareyi ve taslak kaliteyi seçer), sonra `python isle.py <çıktı> <uygulama>/src/main/assets/gorsel`.
