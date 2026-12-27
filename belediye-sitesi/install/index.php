<?php
declare(strict_types=1);
require __DIR__ . '/../inc/fonksiyonlar.php';
require __DIR__ . '/../inc/turler.php';

header("Content-Security-Policy: default-src 'self'; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'none'; form-action 'self'; frame-ancestors 'none'");
header('X-Content-Type-Options: nosniff');
header('Cache-Control: no-store');
session_name('kurulum_oturum');
session_start(['cookie_httponly' => true, 'cookie_samesite' => 'Strict', 'use_strict_mode' => true]);
$_SESSION['csrf'] ??= bin2hex(random_bytes(32));

$bitti = !empty($_SESSION['bitti']);
if (!$bitti && (is_file(__DIR__ . '/install.lock') || kurulu())) {
    http_response_code(403);
    exit('Kurulum daha önce tamamlandı. install klasörünü silebilirsiniz.');
}

$gerekler = [
    'PHP 8.1 veya üzeri (sizde ' . PHP_VERSION . ')' => PHP_VERSION_ID >= 80100,
    'pdo_mysql eklentisi' => extension_loaded('pdo_mysql'),
    'mbstring eklentisi' => extension_loaded('mbstring'),
    'gd eklentisi (JPG, PNG, WEBP)' => function_exists('imagecreatefromjpeg') && function_exists('imagecreatefrompng') && function_exists('imagecreatefromwebp'),
    'fileinfo eklentisi' => class_exists('finfo'),
    'inc klasörüne yazılabiliyor' => is_writable(KOK . '/inc'),
    'uploads klasörüne yazılabiliyor' => is_writable(KOK . '/uploads') && is_writable(KOK . '/uploads/k'),
    'logs klasörüne yazılabiliyor' => is_writable(KOK . '/logs'),
];
$uygun = !in_array(false, $gerekler, true);

$v = ['host' => 'localhost', 'db' => '', 'dbk' => '', 'ad' => 'Harputova', 'kadi' => '', 'ornek' => '1'];
$hata = '';

if (!$bitti && $uygun && $_SERVER['REQUEST_METHOD'] === 'POST') {
    foreach ($v as $k => $_) {
        $v[$k] = girdi($k);
    }
    $al = fn (string $k) => is_string($_POST[$k] ?? null) ? $_POST[$k] : '';
    try {
        if (!hash_equals($_SESSION['csrf'], girdi('csrf'))) {
            throw new RuntimeException('Sayfanın süresi dolmuş, tekrar gönderin.');
        }
        if (!preg_match('/^[A-Za-z0-9._-]{1,100}$/D', $v['host']) || !preg_match('/^[A-Za-z0-9_$-]{1,64}$/D', $v['db'])) {
            throw new RuntimeException('Veritabanı sunucusu veya adı geçersiz karakter içeriyor.');
        }
        if ($v['ad'] === '' || mb_strlen($v['ad']) > 40) {
            throw new RuntimeException('Şehir adını yazın (en fazla 40 karakter).');
        }
        if (!preg_match('/^[A-Za-z0-9._-]{3,60}$/D', $v['kadi'])) {
            throw new RuntimeException('Yönetici adı en az 3 karakter olmalı; harf, rakam, nokta ve tire kullanılabilir (Türkçe harf olmadan).');
        }
        if ($h = sifreHatasi($al('sifre'))) {
            throw new RuntimeException($h);
        }
        if ($al('sifre') !== $al('sifre2')) {
            throw new RuntimeException('Yönetici şifreleri birbirini tutmuyor.');
        }

        $ayar = ['host' => $v['host'], 'ad' => $v['db'], 'kullanici' => $v['dbk'], 'sifre' => $al('dbs')];
        try {
            $pdo = dbBaglan($ayar);
        } catch (PDOException $h) {
            throw new RuntimeException('Veritabanına bağlanılamadı. Adı, kullanıcıyı ve şifreyi kontrol edin; cPanel’de kullanıcının veritabanına “Tüm yetkiler” ile eklendiğinden emin olun. (Kod: ' . $h->getCode() . ')');
        }
        db($pdo);

        foreach (preg_split('/;\s*(\n|$)/', (string) file_get_contents(KOK . '/sql/kurulum.sql')) ?: [] as $s) {
            if (trim($s) !== '') {
                try {
                    $pdo->exec($s);
                } catch (PDOException $h) {
                    throw new RuntimeException('Tablo oluşturulamadı: ' . $h->getMessage());
                }
            }
        }
        if (sorgu('SELECT COUNT(*) FROM kullanici')->fetchColumn()) {
            throw new RuntimeException('Bu veritabanında zaten bir kurulum var. Boş bir veritabanı kullanın.');
        }

        $pdo->beginTransaction();
        try {
            sorgu('INSERT INTO kullanici (kadi, sifre) VALUES (?,?)', [$v['kadi'], password_hash($al('sifre'), PASSWORD_DEFAULT)]);
            ayarYaz([
                'ad' => $v['ad'], 'tel' => '0000 000 00 00', 'whatsapp' => '0000 000 00 01', 'masa' => '153',
                'eposta' => 'bilgi@belediye.example', 'kep' => 'belediye@kep.example',
                'adres' => 'Merkez Mah. Çınar Caddesi No: 1, ' . $v['ad'], 'baskan' => 'Deniz ÖRNEKOĞLU',
                'baskanSozu' => 'Bu şehrin her sokağında emeğimiz, her çocuğunun gülüşünde sorumluluğumuz var.',
            ]);
            $ornek = json_decode((string) file_get_contents(KOK . '/sql/ornek-icerik.json'), true, 16, JSON_THROW_ON_ERROR);
            array_walk_recursive($ornek, function (&$x) use ($v): void {
                $x = is_string($x) ? str_replace('Harputova', $v['ad'], $x) : $x;
            });
            foreach ($ornek as $tur => $liste) {
                if ($v['ornek'] !== '1' && $tur !== 'slider') {
                    continue; // slaytlar her durumda gelir, ana sayfa boş açılmasın
                }
                $n = count($liste);
                foreach ($liste as $i => $x) {
                    $slug = $x['slug'] ?? null;
                    unset($x['slug']);
                    // Tarihi aynı olanlar listedeki sırayla görünsün diye sondan başa eklenir
                    if (empty(TURLER[$tur]['sirali'])) {
                        $x = $liste[$n - 1 - $i];
                        $slug = $x['slug'] ?? null;
                        unset($x['slug']);
                    }
                    icerikEkle($tur, $x, 1, empty(TURLER[$tur]['sirali']) ? 0 : $i, $slug);
                }
            }
            $pdo->commit();
        } catch (Throwable $h) {
            $pdo->rollBack();
            throw $h;
        }

        $yazildi = file_put_contents(KOK . '/inc/config.php', "<?php\nreturn " . var_export($ayar, true) . ";\n", LOCK_EX);
        if (!$yazildi) {
            sorgu('DELETE FROM kullanici'); // aynı veritabanıyla yeniden denenebilsin
            sorgu('DELETE FROM icerik');
            throw new RuntimeException('inc/config.php yazılamadı. inc klasörünün yazma iznini kontrol edin.');
        }
        @chmod(KOK . '/inc/config.php', 0640);
        file_put_contents(__DIR__ . '/install.lock', date('c'));
        session_regenerate_id(true);
        $_SESSION['bitti'] = true;
        header('Location: ./');
        exit;
    } catch (RuntimeException $h) {
        $hata = $h instanceof PDOException ? 'Veritabanı hatası: ' . $h->getMessage() : $h->getMessage();
    }
}
?>
<!DOCTYPE html>
<html lang="tr">
<head>
<meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="robots" content="noindex">
<title>Kurulum</title><link rel="stylesheet" href="../panel/panel.css">
</head>
<body class="dis">
<main class="kart" style="margin:0">
<?php if ($bitti): unset($_SESSION['bitti']); ?>
  <h1>Kurulum tamamlandı</h1>
  <p>Siteniz hazır. Panele, belirlediğiniz kullanıcı adı ve şifreyle girebilirsiniz.</p>
  <p class="uyari"><b>Son adım:</b> Güvenlik için hostingdeki <b>install</b> klasörünü silin.</p>
  <p class="dugmeler"><a class="ana dugme" href="../panel/">Yönetim paneline git</a><a class="dugme" href="../">Siteyi aç</a></p>
<?php else: ?>
  <h1>Site kurulumu</h1>
  <h2>1. Sunucu kontrolü</h2>
  <ul class="gerek"><?php foreach ($gerekler as $ad => $ok): ?><li<?= $ok ? '' : ' class="yok"' ?>><?= $ok ? '✓' : '✗' ?> <?= e($ad) ?><?= $ok ? '' : ' - eksik' ?></li><?php endforeach ?></ul>
  <?php if (!$uygun): ?>
  <p class="hata">Eksikleri hosting panelinden düzeltip sayfayı yenileyin. Klasör izni 755 olmalı.</p>
  <?php else: ?>
  <?php if ($hata): ?><p class="hata" role="alert"><?= e($hata) ?></p><?php endif ?>
  <form method="post">
    <input type="hidden" name="csrf" value="<?= e($_SESSION['csrf']) ?>">
    <h2>2. Veritabanı</h2>
    <div class="iki">
      <div><label for="db">Veritabanı adı</label><input id="db" name="db" value="<?= e($v['db']) ?>" required></div>
      <div><label for="host">Sunucu</label><input id="host" name="host" value="<?= e($v['host']) ?>" required></div>
      <div><label for="dbk">Veritabanı kullanıcısı</label><input id="dbk" name="dbk" value="<?= e($v['dbk']) ?>" required autocomplete="off"></div>
      <div><label for="dbs">Veritabanı şifresi</label><input id="dbs" name="dbs" type="password" autocomplete="off"></div>
    </div>
    <h2>3. Site ve yönetici</h2>
    <div class="iki">
      <div><label for="ad">Şehir adı</label><input id="ad" name="ad" maxlength="40" value="<?= e($v['ad']) ?>" required></div>
      <div><label for="kadi">Yönetici adı</label><input id="kadi" name="kadi" value="<?= e($v['kadi']) ?>" required autocomplete="username"></div>
      <div><label for="sifre">Yönetici şifresi (en az 10 karakter)</label><input id="sifre" name="sifre" type="password" required autocomplete="new-password"></div>
      <div><label for="sifre2">Şifre (tekrar)</label><input id="sifre2" name="sifre2" type="password" required autocomplete="new-password"></div>
    </div>
    <label class="onay"><input type="checkbox" name="ornek" value="1"<?= $v['ornek'] === '1' ? ' checked' : '' ?>> Örnek haber, duyuru ve projeleri yükle</label>
    <p class="dugmeler"><button class="ana">Kur</button></p>
  </form>
  <?php endif ?>
<?php endif ?>
</main>
</body>
</html>
