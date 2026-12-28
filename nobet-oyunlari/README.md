# Nöbet oyunları

Ortak motorlu, sektör başına ayrı Android vaka oyunları. İlk uygulama: Ambulans Nöbeti.

- `motor`: oyun kuralları (saf Kotlin) · `veri`: vaka okuma ve kayıt · `arayuz`: ortak ekranlar · `ambulans`: uygulama, çizim ve vakalar
- Test ve APK: `./gradlew test :ambulans:assembleDebug` (JDK 17+, Android SDK 36)
- Ekran görüntüleri test sırasında `ambulans/build/ekranlar` içine yazılır.
- Uzman onayı olmayan vaka, soru ya da kütüphane kartı varken yayın derlemesi bilerek durur.
- Yazı tipleri: Saira Semi Condensed ve Mulish (SIL Open Font License 1.1).
