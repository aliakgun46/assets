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
- **Fotoğraf yüklenmiyor:** cPanel > PHP ayarlarında `upload_max_filesize` ve `post_max_size` değerlerini 10M yapın.
- **Nginx kullanan hosting:** `.htaccess` çalışmaz; `inc`, `sql` ve `logs` klasörlerini sunucu ayarından dışarıya kapattırın.
- **Şifre unutuldu:** phpMyAdmin > `kullanici` tablosunda `sifre` alanına yeni bir `password_hash` özeti yazılmalıdır.
