<?php
declare(strict_types=1);
require __DIR__ . '/../inc/api.php';

$g = apiGirdi();
if (!sinirUygun('takip', ip(), 15, 15)) {
    yanit(['hata' => 'Çok fazla sorgu yapıldı. 15 dakika sonra tekrar deneyin.'], 429);
}
$r = sorgu('SELECT no, kod, durum, cevap, zaman FROM basvuru WHERE no=?', [girdi('no', $g)])->fetch();
if (!$r || !hash_equals($r['kod'], strtoupper(girdi('kod', $g)))) {
    yanit(['hata' => 'Başvuru bulunamadı. Numarayı ve takip kodunu kontrol edin.'], 404);
}
yanit(['no' => $r['no'], 'tarih' => tarihYaz(substr($r['zaman'], 0, 10)), 'durum' => BASVURU_DURUMLARI[$r['durum']] ?? $r['durum'], 'cevap' => $r['cevap'] ?? '']);
