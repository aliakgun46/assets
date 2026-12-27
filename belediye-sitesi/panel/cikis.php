<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
yetki('admin');

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    guvenlikLog('çıkış yapıldı');
    $_SESSION = [];
    session_regenerate_id(true);
}
yonlendir('giris.php');
