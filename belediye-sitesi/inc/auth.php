<?php
declare(strict_types=1);

require_once __DIR__ . '/fonksiyonlar.php';
require_once __DIR__ . '/turler.php';

if (!kurulu()) {
    header('Location: ../install/');
    exit;
}

function guvenlikBasliklari(): void
{
    header("Content-Security-Policy: default-src 'self'; img-src 'self' blob: data:; style-src 'self' 'unsafe-inline'; object-src 'none'; base-uri 'none'; form-action 'self'; frame-ancestors 'self'");
    header('X-Content-Type-Options: nosniff');
    header('X-Frame-Options: SAMEORIGIN');
    header('Referrer-Policy: strict-origin-when-cross-origin');
    header('Cache-Control: no-store');
}

function oturumAc(string $ad = 'panel_oturum'): void
{
    ini_set('session.use_strict_mode', '1');
    session_name($ad);
    session_set_cookie_params([
        'lifetime' => 0, 'path' => '/', 'httponly' => true, 'samesite' => 'Lax',
        'secure' => (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off') || ($_SERVER['HTTP_X_FORWARDED_PROTO'] ?? '') === 'https',
    ]);
    session_start();
}

function csrf(): string
{
    return $_SESSION['csrf'] ??= bin2hex(random_bytes(32));
}

function csrfAlani(): string
{
    return '<input type="hidden" name="csrf" value="' . e(csrf()) . '">';
}

function csrfKontrol(): void
{
    if (!hash_equals(csrf(), girdi('csrf'))) {
        // post_max_size aşılınca PHP bütün formu boş getirir
        $buyuk = !$_POST && (int) ($_SERVER['CONTENT_LENGTH'] ?? 0) > 0;
        http_response_code($buyuk ? 413 : 400);
        exit($buyuk ? 'Gönderilen dosya sunucunun sınırından büyük. Geri dönüp daha küçük bir fotoğraf seçin.' : 'Oturum süresi dolmuş. Geri dönüp sayfayı yenileyin ve tekrar deneyin.');
    }
}

function oturumIzi(string $hash): string
{
    return hash('sha256', $hash);
}

/** Her panel sayfasının başında çağrılır. */
/** 'editor' sayfalarına yönetici de girer; 'admin' sayfalarına yalnızca yönetici. */
function yetki(string $rol = 'admin', string $giris = 'giris.php'): array
{
    $u = isset($_SESSION['uid']) ? sorgu('SELECT * FROM kullanici WHERE id=?', [$_SESSION['uid']])->fetch() : null;
    $gecerli = $u && hash_equals(oturumIzi($u['sifre']), $_SESSION['iz'] ?? '') && time() - ($_SESSION['son'] ?? 0) < 7200;
    if (!$gecerli) {
        unset($_SESSION['uid'], $_SESSION['iz'], $_SESSION['kadi']);
        yonlendir($giris);
    }
    if ($u['rol'] !== $rol && $u['rol'] !== 'admin') {
        guvenlikLog('yetki reddi', $_SERVER['SCRIPT_NAME'] ?? '');
        http_response_code(403);
        exit('Bu sayfa için yetkiniz yok.');
    }
    $_SESSION['rol'] = $u['rol'];
    $_SESSION['son'] = time();
    return $u;
}

function mesaj(string $m): void
{
    $_SESSION['mesaj'] = $m;
}

function yonlendir(string $y): never
{
    header('Location: ' . $y);
    exit;
}

function panelUst(string $baslik, string $secili = ''): void
{
    $admin = ($_SESSION['rol'] ?? '') === 'admin';
    $yeniSay = $admin && dbSurum() >= 3 ? (int) sorgu("SELECT COUNT(*) FROM basvuru WHERE durum='yeni'")->fetchColumn() : 0;
    $link = fn (string $k, string $h, string $ad, int $n = 0) => '<a href="' . e($h) . '"' . ($k === $secili ? ' aria-current="page"' : '') . '>' . e($ad) . ($n ? ' <b class="sayi">' . $n . '</b>' : '') . '</a>';
    $gruplar = [];
    foreach (TURLER as $k => $t) {
        $gruplar[$t['grup']][$k] = $t['ad'];
    }
    echo '<!DOCTYPE html><html lang="tr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><meta name="robots" content="noindex"><title>' . e($baslik) . ' - Yönetim Paneli</title><link rel="icon" href="../img/logo.svg"><link rel="stylesheet" href="panel.css?v=' . SURUM . '"></head><body>'
        . '<header><button type="button" id="menu-ac" aria-label="Menü" aria-expanded="false">☰</button><a href="index.php"><img src="../img/logo.svg" alt="">Yönetim Paneli</a><span></span><a class="site" href="../" target="_blank" rel="noopener">Siteyi aç</a><form method="post" action="cikis.php">' . csrfAlani() . '<button>Çıkış</button></form></header><nav id="menu">'
        . $link('index', 'index.php', 'Özet') . ($admin ? $link('basvurular', 'basvurular.php', 'Başvurular', $yeniSay) : '');
    foreach ($gruplar as $g => $l) {
        echo '<details' . (isset($l[$secili]) || ($g === 'Güncel' && !isset(TURLER[$secili])) ? ' open' : '') . '><summary>' . e($g) . '</summary>';
        foreach ($l as $k => $ad) {
            echo $link($k, "icerik.php?tur=$k", $ad);
        }
        echo '</details>';
    }
    echo '<hr>' . ($admin ? $link('ayarlar', 'ayarlar.php', 'Site Bilgileri') . $link('kullanicilar', 'kullanicilar.php', 'Kullanıcılar') . $link('kayitlar', 'kayitlar.php', 'İşlem Kayıtları') : '') . $link('hesap', 'hesap.php', 'Hesabım');
    echo '</nav><main>';
    if (isset($_SESSION['mesaj'])) {
        echo '<p class="mesaj" role="status">' . e($_SESSION['mesaj']) . '</p>';
        unset($_SESSION['mesaj']);
    }
}

function sayfalar(int $toplam, int $adet, int $sayfa, string $adres): string
{
    $son = (int) ceil($toplam / $adet);
    if ($son < 2) {
        return '';
    }
    $h = '<nav class="sayfalar" aria-label="Sayfalar">';
    for ($i = 1; $i <= $son; $i++) {
        if ($i === 1 || $i === $son || abs($i - $sayfa) <= 3) {
            $h .= '<a' . ($i === $sayfa ? ' aria-current="page"' : '') . ' href="' . e($adres . '&s=' . $i) . '">' . $i . '</a>';
        } elseif (abs($i - $sayfa) === 4) {
            $h .= '<span>…</span>';
        }
    }
    return $h . '</nav>';
}

function panelAlt(): void
{
    echo '</main><script src="panel.js?v=' . SURUM . '"></script></body></html>';
}

guvenlikBasliklari();
oturumAc();
