<?php
declare(strict_types=1);
/* Şifremi unuttum: e-postayla 30 dakika geçerli, tek kullanımlık bağlantı */
require __DIR__ . '/../inc/auth.php';
if (dbSurum() < 3) {
    yonlendir('giris.php');
}
$jeton = girdi('jeton', $_SERVER['REQUEST_METHOD'] === 'POST' ? $_POST : $_GET);
$hata = $bilgi = '';
$u = preg_match('/^[0-9a-f]{64}$/D', $jeton) ? sorgu('SELECT * FROM kullanici WHERE sifirlama=? AND sifirlama_son > NOW()', [hash('sha256', $jeton)])->fetch() : false;
if ($jeton !== '' && !$u) {
    $hata = 'Bağlantının süresi dolmuş veya daha önce kullanılmış. Yeni bir bağlantı isteyin.';
}
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    if ($u) {
        $s = is_string($_POST['sifre'] ?? null) ? $_POST['sifre'] : '';
        if (!($hata = sifreHatasi($s)) && $s !== ($_POST['sifre2'] ?? '')) {
            $hata = 'Şifreler birbirini tutmuyor.';
        }
        if (!$hata) {
            sorgu('UPDATE kullanici SET sifre=?, sifirlama=NULL, sifirlama_son=NULL WHERE id=?', [password_hash($s, PASSWORD_DEFAULT), $u['id']]);
            guvenlikLog('şifre sıfırlandı', '', $u['kadi']);
            $_SESSION['giris_bilgi'] = 'Şifreniz değişti, yeni şifrenizle girin.';
            yonlendir('giris.php');
        }
    } elseif ($jeton === '') {
        $ep = girdi('eposta');
        $url = rtrim(ayarlar()['url'] ?? '', '/');
        if (!sinirUygun('sifre', ip(), 3, 60)) {
            $hata = 'Çok fazla istek yapıldı. Bir saat sonra tekrar deneyin.';
        } else {
            $k = $ep !== '' && $url !== '' ? sorgu('SELECT * FROM kullanici WHERE eposta=? LIMIT 1', [$ep])->fetch() : false;
            if ($k) {
                $j = bin2hex(random_bytes(32));
                sorgu('UPDATE kullanici SET sifirlama=?, sifirlama_son=NOW() + INTERVAL 30 MINUTE WHERE id=?', [hash('sha256', $j), $k['id']]);
                epostaGonder($k['eposta'], 'Yönetim paneli şifre sıfırlama', "Merhaba {$k['kadi']},\n\nYeni şifre belirlemek için 30 dakika içinde bu bağlantıyı açın:\n$url/panel/sifre.php?jeton=$j\n\nBu isteği siz yapmadıysanız bu e-postayı silin, şifreniz değişmez.");
                guvenlikLog('şifre sıfırlama istendi', '', $k['kadi']);
            }
            // Adresin kayıtlı olup olmadığı söylenmez
            $bilgi = 'Bu adres kayıtlıysa sıfırlama bağlantısı gönderildi. Gelen kutunuzu ve istenmeyen klasörünü kontrol edin.';
        }
    }
}
?>
<!DOCTYPE html>
<html lang="tr">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="robots" content="noindex"><meta name="referrer" content="no-referrer">
<title>Şifre Sıfırlama</title>
<link rel="icon" href="../img/logo.svg"><link rel="stylesheet" href="panel.css?v=<?= SURUM ?>">
</head>
<body class="dis">
<form method="post" class="kart dar" action="sifre.php">
  <img src="../img/logo.svg" alt="" width="64" height="64">
  <h1><?= $u ? 'Yeni şifre' : 'Şifremi unuttum' ?></h1>
  <?php if ($hata): ?><p class="hata" role="alert"><?= e($hata) ?></p><?php endif ?>
  <?php if ($bilgi): ?><p class="mesaj" role="status"><?= e($bilgi) ?></p><?php endif ?>
  <?= csrfAlani() ?>
  <?php if ($u): ?>
  <input type="hidden" name="jeton" value="<?= e($jeton) ?>">
  <label for="s">Yeni şifre (en az 10 karakter)</label><input id="s" name="sifre" type="password" autocomplete="new-password" required autofocus>
  <label for="s2">Yeni şifre (tekrar)</label><input id="s2" name="sifre2" type="password" autocomplete="new-password" required>
  <button class="ana">Şifreyi değiştir</button>
  <?php elseif (!$bilgi): ?>
  <label for="ep">Hesabınıza kayıtlı e-posta</label><input id="ep" name="eposta" type="email" autocomplete="email" required autofocus>
  <button class="ana">Bağlantı gönder</button>
  <?php endif ?>
  <a href="giris.php">Girişe dön</a>
</form>
</body>
</html>
