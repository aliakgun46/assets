<?php
declare(strict_types=1);

/* index.html sayfasını veritabanındaki içerikle sunar.
   Şablonu inc/sablon.html dosyasından okur; index.html yalnızca panelsiz ön izlemedir, silinebilir. */
require __DIR__ . '/inc/fonksiyonlar.php';
require __DIR__ . '/inc/turler.php';
require __DIR__ . '/inc/hava.php';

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

$ayar = ayarlar();
$canli = [
    // Yalnızca herkese açık alanlar; gizli ayarlar siteye gönderilmez
    'SITE' => (object) (array_intersect_key($ayar, SITE_ALANLARI) + ['canli' => 1]),
    'HERO' => $al('slider', $sira, fn ($x) => ['img' => [$x['img']], 'kalin' => $x['kalin'], 'ince' => $x['ince'], 'href' => $x['href']]),
    'HABERLER' => $al('haber', $yeni, fn ($x) => ['id' => $x['slug'], 'b' => $x['b'], 't' => tarihYaz($x['tarih']), 'img' => [$x['img']], 'm' => $kes($x['m'])]),
    'DUYURULAR' => $al('duyuru', $yeni, fn ($x) => [$x['slug'], $x['b'], tarihYaz($x['tarih']), $x['m'], $x['dosya'] ?? '']),
    'ETKINLIKLER' => array_map(function ($x) {
        [$g, $a, $y] = explode(' ', tarihYaz($x['tarih']));
        return ['id' => $x['slug'], 'b' => $x['b'], 'y' => $x['yer'], 'g' => str_pad($g, 2, '0', STR_PAD_LEFT), 'a' => $a, 'yil' => $y, 's' => str_replace(':', '.', $x['saat']), 'img' => [$x['img']], 'm' => $x['m']];
    }, array_merge(array_values($gelecek), array_values($gecmis))),
    'PROJELER' => $al('proje', $yeni, fn ($x) => ['id' => $x['slug'], 'b' => $x['b'], 'kat' => $x['kat'], 'd' => $x['durum'], 't' => tarihYaz($x['tarih']), 'img' => [$x['img']], 'm' => $x['m']]),
    'IHALELER' => $al('ihale', $yeni, fn ($x) => [$x['b'], $x['turu'], tarihYaz($x['tarih']), $x['durum']]),
    'HAL' => $al('hal', $sira, fn ($x) => [$x['b'], $x['turu'], $para($x['enaz']), $para($x['encok'])]),
    'ECZANELER' => $al('eczane', $sira, fn ($x) => [$x['b'], $x['adres'], $x['tel']]),
    'VEFAT' => $al('vefat', $yeni, fn ($x) => ['ad' => $x['b'], 't' => tarihYaz($x['tarih']), 'yakin' => $x['yakin'] ?: '-', 'yer' => $x['yer'] ?: '-', 'taziye' => $x['taziye'] ?: '-', 'ada' => $x['ada'] ?? '']),
    'HAYVANLAR' => $al('hayvan', $sira, fn ($x) => [$x['b'], $x['turu'], $x['bilgi'], [$x['img']]]),
];

if (dbSurum() >= 3) {
    $img = fn ($x) => ($x['img'] ?? '') !== '' ? [$x['img']] : null;
    $medya = fn ($x) => [$x['b'], [$x['img']], youtubeId($x['youtube'] ?? '')];
    $sec = fn (array $l, string $k, string $d) => array_values(array_filter($l, fn ($x) => $x[$k] === $d));
    [$galeri, $kisi, $belge] = [kayitlar('galeri', $sira, 300), kayitlar('kisi', $sira, 300), kayitlar('belge', $sira, 300)];
    $kisiler = fn (string $g) => array_map(fn ($x) => [$x['b'], $x['gorev'], $img($x)], $sec($kisi, 'grup', $g));
    $belgeler = fn (string $y) => array_map(fn ($x) => [$x['b'], $x['dosya']], $sec($belge, 'yer', $y));
    $anket = sorgu("SELECT id, veri FROM icerik WHERE tur='anket' AND yayinda=1 ORDER BY sira, id LIMIT 1")->fetch();
    $anketV = $anket ? json_decode($anket['veri'], true) : null;
    $sayfalar = [];
    foreach (kayitlar('sayfa', 'id') as $x) {
        $sayfalar[$x['slug']] = ['img' => $img($x), 'm' => $kes($x['m']), 'l' => satirlar($x['l'])];
    }
    $otomatik = havaSite(havaGetir($ayar));
    $hava = $otomatik ?: havaSite(array_map(fn ($x) => [$x['tarih'], $x['enyuksek'], $x['endusuk'], $x['simge'], $x['b']], kayitlar('hava', 'tarih')));
    $canli['SITE']->havaKaynak = $otomatik ? 'Hava verisi: Open-Meteo.com' : '';
    $canli += [
        'MEDYA' => [
            'canli' => $al('kamera', $sira, $medya), 'video' => $al('video', $sira, $medya),
            'foto' => array_map($medya, $sec($galeri, 'yer', 'foto')), 'baskan' => array_map($medya, $sec($galeri, 'yer', 'baskan')),
        ],
        'KADRO' => ['yardimci' => $kisiler('yardimci'), 'meclis' => $kisiler('meclis'), 'encumen' => $kisiler('encumen'), 'eski' => $kisiler('eski')],
        'KOMISYON' => $al('komisyon', $sira, fn ($x) => [$x['b'], satirlar($x['m'])]),
        'MUDURLUK' => $al('mudurluk', $sira, fn ($x) => ['b' => $x['b'], 'bagli' => (int) $x['bagli'], 'mudur' => $x['mudur'], 'dahili' => $x['dahili'], 'eposta' => $x['eposta'], 'm' => $x['m']]),
        'MUHTARLAR' => $al('mahalle', $sira, fn ($x) => [$x['b'], $x['muhtar'], $x['tel'], $x['toplanma']]),
        'TAHSILAT' => $al('tahsilat', $sira, fn ($x) => [$x['b'], $x['adres'], $x['saat']]),
        'BELGELER' => ['yonetmelik' => $belgeler('yonetmelik'), 'form' => $belgeler('form'), 'plan' => $belgeler('plan')],
        'MECLIS' => $al('meclis', $yeni, fn ($x) => [$x['b'], $x['gundem'], $x['karar']]),
        'YAYINLAR' => $al('yayin', $sira, fn ($x) => [$x['b'], $x['kat'], $x['renk'], $x['dosya'], $img($x)]),
        'SAYFA' => (object) $sayfalar,
        'KESFET' => $al('kesfet', $sira, fn ($x) => [$x['slug'], $x['b'], $x['slogan'], [$x['img']], $x['m']]),
        'MUZELER' => $al('muze', $sira, fn ($x) => [$x['b'], [$x['img']], $x['m'], $x['saat']]),
        'ILCELER' => $al('ilce', $sira, fn ($x) => [$x['b'], $x['nufus']]),
        'KARDES' => $al('kardes', $sira, fn ($x) => [$x['b'], $x['konu'], $x['yil']]),
        'HATLAR' => $al('hat', $sira, fn ($x) => [$x['no'], $x['b'], $x['guzergah'], $x['renk']]),
        'HAVA' => $hava,
        'ANKET' => $anketV ? ['id' => $anket['id'], 'soru' => $anketV['b'], 'sik' => array_map(fn ($x) => [$x, 0], satirlar($anketV['m']))] : null,
    ];
}

header('Content-Type: text/html; charset=utf-8');
header('Cache-Control: no-cache');
header("Content-Security-Policy: default-src 'self'; img-src 'self' data:; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'none'; form-action 'self'; frame-src https://www.youtube-nocookie.com; frame-ancestors 'self'");
header('X-Content-Type-Options: nosniff');
header('Referrer-Policy: strict-origin-when-cross-origin');

$json = json_encode($canli, JSON_HEX_TAG | JSON_HEX_AMP | JSON_HEX_APOS | JSON_HEX_QUOT | JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR);
$ad = e(($canli['SITE']->ad ?? 'Harputova') . ' Belediyesi');
echo strtr((string) file_get_contents(__DIR__ . '/inc/sablon.html'), [
    'Harputova Belediyesi' => $ad,
    '<script src="js/app.js"></script>' => '<script type="application/json" id="canli">' . $json . '</script><script src="js/canli.js"></script><script src="js/app.js"></script>',
]);
