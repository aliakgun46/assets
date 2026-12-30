# Değişiklikler

## Sürüm 3.2 - 30.12.2026
Site artık `index.html` silinse de çalışır; ana klasördeki `.htaccess` eksikse panele girince kendiliğinden eklenir.
Yeni: `inc/sablon.html`, `inc/kok-htaccess.txt`. Değişen: `index.php`, `panel/index.php`

## Sürüm 3 düzeltme - 30.12.2026
Başkan bölümündeki çizim yerine gerçek portre fotoğrafı (`img/baskan.webp`). Gerçek kullanımda panelden **Sayfa Metinleri > Başkanın Özgeçmişi** ile değiştirin.
Değişen: `img/`, `js/app.js`, `js/data.js`, `css/style.css`, `inc/turler.php`, `inc/foto.php`, `panel/icerik.php`, `.htaccess`, `sql/ornek-icerik.json`, `FOTOGRAFLAR.md`

## Sürüm 3 - 27.12.2026
Sitedeki bütün bölümler panele bağlandı, formlar gerçekten çalışıyor.

- **Başvurular:** Beyaz Masa, Bilgi Edinme, Başkana Mesaj, İletişim, fotoğraf isteği, site puanı ve hayvan sahiplenme formları panele düşer. Vatandaş numara ve takip koduyla durumu sorgular. Excel'e aktarma ve e-posta bildirimi var.
- **Yeni panel bölümleri:** foto/video galeri, canlı yayın, anket, yönetim ve meclis, müdürlükler, komisyonlar, yayınlar, belgeler, meclis kararları, sayfa metinleri, gezilecek yerler, müzeler, mahalleler, ilçeler, kardeş şehirler, otobüs hatları, hava durumu, tahsilat noktaları
- **PDF yükleme**, YouTube videosu, sosyal medya / mobil uygulama / harita / ödeme / E-İmar bağlantıları, sayfa altı yazısı
- **Kullanıcılar:** yönetici ve editör yetkisi, şifremi unuttum
- Yeni dosyalar: `api/`, `inc/{api,guncelleme,hava}.php`, `panel/{basvurular,kullanicilar,sifre}.php`, `panel/.user.ini`, `sql/kurulum-3.sql`, `uploads/belge/`
- Değişen dosyalar: `index.php`, `inc/`, `panel/`, `install/`, `sql/`, `js/{app,canli,data}.js`, `css/style.css`, `.gitignore`, `KURULUM.md`, `OKUBENI.md`
- Veritabanı: `basvuru`, `anket_oy`, `istek` tabloları; `kullanici` tablosuna `eposta`, `sifirlama`, `sifirlama_son`. Panele ilk girişte kendiliğinden eklenir.

## Sürüm 2 - 27.12.2026
Yönetim paneli eklendi. Site artık içeriğini veritabanından alıyor.

- Yeni: `index.php`, `panel/`, `inc/`, `install/`, `sql/`, `uploads/`, `logs/`, `js/canli.js`, `.htaccess`, `KURULUM.md`
- Değişen: `js/app.js` (şehir adı ayardan geliyor, ana sayfada son 10 haber ve duyuru, güncel eczane tarihi), `js/photos.js` (yüklenen fotoğraflar), `OKUBENI.md`
- Veritabanı: `sql/kurulum.sql` (kurulum sihirbazı kendisi yükler)

## Sürüm 1
İlk sürüm: ana sayfa, iç sayfalar, mobil görünüm.
