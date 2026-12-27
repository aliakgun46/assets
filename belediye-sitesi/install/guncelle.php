<?php
declare(strict_types=1);
/* Yeni sürüm yüklendikten sonra panele giriş yapıp bu sayfayı açın. */
require __DIR__ . '/../inc/auth.php';
yetki('admin', '../panel/giris.php');

require __DIR__ . '/../inc/guncelleme.php';
if (dbSurum() < SURUM) {
    veritabaniGuncelle();
    guvenlikLog('güncelleme', 'Sürüm ' . SURUM);
}
echo '<!DOCTYPE html><html lang="tr"><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Güncelleme</title><link rel="stylesheet" href="../panel/panel.css"><body class="dis"><main class="kart" style="margin:0"><h1>Güncelleme</h1><p>Veritabanı güncel. Sürüm: ' . dbSurum() . '</p><p><a href="../panel/">Panele dön</a></p></main>';
