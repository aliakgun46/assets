<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';

if (isset($_SESSION['uid'])) {
    yonlendir('index.php'); // oturum geçersizse yetki() temizleyip buraya döndürür
}

$hata = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    $kadi = mb_substr(girdi('kadi'), 0, 60);
    $sifre = is_string($_POST['sifre'] ?? null) ? $_POST['sifre'] : '';
    sorgu('DELETE FROM giris_deneme WHERE zaman < NOW() - INTERVAL 1 DAY');
    $ipSayi = (int) sorgu('SELECT COUNT(*) FROM giris_deneme WHERE ip=? AND zaman > NOW() - INTERVAL 15 MINUTE', [ip()])->fetchColumn();
    $kadiSayi = (int) sorgu('SELECT COUNT(*) FROM giris_deneme WHERE kadi=? AND zaman > NOW() - INTERVAL 15 MINUTE', [$kadi])->fetchColumn();
    if ($ipSayi >= 5 || $kadiSayi >= 20) {
        http_response_code(429);
        $hata = 'Çok fazla hatalı deneme yapıldı. 15 dakika sonra tekrar deneyin.';
    } else {
        $u = sorgu('SELECT * FROM kullanici WHERE kadi=?', [$kadi])->fetch();
        // Kullanıcı yoksa da aynı süre harcansın diye geçici bir özetle karşılaştırılır
        $dogru = password_verify($sifre, $u ? $u['sifre'] : password_hash('yok', PASSWORD_DEFAULT));
        if ($u && $dogru) {
            session_regenerate_id(true);
            $_SESSION = ['uid' => $u['id'], 'kadi' => $u['kadi'], 'iz' => oturumIzi($u['sifre']), 'son' => time()];
            sorgu('DELETE FROM giris_deneme WHERE ip=? AND kadi=?', [ip(), $kadi]);
            guvenlikLog('giriş yapıldı');
            yonlendir('index.php');
        }
        sorgu('INSERT INTO giris_deneme (ip, kadi) VALUES (?,?)', [ip(), $kadi]);
        guvenlikLog('hatalı giriş', '', $kadi);
        $hata = 'Kullanıcı adı veya şifre hatalı.';
    }
}
?>
<!DOCTYPE html>
<html lang="tr">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="robots" content="noindex">
<title>Yönetim Paneli Girişi</title>
<link rel="icon" href="../img/logo.svg"><link rel="stylesheet" href="panel.css?v=<?= SURUM ?>">
</head>
<body class="dis">
<form method="post" class="kart dar">
  <img src="../img/logo.svg" alt="" width="64" height="64">
  <h1>Yönetim Paneli</h1>
  <?php if ($hata): ?><p class="hata" role="alert"><?= e($hata) ?></p><?php endif ?>
  <?php if (isset($_SESSION['giris_bilgi'])): ?><p class="mesaj" role="status"><?= e($_SESSION['giris_bilgi']) ?></p><?php unset($_SESSION['giris_bilgi']); endif ?>
  <?= csrfAlani() ?>
  <label for="kadi">Kullanıcı adı</label><input id="kadi" name="kadi" maxlength="60" autocomplete="username" required autofocus>
  <label for="sifre">Şifre</label><input id="sifre" name="sifre" type="password" autocomplete="current-password" required>
  <button class="ana">Giriş yap</button>
  <a href="sifre.php">Şifremi unuttum</a> · <a href="../">Siteye dön</a>
</form>
</body>
</html>
