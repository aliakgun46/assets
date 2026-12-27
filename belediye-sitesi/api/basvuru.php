<?php
declare(strict_types=1);
require __DIR__ . '/../inc/api.php';

$g = apiGirdi();
$tur = girdi('tur', $g);
if (!isset(BASVURU_TURLERI[$tur])) {
    yanit(['hata' => 'Geçersiz istek.'], 400);
}
if (girdi('web', $g) !== '') { // görünmez alan: yalnızca robotlar doldurur
    yanit(['hata' => 'Başvuru alınamadı.'], 400);
}
$tekSatir = fn (string $k) => trim(preg_replace('/\s+/u', ' ', girdi($k, $g)) ?? '');
$ad = $tekSatir('ad');
$iletisim = $tekSatir('iletisim');
$mesaj = girdi('msj', $g);
$konu = $tekSatir('konu');
if ($tur !== 'puan') {
    if (mb_strlen($ad) < 3 || mb_strlen($ad) > 100) {
        yanit(['hata' => 'Adınızı ve soyadınızı yazın.'], 422);
    }
    $rakam = strlen(preg_replace('/\D/', '', $iletisim) ?? '');
    if (mb_strlen($iletisim) > 100 || (!filter_var($iletisim, FILTER_VALIDATE_EMAIL) && !(preg_match('/^[0-9 +()-]+$/D', $iletisim) && $rakam >= 10 && $rakam <= 13))) {
        yanit(['hata' => 'Geçerli bir telefon numarası veya e-posta adresi yazın.'], 422);
    }
} else {
    $ad = $iletisim = '';
    $p = girdi('puan', $g);
    if (!preg_match('/^[1-5]$/D', $p)) {
        yanit(['hata' => 'Puanınızı seçin.'], 422);
    }
    $konu = $p . ' yıldız';
}
if (mb_strlen($mesaj) < 5 || mb_strlen($mesaj) > 4000) {
    yanit(['hata' => 'Mesajınız 5 ile 4000 karakter arasında olmalı.'], 422);
}
if (girdi('kvkk', $g) !== '1') {
    yanit(['hata' => 'KVKK Aydınlatma Metni’ni okuduğunuzu işaretleyin.'], 422);
}
$mah = $tekSatir('mah');
$konu = mb_substr($konu . ($mah !== '' ? " ($mah Mahallesi)" : ''), 0, 120);

if (!sinirUygun('basvuru', ip(), 5, 60)) {
    yanit(['hata' => 'Kısa sürede çok fazla başvuru yapıldı. Lütfen bir saat sonra tekrar deneyin.'], 429);
}
$harf = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789'; // karışan I, L, O, 0, 1 yok
$kod = '';
for ($i = 0; $i < 8; $i++) {
    $kod .= $harf[random_int(0, strlen($harf) - 1)];
}
db()->beginTransaction();
sorgu('INSERT INTO basvuru (no, kod, tur, ad, iletisim, konu, mesaj) VALUES (?,?,?,?,?,?,?)', ['g-' . bin2hex(random_bytes(8)), $kod, $tur, $ad, $iletisim, $konu, $mesaj]);
$id = (int) db()->lastInsertId();
$no = date('Y') . '-' . str_pad((string) $id, 5, '0', STR_PAD_LEFT);
sorgu('UPDATE basvuru SET no=? WHERE id=?', [$no, $id]);
db()->commit();

$a = ayarlar();
if (($a['bildirim'] ?? '') !== '') {
    // Kişisel veri e-postaya yazılmaz, ayrıntı panelde
    epostaGonder($a['bildirim'], 'Yeni başvuru: ' . $no, BASVURU_TURLERI[$tur] . " bölümünden yeni bir başvuru geldi.\n\nAyrıntılar için panele girin: " . rtrim($a['url'] ?? '', '/') . '/panel/basvurular.php');
}
yanit(['no' => $no, 'kod' => $kod]);
