# Kurulum

Gerekenler: PHP 8.1 veya üzeri ve MySQL/MariaDB olan bir hosting (cPanel vb.).

1. cPanel > **MySQL Veritabanları**: bir veritabanı ve bir kullanıcı oluşturun, kullanıcıyı veritabanına **Tüm yetkiler** ile ekleyin.
2. Zip'in içindeki `belediye-sitesi` klasörünün **içindekileri** `public_html` klasörüne yükleyin.
3. Tarayıcıda sitenizi açın. Kurulum sayfası kendiliğinden gelir.
4. Veritabanı bilgilerini, şehir adını, yönetici adını ve şifresini yazıp **Kur** düğmesine basın.
5. Hostingden `install` klasörünü silin.

Yönetim paneli: `siteadresiniz.com/panel`

## Sorun olursa
- **403 hatası (kaydederken):** Hostingin güvenlik duvarı (mod_security) engelliyor olabilir. Hosting desteğine yazın.
- **500 hatası (site hiç açılmıyorsa):** Hosting `.htaccess` içindeki `Options -Indexes` satırına izin vermiyor olabilir; `.htaccess` ve `uploads/.htaccess` dosyalarından o satırı silin.
- **"Bir sorun oluştu" sayfası:** Ayrıntı `logs/hata.log` dosyasındadır.
- **Nginx kullanan hosting:** `.htaccess` çalışmaz; `inc`, `sql` ve `logs` klasörlerini sunucu ayarından dışarıya kapattırın.
- **PDF veya fotoğraf yüklenmiyor:** Sınırlar `panel/.user.ini` dosyasında 16 MB olarak ayarlı. Hosting bu dosyayı okumuyorsa cPanel > PHP ayarlarından aynı değerleri girin.
- **Şifre unutuldu:** Giriş sayfasında **Şifremi unuttum**. Bağlantı hesabınıza yazdığınız e-postaya gelir (panel > Hesabım). E-posta gelmiyorsa hostingin PHP `mail` gönderimi kapalı olabilir, hosting desteğine sorun.

## 2. sürümden 3. sürüme geçiş
1. phpMyAdmin'den veritabanının, dosya yöneticisinden `uploads` klasörünün yedeğini alın.
2. `degisen_dosyalar_v3.zip` içindeki `belediye-sitesi` klasörünün **içindekileri** eskilerin üzerine yükleyin. `inc/config.php` ve yüklediğiniz fotoğraflar zip'te yoktur, yerinde kalır.
3. Panele girin. Veritabanı kendiliğinden güncellenir, içerikleriniz durur, yeni bölümler örnek kayıtlarla gelir.
4. `install` klasörünü yine silin.

## Yayına almadan önce
- **Sayfa Metinleri > KVKK Aydınlatma Metni:** Formlar ad, telefon ve mesaj kaydeder. Metni bir hukukçuya hazırlatın.
- **Site Bilgileri:** telefon, adres, sosyal medya, borç ödeme ve E-İmar adresleri, bildirim e-postası, hava durumu konumu.
- Örnek kişi, haber, tutar ve belgeleri kendi içeriğinizle değiştirin; sonra **Sayfa altı yazısı**nı güncelleyin.
