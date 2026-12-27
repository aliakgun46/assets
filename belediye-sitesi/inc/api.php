<?php
declare(strict_types=1);

/* Sitedeki formların ortak başlangıcı: yalnızca kendi sitemizden, JSON ile POST. */
require_once __DIR__ . '/fonksiyonlar.php';
require_once __DIR__ . '/turler.php';

header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');
header('X-Content-Type-Options: nosniff');
set_exception_handler(function (Throwable $h): void {
    error_log((string) $h);
    yanit(['hata' => 'Şu anda işlem yapılamıyor, lütfen daha sonra tekrar deneyin.'], 500);
});

function yanit(array $v, int $kod = 200): never
{
    http_response_code($kod);
    exit(json_encode($v, JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE));
}

function apiGirdi(): array
{
    if (($_SERVER['REQUEST_METHOD'] ?? '') !== 'POST') {
        yanit(['hata' => 'Geçersiz istek.'], 405);
    }
    $kaynak = $_SERVER['HTTP_ORIGIN'] ?? '';
    $ayni = $kaynak === '' || parse_url($kaynak, PHP_URL_HOST) === parse_url('http://' . ($_SERVER['HTTP_HOST'] ?? ''), PHP_URL_HOST);
    if (!$ayni || !str_starts_with($_SERVER['CONTENT_TYPE'] ?? '', 'application/json')) {
        yanit(['hata' => 'Geçersiz istek.'], 403);
    }
    if (!kurulu() || dbSurum() < 3) {
        yanit(['hata' => 'Bu hizmet henüz açılmadı.'], 503);
    }
    $v = json_decode((string) file_get_contents('php://input', false, null, 0, 60000), true, 4);
    if (!is_array($v)) {
        yanit(['hata' => 'Geçersiz istek.'], 400);
    }
    return $v;
}
