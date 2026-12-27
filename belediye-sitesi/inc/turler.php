<?php
declare(strict_types=1);

/* Panelde yönetilen içerik türleri. Alan: [etiket, tip, zorunlu, ek]
   tip: metin | uzun | tarih | saat | sayi | secim | foto | adres */
const TURLER = [
    'haber' => ['ad' => 'Haberler', 'tek' => 'Haber', 'link' => 'guncel/haberler/', 'alan' => [
        'b' => ['Başlık', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Haber metni', 'uzun', true, 'Yeni paragraf için bir satır boş bırakın.'],
    ]],
    'duyuru' => ['ad' => 'Duyurular', 'tek' => 'Duyuru', 'link' => 'guncel/duyurular/', 'alan' => [
        'b' => ['Başlık', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'm' => ['Duyuru metni', 'uzun', true],
    ]],
    'etkinlik' => ['ad' => 'Etkinlikler', 'tek' => 'Etkinlik', 'link' => 'guncel/etkinlikler/', 'alan' => [
        'b' => ['Etkinlik adı', 'metin', true],
        'tarih' => ['Tarih', 'tarih', true],
        'saat' => ['Saat', 'saat', true],
        'yer' => ['Yer', 'metin', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Açıklama', 'uzun', true],
    ]],
    'proje' => ['ad' => 'Projeler', 'tek' => 'Proje', 'link' => 'projeler/detay/', 'alan' => [
        'b' => ['Proje adı', 'metin', true],
        'kat' => ['Kategori', 'secim', true, ['ulasim' => 'Ulaşım', 'cevre' => 'Çevre ve Şehircilik', 'teknoloji' => 'Bilim ve Teknoloji', 'turizm' => 'Tarih ve Turizm', 'sosyal' => 'Sosyal Belediyecilik', 'kultur' => 'Kültür ve Sanat']],
        'durum' => ['Durum', 'secim', true, ['devam-eden' => 'Devam Eden', 'planlanan' => 'Planlanan', 'tamamlanan' => 'Tamamlanan']],
        'tarih' => ['Başlama tarihi', 'tarih', true],
        'img' => ['Fotoğraf', 'foto', true],
        'm' => ['Açıklama', 'uzun', true],
    ]],
    'slider' => ['ad' => 'Ana Sayfa Slider', 'tek' => 'Slayt', 'sirali' => true, 'alan' => [
        'kalin' => ['Kalın yazı', 'metin', true],
        'ince' => ['İnce yazı', 'metin', true],
        'href' => ['Butonun açacağı sayfa', 'adres', true, 'Örnek: #/projeler (sitede sayfayı açıp adresin # ile başlayan kısmını kopyalayın)'],
        'img' => ['Fotoğraf', 'foto', true],
    ]],
    'ihale' => ['ad' => 'İhaleler', 'tek' => 'İhale', 'alan' => [
        'b' => ['İhale adı', 'metin', true],
        'turu' => ['Tür', 'secim', true, ['Açık İhale' => 'Açık İhale', 'Doğrudan Temin' => 'Doğrudan Temin']],
        'tarih' => ['İhale tarihi', 'tarih', true],
        'durum' => ['Durum', 'secim', true, ['Açık' => 'Açık', 'Sonuçlandı' => 'Sonuçlandı', 'İptal' => 'İptal']],
    ]],
    'hal' => ['ad' => 'Hal Fiyatları', 'tek' => 'Ürün', 'sirali' => true, 'alan' => [
        'b' => ['Ürün', 'metin', true],
        'turu' => ['Tür', 'secim', true, ['Sebze' => 'Sebze', 'Meyve' => 'Meyve']],
        'enaz' => ['En az (₺/kg)', 'sayi', true],
        'encok' => ['En çok (₺/kg)', 'sayi', true],
    ]],
    'eczane' => ['ad' => 'Nöbetçi Eczaneler', 'tek' => 'Eczane', 'sirali' => true, 'alan' => [
        'b' => ['Eczane adı', 'metin', true],
        'adres' => ['Adres', 'metin', true],
        'tel' => ['Telefon', 'metin', true],
    ]],
    'vefat' => ['ad' => 'Vefat Edenler', 'tek' => 'Vefat', 'alan' => [
        'b' => ['Adı soyadı', 'metin', true],
        'tarih' => ['Vefat tarihi', 'tarih', true],
        'yakin' => ['Cenaze sahibi', 'metin', false],
        'yer' => ['Defin yeri', 'metin', false],
        'taziye' => ['Taziye bilgisi', 'metin', false],
    ]],
    'hayvan' => ['ad' => 'Hayvan Sahiplenme', 'tek' => 'Hayvan', 'sirali' => true, 'alan' => [
        'b' => ['Adı', 'metin', true],
        'turu' => ['Tür', 'secim', true, ['Kedi' => 'Kedi', 'Köpek' => 'Köpek', 'Diğer' => 'Diğer']],
        'bilgi' => ['Cinsiyet ve yaş', 'metin', true],
        'img' => ['Fotoğraf', 'foto', true],
    ]],
];

const SITE_ALANLARI = [
    'ad' => ['Şehir adı', 40], 'tel' => ['Telefon', 30], 'whatsapp' => ['WhatsApp', 30], 'masa' => ['Beyaz Masa hattı', 15],
    'eposta' => ['E-posta', 100], 'kep' => ['KEP adresi', 100], 'adres' => ['Adres', 200],
    'baskan' => ['Başkanın adı soyadı', 80], 'baskanSozu' => ['Ana sayfadaki başkan sözü', 300],
];

/** Yalnızca sitenin kendi resim klasörleri kabul edilir. */
function fotoGecerli(string $y): bool
{
    return preg_match('~^(img|uploads)/[a-z0-9-]+\.jpg$~D', $y) === 1 && is_file(KOK . '/' . $y);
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
    return [$v, $hata];
}
