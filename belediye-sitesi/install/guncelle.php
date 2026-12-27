<?php
declare(strict_types=1);
/* Yeni sürüm yüklendikten sonra panele giriş yapıp bu sayfayı açın. */
require __DIR__ . '/../inc/auth.php';
yetki('admin', '../panel/giris.php');

/* sürüm no => çalışacak SQL cümleleri */
$adimlar = [];

$simdi = (int) sorgu('SELECT MAX(no) FROM surum')->fetchColumn();
$bekleyen = array_filter($adimlar, fn (int $no) => $no > $simdi, ARRAY_FILTER_USE_KEY);
ksort($bekleyen);
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    foreach ($bekleyen as $no => $sqller) {
        foreach ($sqller as $s) {
            db()->exec($s);
        }
        sorgu('INSERT INTO surum (no) VALUES (?)', [$no]);
        guvenlikLog('güncelleme', "Sürüm $no");
    }
    yonlendir('guncelle.php');
}
echo '<!DOCTYPE html><html lang="tr"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Güncelleme</title><link rel="stylesheet" href="../panel/panel.css"><body class="dis"><main class="kart" style="margin:0"><h1>Güncelleme</h1><p>Veritabanı sürümü: ' . $simdi . '</p>'
    . ($bekleyen ? '<form method="post">' . csrfAlani() . '<button class="ana">' . count($bekleyen) . ' güncellemeyi uygula</button></form>' : '<p>Veritabanı güncel, yapılacak bir şey yok.</p>') . '<p><a href="../panel/">Panele dön</a></p></main>';
