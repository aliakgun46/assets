<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
$u = yetki('admin');

$hata = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    $al = fn (string $k) => is_string($_POST[$k] ?? null) ? $_POST[$k] : '';
    $yeni = $al('yeni');
    $deneme = (int) sorgu('SELECT COUNT(*) FROM giris_deneme WHERE ip=? AND zaman > NOW() - INTERVAL 15 MINUTE', [ip()])->fetchColumn();
    if ($deneme >= 5) {
        $hata = 'Çok fazla hatalı deneme yapıldı. 15 dakika sonra tekrar deneyin.';
    } elseif (!password_verify($al('eski'), $u['sifre'])) {
        sorgu('INSERT INTO giris_deneme (ip, kadi) VALUES (?,?)', [ip(), $u['kadi']]);
        guvenlikLog('şifre değişikliğinde hatalı şifre');
        $hata = 'Şu anki şifreniz hatalı.';
    } elseif ($h = sifreHatasi($yeni)) {
        $hata = $h;
    } elseif ($yeni !== $al('yeni2')) {
        $hata = 'Yeni şifreler birbirini tutmuyor.';
    } else {
        $ozet = password_hash($yeni, PASSWORD_DEFAULT);
        sorgu('UPDATE kullanici SET sifre=? WHERE id=?', [$ozet, $u['id']]);
        session_regenerate_id(true);
        $_SESSION['iz'] = oturumIzi($ozet); // diğer cihazlardaki oturumlar kapanır
        guvenlikLog('şifre değişti');
        mesaj('Şifreniz değişti. Diğer cihazlardaki oturumlar kapatıldı.');
        yonlendir('hesap.php');
    }
}
panelUst('Şifre Değiştir', 'hesap');
echo '<h1>Şifre Değiştir</h1>' . ($hata ? '<p class="hata" role="alert">' . e($hata) . '</p>' : '') . '<form method="post" class="kart form">' . csrfAlani() . '<input type="hidden" name="kadi" autocomplete="username" value="' . e($u['kadi']) . '">';
foreach (['eski' => ['Şu anki şifre', 'current-password'], 'yeni' => ['Yeni şifre', 'new-password'], 'yeni2' => ['Yeni şifre (tekrar)', 'new-password']] as $k => [$et, $oto]) {
    echo '<div class="alan"><label for="f-' . $k . '">' . $et . '</label><input type="password" id="f-' . $k . '" name="' . $k . '" autocomplete="' . $oto . '" required>' . ($k === 'yeni' ? '<small>En az 10 karakter.</small>' : '') . '</div>';
}
echo '<div class="dugmeler"><button class="ana">Şifreyi değiştir</button></div></form>';
panelAlt();
