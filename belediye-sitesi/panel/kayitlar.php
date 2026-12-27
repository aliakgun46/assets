<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
yetki('admin');

panelUst('İşlem Kayıtları', 'kayitlar');
echo '<h1>İşlem Kayıtları</h1><p>Son 200 işlem. Tanımadığınız bir giriş görürseniz şifrenizi hemen değiştirin.</p><div class="tablo"><table><thead><tr><th>Zaman</th><th>Kullanıcı</th><th>İşlem</th><th>Ayrıntı</th><th>IP</th></tr></thead><tbody>';
foreach (sorgu('SELECT * FROM guvenlik_log ORDER BY id DESC LIMIT 200') as $r) {
    echo '<tr><td>' . e(date('d.m.Y H:i', strtotime($r['zaman']))) . '</td><td>' . e($r['kadi']) . '</td><td>' . e($r['olay']) . '</td><td>' . e($r['detay']) . '</td><td>' . e($r['ip']) . '</td></tr>';
}
echo '</tbody></table></div>';
panelAlt();
