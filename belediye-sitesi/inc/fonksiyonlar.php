<?php
declare(strict_types=1);

const KOK = __DIR__ . '/..';
const SURUM = 3;

ini_set('display_errors', '0');
ini_set('log_errors', '1');
ini_set('error_log', KOK . '/logs/hata.log');
error_reporting(E_ALL);
date_default_timezone_set('Europe/Istanbul');
mb_internal_encoding('UTF-8');

set_exception_handler(function (Throwable $h): void {
    error_log((string) $h);
    if (!headers_sent()) {
        http_response_code(500);
        header('Content-Type: text/html; charset=utf-8');
    }
    echo '<!DOCTYPE html><html lang="tr"><meta charset="utf-8"><title>Bir sorun oluştu</title><body style="font:18px sans-serif;text-align:center;padding:15vh 20px"><h1>Bir sorun oluştu</h1><p>Kısa süre sonra tekrar deneyin. Ayrıntı logs/hata.log dosyasına yazıldı.</p>';
});

function e(mixed $x): string
{
    return htmlspecialchars((string) $x, ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
}

function kurulu(): bool
{
    return is_file(__DIR__ . '/config.php');
}

function db(?PDO $yeni = null): PDO
{
    static $pdo = null;
    $pdo = $yeni ?? $pdo;
    return $pdo ??= dbBaglan(require __DIR__ . '/config.php');
}

function dbBaglan(array $a): PDO
{
    return new PDO("mysql:host={$a['host']};dbname={$a['ad']};charset=utf8mb4", $a['kullanici'], $a['sifre'], [
        PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
        PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
        PDO::ATTR_EMULATE_PREPARES => false,
    ]);
}

function sorgu(string $sql, array $p = []): PDOStatement
{
    $s = db()->prepare($sql);
    $s->execute($p);
    return $s;
}

/** Formdan gelen tek satır ya da çok satırlı metin; dizi gönderilirse boş sayılır. */
function girdi(string $ad, ?array $kaynak = null): string
{
    $kaynak ??= $_POST;
    $x = $kaynak[$ad] ?? '';
    if (is_string($kaynak[$ad . '__b64'] ?? null)) {
        $x = (string) base64_decode($kaynak[$ad . '__b64'], true);
    }
    if (!is_string($x) || !mb_check_encoding($x, 'UTF-8')) {
        return '';
    }
    $x = str_replace(["\r\n", "\r"], "\n", $x);
    return trim(preg_replace('/[^\P{C}\n\t]/u', '', $x) ?? '');
}

function sifreHatasi(string $s): string
{
    if (mb_strlen($s) < 10) {
        return 'Şifre en az 10 karakter olmalı.';
    }
    return strlen($s) > 72 ? 'Şifre çok uzun, en fazla 72 karakter kullanın.' : '';
}

function ip(): string
{
    return $_SERVER['REMOTE_ADDR'] ?? '';
}

function guvenlikLog(string $olay, string $detay = '', ?string $kadi = null): void
{
    sorgu('INSERT INTO guvenlik_log (kadi, ip, olay, detay) VALUES (?,?,?,?)', [
        mb_substr($kadi ?? ($_SESSION['kadi'] ?? ''), 0, 60), ip(), $olay, mb_substr($detay, 0, 255),
    ]);
}

/** Veritabanının sürümü; dosyalar yeni, veritabanı eski olabilir. */
function dbSurum(): int
{
    return (int) sorgu('SELECT MAX(no) FROM surum')->fetchColumn();
}

/** Anahtarlı özet: veritabanında IP adresi yerine bu tutulur. */
function ozet(string $x): string
{
    $k = sorgu("SELECT deger FROM ayar WHERE anahtar='gizli_anahtar'")->fetchColumn();
    if (!$k) {
        sorgu("INSERT IGNORE INTO ayar (anahtar, deger) VALUES ('gizli_anahtar', ?)", [bin2hex(random_bytes(32))]);
        $k = sorgu("SELECT deger FROM ayar WHERE anahtar='gizli_anahtar'")->fetchColumn();
    }
    return hash_hmac('sha256', $x, (string) $k);
}

/** Son $dakika içinde $en kadar istek yapıldıysa false; değilse isteği sayar. */
function sinirUygun(string $is, string $kim, int $en, int $dakika): bool
{
    $a = ozet($is . '|' . $kim);
    sorgu('DELETE FROM istek WHERE zaman < NOW() - INTERVAL 1 DAY');
    if ((int) sorgu('SELECT COUNT(*) FROM istek WHERE anahtar=? AND zaman > NOW() - INTERVAL ? MINUTE', [$a, $dakika])->fetchColumn() >= $en) {
        return false;
    }
    sorgu('INSERT INTO istek (anahtar) VALUES (?)', [$a]);
    return true;
}

function epostaGonder(string $kime, string $konu, string $metin): bool
{
    if (!filter_var($kime, FILTER_VALIDATE_EMAIL) || !function_exists('mail')) {
        return false;
    }
    $host = parse_url(ayarlar()['url'] ?? '', PHP_URL_HOST);
    $kimden = 'bilgi@' . preg_replace('/^www\./', '', is_string($host) && $host !== '' ? $host : 'localhost');
    $ok = @mail($kime, mb_encode_mimeheader($konu, 'UTF-8', 'B'), chunk_split(base64_encode($metin)), "From: $kimden\r\nMIME-Version: 1.0\r\nContent-Type: text/plain; charset=UTF-8\r\nContent-Transfer-Encoding: base64");
    if (!$ok) {
        error_log('E-posta gönderilemedi: ' . $konu);
    }
    return $ok;
}

function slugYap(string $x): string
{
    $x = strtr($x, ['ç' => 'c', 'Ç' => 'c', 'ğ' => 'g', 'Ğ' => 'g', 'ı' => 'i', 'I' => 'i', 'İ' => 'i', 'ö' => 'o', 'Ö' => 'o', 'ş' => 's', 'Ş' => 's', 'ü' => 'u', 'Ü' => 'u', 'â' => 'a', 'î' => 'i', 'û' => 'u']);
    $x = trim(preg_replace('/[^a-z0-9]+/', '-', strtolower($x)) ?? '', '-');
    return trim(substr($x, 0, 100), '-') ?: 'kayit';
}

function bosSlug(string $tur, string $baslik): string
{
    $taban = slugYap($baslik);
    $slug = $taban;
    for ($n = 2; sorgu('SELECT 1 FROM icerik WHERE tur=? AND slug=?', [$tur, $slug])->fetchColumn(); $n++) {
        $slug = "$taban-$n";
    }
    return $slug;
}

function tarihGecerli(string $t): bool
{
    $d = DateTime::createFromFormat('!Y-m-d', $t);
    return $d && $d->format('Y-m-d') === $t && $t >= '1900-01-01' && $t <= '2100-12-31';
}

const AYLAR = ['Ocak', 'Şubat', 'Mart', 'Nisan', 'Mayıs', 'Haziran', 'Temmuz', 'Ağustos', 'Eylül', 'Ekim', 'Kasım', 'Aralık'];

function tarihYaz(?string $t): string
{
    if (!$t) {
        return '';
    }
    [$y, $a, $g] = array_map('intval', explode('-', $t));
    return $g . ' ' . AYLAR[$a - 1] . ' ' . $y;
}

function ayarlar(): array
{
    return sorgu('SELECT anahtar, deger FROM ayar')->fetchAll(PDO::FETCH_KEY_PAIR) + AYAR_VARSAYILAN;
}

function ayarYaz(array $a): void
{
    foreach ($a as $k => $v) {
        sorgu('INSERT INTO ayar (anahtar, deger) VALUES (?,?) ON DUPLICATE KEY UPDATE deger=VALUES(deger)', [$k, $v]);
    }
}

/** Kaydı ekler; $v içinde türün alanları bulunur. */
function icerikEkle(string $tur, array $v, int $yayinda = 1, int $sira = 0, ?string $slug = null): int
{
    $b = $v['b'] ?? trim(($v['kalin'] ?? '') . ' ' . ($v['ince'] ?? ''));
    sorgu('INSERT INTO icerik (tur, slug, baslik, tarih, sira, yayinda, veri) VALUES (?,?,?,?,?,?,?)', [
        $tur, $slug ?? bosSlug($tur, $b), $b, $v['tarih'] ?? null, $sira, $yayinda, json_encode($v, JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR),
    ]);
    return (int) db()->lastInsertId();
}
