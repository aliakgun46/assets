<?php
declare(strict_types=1);

/* index.html sayfasını veritabanındaki içerikle sunar. */
require __DIR__ . '/inc/fonksiyonlar.php';

if (!kurulu()) {
    header('Location: install/');
    exit;
}

function kayitlar(string $tur, string $sirala, int $sinir = 100): array
{
    // $sirala yalnızca aşağıdaki sabit değerlerden gelir
    $s = sorgu("SELECT slug, tarih, veri FROM icerik WHERE tur=? AND yayinda=1 ORDER BY $sirala LIMIT $sinir", [$tur]);
    return array_map(fn ($r) => json_decode($r['veri'], true, 16, JSON_THROW_ON_ERROR) + ['slug' => $r['slug']], $s->fetchAll());
}

$yeni = 'tarih DESC, id DESC';
$sira = 'sira, id';
$bugun = date('Y-m-d');
$para = fn ($x) => rtrim(rtrim(number_format((float) $x, 2, ',', '.'), '0'), ',');
$kes = fn ($m) => array_values(array_filter(array_map('trim', preg_split('/\n\s*\n/', $m) ?: [])));
$al = fn (string $tur, string $s, callable $f) => array_map($f, kayitlar($tur, $s));

$etkinlik = kayitlar('etkinlik', 'tarih, id', 300);
$gelecek = array_filter($etkinlik, fn ($x) => $x['tarih'] >= $bugun);
$gecmis = array_reverse(array_filter($etkinlik, fn ($x) => $x['tarih'] < $bugun));

$canli = [
    'SITE' => (object) ayarlar(),
    'HERO' => $al('slider', $sira, fn ($x) => ['img' => [$x['img']], 'kalin' => $x['kalin'], 'ince' => $x['ince'], 'href' => $x['href']]),
    'HABERLER' => $al('haber', $yeni, fn ($x) => ['id' => $x['slug'], 'b' => $x['b'], 't' => tarihYaz($x['tarih']), 'img' => [$x['img']], 'm' => $kes($x['m'])]),
    'DUYURULAR' => $al('duyuru', $yeni, fn ($x) => [$x['slug'], $x['b'], tarihYaz($x['tarih']), $x['m']]),
    'ETKINLIKLER' => array_map(function ($x) {
        [$g, $a, $y] = explode(' ', tarihYaz($x['tarih']));
        return ['id' => $x['slug'], 'b' => $x['b'], 'y' => $x['yer'], 'g' => str_pad($g, 2, '0', STR_PAD_LEFT), 'a' => $a, 'yil' => $y, 's' => str_replace(':', '.', $x['saat']), 'img' => [$x['img']], 'm' => $x['m']];
    }, array_merge(array_values($gelecek), array_values($gecmis))),
    'PROJELER' => $al('proje', $yeni, fn ($x) => ['id' => $x['slug'], 'b' => $x['b'], 'kat' => $x['kat'], 'd' => $x['durum'], 't' => tarihYaz($x['tarih']), 'img' => [$x['img']], 'm' => $x['m']]),
    'IHALELER' => $al('ihale', $yeni, fn ($x) => [$x['b'], $x['turu'], tarihYaz($x['tarih']), $x['durum']]),
    'HAL' => $al('hal', $sira, fn ($x) => [$x['b'], $x['turu'], $para($x['enaz']), $para($x['encok'])]),
    'ECZANELER' => $al('eczane', $sira, fn ($x) => [$x['b'], $x['adres'], $x['tel']]),
    'VEFAT' => $al('vefat', $yeni, fn ($x) => ['ad' => $x['b'], 't' => tarihYaz($x['tarih']), 'yakin' => $x['yakin'] ?: '-', 'yer' => $x['yer'] ?: '-', 'taziye' => $x['taziye'] ?: '-']),
    'HAYVANLAR' => $al('hayvan', $sira, fn ($x) => [$x['b'], $x['turu'], $x['bilgi'], [$x['img']]]),
];

header('Content-Type: text/html; charset=utf-8');
header('Cache-Control: no-cache');
header("Content-Security-Policy: default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'none'; form-action 'self'; frame-ancestors 'self'");
header('X-Content-Type-Options: nosniff');
header('Referrer-Policy: strict-origin-when-cross-origin');

$json = json_encode($canli, JSON_HEX_TAG | JSON_HEX_AMP | JSON_HEX_APOS | JSON_HEX_QUOT | JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR);
$ad = e(($canli['SITE']->ad ?? 'Harputova') . ' Belediyesi');
echo strtr((string) file_get_contents(__DIR__ . '/index.html'), [
    'Harputova Belediyesi' => $ad,
    '<script src="js/app.js"></script>' => '<script type="application/json" id="canli">' . $json . '</script><script src="js/canli.js"></script><script src="js/app.js"></script>',
]);
