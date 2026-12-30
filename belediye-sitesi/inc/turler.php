<?php
declare(strict_types=1);

/* Panelde yönetilen içerik türleri. Alan: [etiket, tip, zorunlu, ek]
   tip: metin | uzun | tarih | saat | sayi | tam | secim | foto | adres | pdf | youtube | renk
   sirali: elle sıralanır, enaz: yayında kalması gereken en az kayıt, sabit: eklenip silinemez */
const TURLER = [
    'haber' => ['grup' => 'Güncel', 'ad' => 'Haberler', 'tek' => 'Haber', 'link' => 'guncel/haberler/', 'alan' => [
        'b' => ['Başlık', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Haber metni', 'uzun', true, 'Yeni paragraf için bir satır boş bırakın.'],
    ]],
    'duyuru' => ['grup' => 'Güncel', 'ad' => 'Duyurular', 'tek' => 'Duyuru', 'link' => 'guncel/duyurular/', 'alan' => [
        'b' => ['Başlık', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'm' => ['Duyuru metni', 'uzun', true],
        'dosya' => ['Ek dosya', 'pdf', false],
    ]],
    'etkinlik' => ['grup' => 'Güncel', 'ad' => 'Etkinlikler', 'tek' => 'Etkinlik', 'link' => 'guncel/etkinlikler/', 'alan' => [
        'b' => ['Etkinlik adı', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'saat' => ['Saat', 'saat', true],
        'yer' => ['Yer', 'metin', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Açıklama', 'uzun', true],
    ]],
    'proje' => ['grup' => 'Güncel', 'ad' => 'Projeler', 'tek' => 'Proje', 'link' => 'projeler/detay/', 'alan' => [
        'b' => ['Proje adı', 'metin', true],
        'kat' => ['Kategori', 'secim', true, ['ulasim' => 'Ulaşım', 'cevre' => 'Çevre ve Şehircilik', 'teknoloji' => 'Bilim ve Teknoloji', 'turizm' => 'Tarih ve Turizm', 'sosyal' => 'Sosyal Belediyecilik', 'kultur' => 'Kültür ve Sanat']],
        'durum' => ['Durum', 'secim', true, ['devam-eden' => 'Devam Eden', 'planlanan' => 'Planlanan', 'tamamlanan' => 'Tamamlanan']],
        'tarih' => ['Başlama tarihi', 'tarih', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Açıklama', 'uzun', true],
    ]],
    'slider' => ['grup' => 'Güncel', 'ad' => 'Ana Sayfa Slider', 'tek' => 'Slayt', 'sirali' => true, 'enaz' => 1, 'alan' => [
        'kalin' => ['Kalın yazı', 'metin', true],
        'ince' => ['İnce yazı', 'metin', true],
        'href' => ['Butonun açacağı sayfa', 'adres', true, 'Örnek: #/projeler (sitede sayfayı açıp adresin # ile başlayan kısmını kopyalayın)'],
        'img' => ['Fotoğraf', 'foto', true],
    ]],
    'ihale' => ['grup' => 'E-Belediye', 'ad' => 'İhaleler', 'tek' => 'İhale', 'alan' => [
        'b' => ['İhale adı', 'metin', true],
        'turu' => ['Tür', 'secim', true, ['Açık İhale' => 'Açık İhale', 'Doğrudan Temin' => 'Doğrudan Temin']],
        'tarih' => ['İhale tarihi', 'tarih', true],
        'durum' => ['Durum', 'secim', true, ['Açık' => 'Açık', 'Sonuçlandı' => 'Sonuçlandı', 'İptal' => 'İptal']],
    ]],
    'hal' => ['grup' => 'E-Belediye', 'ad' => 'Hal Fiyatları', 'tek' => 'Ürün', 'sirali' => true, 'alan' => [
        'b' => ['Ürün', 'metin', true],
        'turu' => ['Tür', 'secim', true, ['Sebze' => 'Sebze', 'Meyve' => 'Meyve']],
        'enaz' => ['En az (₺/kg)', 'sayi', true],
        'encok' => ['En çok (₺/kg)', 'sayi', true],
    ]],
    'eczane' => ['grup' => 'E-Belediye', 'ad' => 'Nöbetçi Eczaneler', 'tek' => 'Eczane', 'sirali' => true, 'alan' => [
        'b' => ['Eczane adı', 'metin', true],
        'adres' => ['Adres', 'metin', true],
        'tel' => ['Telefon', 'metin', true],
    ]],
    'vefat' => ['grup' => 'E-Belediye', 'ad' => 'Vefat Edenler', 'tek' => 'Vefat', 'alan' => [
        'b' => ['Adı soyadı', 'metin', true],
        'tarih' => ['Vefat tarihi', 'tarih', true],
        'yakin' => ['Cenaze sahibi', 'metin', false],
        'yer' => ['Defin yeri', 'metin', false],
        'ada' => ['Mezar ada / sıra', 'metin', false],
        'taziye' => ['Taziye bilgisi', 'metin', false],
    ]],
    'hayvan' => ['grup' => 'E-Belediye', 'ad' => 'Hayvan Sahiplenme', 'tek' => 'Hayvan', 'sirali' => true, 'alan' => [
        'b' => ['Adı', 'metin', true],
        'turu' => ['Tür', 'secim', true, ['Kedi' => 'Kedi', 'Köpek' => 'Köpek', 'Diğer' => 'Diğer']],
        'bilgi' => ['Cinsiyet ve yaş', 'metin', true],
        'img' => ['Fotoğraf', 'foto', true],
    ]],
    'galeri' => ['grup' => 'Güncel', 'ad' => 'Foto Galeri', 'tek' => 'Fotoğraf', 'sirali' => true, 'alan' => [
        'b' => ['Başlık', 'metin', true],
        'yer' => ['Nerede görünsün', 'secim', true, ['foto' => 'Foto Galeri', 'baskan' => 'Başkanın Fotoğrafları']],
        'img' => ['Fotoğraf', 'foto', true],
    ]],
    'video' => ['grup' => 'Güncel', 'ad' => 'Video Galeri', 'tek' => 'Video', 'sirali' => true, 'alan' => [
        'b' => ['Başlık', 'metin', true],
        'youtube' => ['YouTube bağlantısı', 'youtube', false, 'Boş bırakılırsa yalnızca kapak fotoğrafı açılır.'],
        'img' => ['Kapak fotoğrafı', 'foto', true],
    ]],
    'kamera' => ['grup' => 'Güncel', 'ad' => 'Canlı Yayınlar', 'tek' => 'Canlı yayın', 'sirali' => true, 'alan' => [
        'b' => ['Kamera adı', 'metin', true],
        'youtube' => ['YouTube canlı yayın bağlantısı', 'youtube', false],
        'img' => ['Kapak fotoğrafı', 'foto', true],
    ]],
    'anket' => ['grup' => 'Güncel', 'ad' => 'Anketler', 'tek' => 'Anket', 'sirali' => true, 'alan' => [
        'b' => ['Soru', 'metin', true],
        'm' => ['Seçenekler', 'uzun', true, 'Her satıra bir seçenek (en az 2, en fazla 10). Sitede listenin en üstündeki yayında olan anket görünür. Oy başladıktan sonra seçeneklerin sırasını değiştirmeyin.'],
    ]],
    'kisi' => ['grup' => 'Kurumsal', 'ad' => 'Yönetim ve Meclis', 'tek' => 'Kişi', 'sirali' => true, 'alan' => [
        'b' => ['Adı soyadı', 'metin', true],
        'grup' => ['Bölüm', 'secim', true, ['yardimci' => 'Başkan Yardımcısı', 'meclis' => 'Meclis Üyesi', 'encumen' => 'Encümen Üyesi', 'eski' => 'Eski Başkan']],
        'gorev' => ['Görevi', 'metin', true, 'Eski başkanlarda dönemi yazın. Örnek: 2014 - 2024'],
        'img' => ['Fotoğraf', 'foto', false],
    ]],
    'mudurluk' => ['grup' => 'Kurumsal', 'ad' => 'Müdürlükler', 'tek' => 'Müdürlük', 'sirali' => true, 'alan' => [
        'b' => ['Müdürlük adı', 'metin', true],
        'bagli' => ['Bağlı olduğu makam', 'secim', true, ['0' => 'Başkan', '1' => '1. başkan yardımcısı', '2' => '2. başkan yardımcısı', '3' => '3. başkan yardımcısı', '4' => '4. başkan yardımcısı', '5' => '5. başkan yardımcısı']],
        'mudur' => ['Müdür', 'metin', false],
        'dahili' => ['Dahili telefon', 'metin', false],
        'eposta' => ['E-posta', 'metin', false],
        'm' => ['Görev alanı', 'uzun', false],
    ]],
    'komisyon' => ['grup' => 'Kurumsal', 'ad' => 'Komisyonlar', 'tek' => 'Komisyon', 'sirali' => true, 'alan' => [
        'b' => ['Komisyon adı', 'metin', true],
        'm' => ['Üyeler', 'uzun', true, 'Her satıra bir kişi yazın.'],
    ]],
    'yayin' => ['grup' => 'Kurumsal', 'ad' => 'Yayınlar', 'tek' => 'Yayın', 'sirali' => true, 'alan' => [
        'b' => ['Yayın adı', 'metin', true],
        'kat' => ['Kategori', 'secim', true, ['faaliyet' => 'Faaliyet Raporu', 'plan' => 'Stratejik Plan', 'yonetmelik' => 'Yönetmelik', 'dergi' => 'Dergi ve Bülten']],
        'dosya' => ['PDF dosyası', 'pdf', false],
        'img' => ['Kapak fotoğrafı', 'foto', false],
        'renk' => ['Kapak rengi', 'renk', true, 'Kapak fotoğrafı yoksa bu renk kullanılır.'],
    ]],
    'belge' => ['grup' => 'Kurumsal', 'ad' => 'Belgeler ve Formlar', 'tek' => 'Belge', 'sirali' => true, 'alan' => [
        'b' => ['Belge adı', 'metin', true],
        'yer' => ['Nerede görünsün', 'secim', true, ['yonetmelik' => 'Yönetmelikler', 'form' => 'Beyanname Formları', 'plan' => 'Revizyon İmar Planları']],
        'dosya' => ['PDF dosyası', 'pdf', false],
    ]],
    'meclis' => ['grup' => 'Kurumsal', 'ad' => 'Meclis Kararları', 'tek' => 'Toplantı', 'alan' => [
        'b' => ['Toplantı adı', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'gundem' => ['Gündem dosyası', 'pdf', false],
        'karar' => ['Karar dosyası', 'pdf', false],
    ]],
    'sayfa' => ['grup' => 'Kurumsal', 'ad' => 'Sayfa Metinleri', 'tek' => 'Sayfa', 'sabit' => true, 'alan' => [
        'b' => ['Sayfa (yalnızca panelde görünür)', 'metin', true],
        'img' => ['Fotoğraf', 'foto', false],
        'm' => ['Metin', 'uzun', true, 'Yeni paragraf için bir satır boş bırakın.'],
        'l' => ['Maddeler', 'uzun', false, 'Her satıra bir madde. Belediye Rehberi sayfalarında “Gerekli Belgeler” listesidir.'],
    ]],
    'kesfet' => ['grup' => 'Şehir', 'ad' => 'Gezilecek Yerler', 'tek' => 'Yer', 'sirali' => true, 'enaz' => 2, 'link' => 'kent-rehberi/', 'alan' => [
        'b' => ['Yer adı', 'metin', true],
        'slogan' => ['Kısa söz', 'metin', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Tanıtım metni', 'uzun', true],
    ]],
    'muze' => ['grup' => 'Şehir', 'ad' => 'Müzeler', 'tek' => 'Müze', 'sirali' => true, 'alan' => [
        'b' => ['Müze adı', 'metin', true],
        'saat' => ['Ziyaret saatleri', 'metin', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Tanıtım metni', 'uzun', true],
    ]],
    'mahalle' => ['grup' => 'Şehir', 'ad' => 'Mahalle ve Muhtarlar', 'tek' => 'Mahalle', 'sirali' => true, 'alan' => [
        'b' => ['Mahalle', 'metin', true],
        'muhtar' => ['Muhtar', 'metin', true],
        'tel' => ['Telefon', 'metin', false],
        'toplanma' => ['Afet toplanma alanı', 'metin', false],
    ]],
    'ilce' => ['grup' => 'Şehir', 'ad' => 'İlçeler ve Nüfus', 'tek' => 'İlçe', 'sirali' => true, 'alan' => [
        'b' => ['İlçe', 'metin', true],
        'nufus' => ['Nüfus', 'tam', true],
    ]],
    'kardes' => ['grup' => 'Şehir', 'ad' => 'Kardeş Şehirler', 'tek' => 'Kardeş şehir', 'sirali' => true, 'alan' => [
        'b' => ['Şehir', 'metin', true],
        'konu' => ['İş birliği konusu', 'metin', true],
        'yil' => ['Yıl', 'tam', true],
    ]],
    'hat' => ['grup' => 'Şehir', 'ad' => 'Otobüs Hatları', 'tek' => 'Hat', 'sirali' => true, 'alan' => [
        'b' => ['Hat adı', 'metin', true],
        'no' => ['Hat numarası', 'metin', true],
        'guzergah' => ['Güzergâh', 'metin', true],
        'renk' => ['Renk', 'renk', true, 'Temsilî haritada ilk 7 hat çizilir, hepsi listede görünür.'],
    ]],
    'hava' => ['grup' => 'Şehir', 'ad' => 'Hava Durumu (elle)', 'tek' => 'Gün', 'alan' => [
        'b' => ['Açıklama', 'metin', true, 'Örnek: Parçalı bulutlu. Site Bilgileri’nde konum girildiyse hava kendiliğinden gelir, burası kullanılmaz.'],
        'tarih' => ['Gün', 'tarih', true],
        'enyuksek' => ['En yüksek (°C)', 'derece', true],
        'endusuk' => ['En düşük (°C)', 'derece', true],
        'simge' => ['Simge', 'secim', true, ['sun' => 'Güneşli', 'weather' => 'Parçalı bulutlu', 'cloud' => 'Bulutlu', 'rain' => 'Yağmurlu', 'snow' => 'Karlı']],
    ]],
    'tahsilat' => ['grup' => 'E-Belediye', 'ad' => 'Tahsilat Noktaları', 'tek' => 'Nokta', 'sirali' => true, 'alan' => [
        'b' => ['Nokta adı', 'metin', true],
        'adres' => ['Adres', 'metin', true],
        'saat' => ['Çalışma saatleri', 'metin', true],
    ]],
];

/* Alan: [etiket, en fazla karakter, zorunlu, tip, grup, açıklama]. İlk sütunlar sitede herkese görünür. */
const SITE_ALANLARI = [
    'ad' => ['Şehir adı', 40, true, 'metin', 'Belediye', 'Yalnızca şehir adını yazın, “Belediyesi” kendiliğinden eklenir.'],
    'tel' => ['Telefon', 30, true, 'metin', 'Belediye', ''],
    'whatsapp' => ['WhatsApp', 30, true, 'metin', 'Belediye', ''],
    'masa' => ['Beyaz Masa hattı', 15, true, 'metin', 'Belediye', ''],
    'eposta' => ['E-posta', 100, true, 'eposta', 'Belediye', ''],
    'kep' => ['KEP adresi', 100, false, 'metin', 'Belediye', ''],
    'adres' => ['Adres', 200, true, 'metin', 'Belediye', ''],
    'baskan' => ['Başkanın adı soyadı', 80, true, 'metin', 'Belediye', 'Başkanın fotoğrafı ve özgeçmişi: Sayfa Metinleri > Başkanın Özgeçmişi.'],
    'baskanSozu' => ['Ana sayfadaki başkan sözü', 300, true, 'metin', 'Belediye', ''],
    'altbilgi' => ['Sayfa altı yazısı', 200, false, 'metin', 'Belediye', 'Örnek içerikler dururken bu uyarıyı kaldırmayın.'],
    'facebook' => ['Facebook adresi', 200, false, 'link', 'Bağlantılar', 'Boş bırakılan hesapların simgesi sitede görünmez.'],
    'twitter' => ['X (Twitter) adresi', 200, false, 'link', 'Bağlantılar', ''],
    'youtube' => ['YouTube adresi', 200, false, 'link', 'Bağlantılar', ''],
    'instagram' => ['Instagram adresi', 200, false, 'link', 'Bağlantılar', ''],
    'gplay' => ['Google Play adresi', 300, false, 'link', 'Bağlantılar', ''],
    'appstore' => ['App Store adresi', 300, false, 'link', 'Bağlantılar', ''],
    'harita' => ['Google Haritalar adresi', 500, false, 'link', 'Bağlantılar', 'İletişim sayfasında “Yol tarifi al” düğmesi olur.'],
    'borc' => ['Borç sorgulama ve ödeme adresi', 300, false, 'link', 'Bağlantılar', 'Belediyenin tahsilat sisteminin adresi. Boşsa örnek ekran görünür.'],
    'imar' => ['E-İmar adresi', 300, false, 'link', 'Bağlantılar', 'Boşsa örnek ekran görünür.'],
    'su' => ['Su bedeli (₺/m³)', 10, true, 'sayi', 'E-Sayaç tarifesi', ''],
    'atiksu' => ['Atık su bedeli (₺/m³)', 10, true, 'sayi', 'E-Sayaç tarifesi', ''],
];
/* Bunlar yalnızca panelde kullanılır, siteye gönderilmez. */
const GIZLI_ALANLAR = [
    'url' => ['Sitenin adresi', 200, true, 'link', 'Sistem', 'Şifre sıfırlama e-postasındaki bağlantı için kullanılır. Örnek: https://www.siteadi.com'],
    'bildirim' => ['Başvuru bildirimi e-postası', 100, false, 'eposta', 'Sistem', 'Yeni başvuru gelince bu adrese haber gider. Boş bırakılabilir.'],
    'enlem' => ['Hava durumu: enlem', 12, false, 'konum', 'Sistem', 'Google Haritalar’da şehre sağ tıklayınca çıkan ilk sayı. Örnek: 38.6748'],
    'boylam' => ['Hava durumu: boylam', 12, false, 'konum', 'Sistem', 'İkinci sayı. Örnek: 39.2225. İkisi de doluysa hava durumu kendiliğinden güncellenir.'],
];
const AYAR_VARSAYILAN = [
    'ad' => 'Harputova', 'tel' => '0000 000 00 00', 'whatsapp' => '0000 000 00 01', 'masa' => '153', 'eposta' => 'bilgi@belediye.example', 'kep' => 'belediye@kep.example',
    'adres' => 'Merkez Mah. Çınar Caddesi No: 1', 'baskan' => 'Deniz ÖRNEKOĞLU', 'baskanSozu' => 'Bu şehrin her sokağında emeğimiz, her çocuğunun gülüşünde sorumluluğumuz var.',
    'altbilgi' => 'Kurgusal tanıtım sitesi, gerçek bir kurumla ilgisi yoktur.', 'su' => '14.5', 'atiksu' => '7.25',
];

const BASVURU_TURLERI = ['beyaz-masa' => 'Beyaz Masa', 'bilgi-edinme' => 'Bilgi Edinme', 'baskan' => 'Başkana Mesaj', 'iletisim' => 'İletişim', 'foto' => 'Başkanla Fotoğraf', 'puan' => 'Site Değerlendirme', 'sahiplenme' => 'Hayvan Sahiplenme'];
const BASVURU_DURUMLARI = ['yeni' => 'Alındı', 'inceleniyor' => 'İnceleniyor', 'sonuclandi' => 'Sonuçlandı', 'reddedildi' => 'Olumsuz sonuçlandı'];

/** YouTube bağlantısından video kimliği; geçersizse boş. */
function youtubeId(string $u): string
{
    return preg_match('~^https://(?:(?:www\.|m\.)?youtube\.com/(?:watch\?(?:[^#]*&)?v=|live/|embed/|shorts/)|youtu\.be/)([A-Za-z0-9_-]{11})(?![A-Za-z0-9_-])~', $u, $m) ? $m[1] : '';
}

function pdfGecerli(string $y): bool
{
    return preg_match('~^uploads/belge/[a-z0-9-]+\.pdf$~D', $y) === 1 && is_file(KOK . '/' . $y);
}

/** Yalnızca sitenin kendi resim klasörleri kabul edilir. */
function fotoGecerli(string $y): bool
{
    return preg_match('~^((img|uploads)/[a-z0-9-]+\.jpg|img/[a-z0-9-]+\.webp)$~D', $y) === 1 && is_file(KOK . '/' . $y);
}

/** Formu doğrular: [temiz veri, hatalar] */
function alanlariOku(string $tur): array
{
    $v = [];
    $hata = [];
    foreach (TURLER[$tur]['alan'] as $k => $a) {
        [$et, $tip, $zorunlu] = $a;
        $x = girdi($k);
        if ($tip !== 'uzun') {
            $x = trim(preg_replace('/\s+/u', ' ', $x) ?? '');
        }
        if ($x === '') {
            if ($zorunlu) {
                $hata[$k] = "$et boş bırakılamaz.";
            }
            $v[$k] = '';
            continue;
        }
        $sinir = $tip === 'uzun' ? 20000 : 180;
        if (mb_strlen($x) > $sinir) {
            $hata[$k] = "$et en fazla $sinir karakter olabilir.";
        }
        if ($tip === 'tarih' && !tarihGecerli($x)) {
            $hata[$k] = 'Geçerli bir tarih seçin.';
        }
        if ($tip === 'saat' && !preg_match('/^([01]\d|2[0-3]):[0-5]\d$/D', $x)) {
            $hata[$k] = 'Saati 19:00 biçiminde yazın.';
        }
        if ($tip === 'secim' && !isset($a[3][$x])) {
            $hata[$k] = 'Listeden bir seçenek seçin.';
        }
        if ($tip === 'adres' && !preg_match('~^#/[a-z0-9/-]*$~D', $x)) {
            $hata[$k] = 'Adres #/ ile başlamalı. Örnek: #/projeler';
        }
        if ($tip === 'foto' && !fotoGecerli($x)) {
            $hata[$k] = 'Fotoğraf bulunamadı, yeniden seçin.';
        }
        if ($tip === 'pdf' && !pdfGecerli($x)) {
            $hata[$k] = 'Dosya bulunamadı, yeniden yükleyin.';
        }
        if ($tip === 'youtube' && youtubeId($x) === '') {
            $hata[$k] = 'YouTube video adresini yapıştırın. Örnek: https://www.youtube.com/watch?v=...';
        }
        if ($tip === 'renk' && !preg_match('/^#[0-9a-f]{6}$/iD', $x)) {
            $hata[$k] = 'Geçerli bir renk seçin.';
        }
        if ($tip === 'tam') {
            $n = str_replace(['.', ' '], '', $x);
            if (!preg_match('/^\d{1,9}$/D', $n)) {
                $hata[$k] = 'Yalnızca rakam yazın.';
            } else {
                $x = (int) $n;
            }
        }
        if ($tip === 'derece') {
            if (!preg_match('/^-?\d{1,2}$/D', $x)) {
                $hata[$k] = 'Sıcaklığı tam sayı yazın. Örnek: -3';
            } else {
                $x = (int) $x;
            }
        }
        if ($tip === 'sayi') {
            $n = str_replace(',', '.', $x);
            if (!preg_match('/^\d{1,6}(\.\d{1,2})?$/D', $n)) {
                $hata[$k] = 'Geçerli bir tutar yazın. Örnek: 32,50';
            } else {
                $x = (float) $n;
            }
        }
        $v[$k] = $x;
    }
    if ($tur === 'hal' && !$hata && $v['enaz'] > $v['encok']) {
        $hata['encok'] = 'En çok fiyat, en az fiyattan küçük olamaz.';
    }
    if ($tur === 'anket' && !$hata) {
        $n = count(satirlar($v['m']));
        if ($n < 2 || $n > 10) {
            $hata['m'] = 'En az 2, en fazla 10 seçenek yazın.';
        }
    }
    return [$v, $hata];
}

/** Her dolu satır bir madde */
function satirlar(string $m): array
{
    return array_values(array_filter(array_map('trim', explode("\n", $m)), fn ($x) => $x !== ''));
}
