# Ambulans Nöbeti, 1. teslim: uygulama planı

> **For agentic workers:** REQUIRED SUB-SKILL: superpowers:executing-plans. Kullanıcı "Ambulansla başla" dediği için bu oturumda doğrudan uygulanıyor.

**Goal:** Tek vakalı (anafilaksi) Ambulans Nöbeti'ni telefona kurulabilir APK olarak çıkarmak.
**Architecture:** Kurallar saf Kotlin `:motor` modülünde; vaka JSON'dan gelir; `:arayuz` ortak Compose ekranları; `:ambulans` tema, çizim ve içerik verir. Kayıt, komut listesini aynı tohumla yeniden oynatarak geri yüklenir.
**Tech Stack:** Kotlin, Compose, kotlinx.serialization, JUnit4, Robolectric, Roborazzi.
**Spec:** `docs/superpowers/specs/2026-12-28-nobet-oyunlari-design.md`

## Global Constraints
- Kod `nobet-oyunlari/` altında. minSdk 26, dikey, Türkçe, internet izni yok, dokunma alanı en az 48dp.
- `:motor` içinde Android ve sektör adı geçmez.
- `uzmanOnayi` boş vaka debug'da "Taslak" görünür, release derlemesini durdurur.

## Review Focus
- Aynı işleme hızlı çift dokunma: ikinci dokunuş reddedilir (Görev 1).
- Vaka ortasında uygulamanın kapanması: aynı durumla devam (Görev 1).
- Bozuk vaka dosyası: vaka kapalı görünür, uygulama çökmez (Görev 2).
- Hiçbir şey yapmadan teslim: yüksek puan vermez (Görev 1).
- Arka plana geçiş: saat durur (Görev 3).

### Görev 1: Motor
**Files:** `motor/src/main/kotlin/com/nobet/motor/{Model,Oyun,Puan}.kt`, test `OyunTest.kt`
**Produces:** `Oyun(vaka, zorluk, canta, tohum)`; `tik()`, `baslat(id): Baslatma`, `teslimEt(id): Boolean`, `ipucu(): Ipucu?`, `durum: OyunDurumu`, `kayit(): Kayit`, `Oyun.surdur(vaka, kayit): Oyun?`, `puanla(): PuanDokumu`
- [ ] Testler: bar düşüşü x0,7/1/1,4; sıfırda kayıp; ekip sınırı; çift dokunma; koşul; eksik malzeme süresi; olay bir kez ve tohumla aynı; zararlı işlem -10; kayıpta en fazla 40; kayıt eşitliği; boş teslim < 40
- [ ] Çalıştır, başarısız gör; uygula; geçir; commit

### Görev 2: İçerik ve veri
**Files:** `ambulans/src/main/assets/vakalar/ari_sokmasi.json`, `veri/.../VakaDeposu.kt`, `veri/.../Ilerleme.kt`, `ambulans/src/test/.../IcerikTest.kt`
- [ ] Testler: ipuçlarını izleyen oyuncu her zorlukta kazanır (kolay ve ortada puan >= 90, ipucu cezası hariç); hiçbir şey yapmamak kaybettirir; bütün başvurular tanımlı; bozuk dosya listeyi çökertmez
- [ ] Uygula; geçir; release kapısını dene; commit

### Görev 3: Ekranlar ve çizim
**Files:** `arayuz/.../{Tema,Simgeler,OyunVM,Uygulama,VakaEkranlari,OyunEkrani,SonucEkrani}.kt`, `ambulans/.../{MainActivity,PiknikSahnesi}.kt`, `EkranTest.kt`
- [ ] Testler: uyarıdan sonuca tam akış; arka planda saat durur; ekran görüntüleri
- [ ] Uygula; görüntülere bakıp düzelt; `assembleDebug`; APK'yı ver; commit
