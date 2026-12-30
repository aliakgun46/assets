<?php
declare(strict_types=1);

/** Yüklenen resmi doğrular, GD ile yeniden kaydeder ve yolunu döndürür. Hata varsa RuntimeException. */
function fotoYukle(array $d): string
{
    $hatalar = [UPLOAD_ERR_INI_SIZE => 'Fotoğraf sunucunun izin verdiği boyuttan büyük.', UPLOAD_ERR_PARTIAL => 'Fotoğraf yarım yüklendi, tekrar deneyin.'];
    if (!is_int($d['error']) || $d['error'] !== UPLOAD_ERR_OK || !is_uploaded_file($d['tmp_name'])) {
        throw new RuntimeException($hatalar[is_int($d['error']) ? $d['error'] : 0] ?? 'Fotoğraf yüklenemedi.');
    }
    if ($d['size'] > 8 * 1024 * 1024) {
        throw new RuntimeException('Fotoğraf en fazla 8 MB olabilir.');
    }
    $tip = (new finfo(FILEINFO_MIME_TYPE))->file($d['tmp_name']);
    $uz = strtolower(pathinfo((string) $d['name'], PATHINFO_EXTENSION));
    $izin = ['image/jpeg' => ['jpg', 'jpeg'], 'image/png' => ['png'], 'image/webp' => ['webp']];
    if (!isset($izin[$tip]) || !in_array($uz, $izin[$tip], true)) {
        throw new RuntimeException('Yalnızca JPG, PNG veya WEBP fotoğraf yükleyin.');
    }
    $b = getimagesize($d['tmp_name']);
    if (!$b || $b[0] < 200 || $b[1] < 150) {
        throw new RuntimeException('Fotoğraf çok küçük, en az 200x150 olmalı.');
    }
    if ($b[0] * $b[1] > 30_000_000) {
        throw new RuntimeException('Fotoğrafın çözünürlüğü çok yüksek, küçültüp tekrar deneyin.');
    }
    @ini_set('memory_limit', '256M');
    $r = match ($tip) {
        'image/jpeg' => @imagecreatefromjpeg($d['tmp_name']),
        'image/png' => @imagecreatefrompng($d['tmp_name']),
        'image/webp' => @imagecreatefromwebp($d['tmp_name']),
    };
    if (!$r) {
        throw new RuntimeException('Fotoğraf okunamadı, başka bir dosya deneyin.');
    }
    if ($tip === 'image/jpeg' && function_exists('exif_read_data')) {
        $aci = [3 => 180, 6 => -90, 8 => 90][(@exif_read_data($d['tmp_name']))['Orientation'] ?? 0] ?? 0;
        if ($aci) {
            $r = imagerotate($r, $aci, 0);
        }
    }
    $ad = date('Ymd') . '-' . bin2hex(random_bytes(8)) . '.jpg';
    $w = imagesx($r);
    $h = imagesy($r);
    $o = min(1, 1920 / $w, 1440 / $h);
    $kirp = min($w / 480, $h / 300);
    $tamam = fotoKaydet($r, 0, 0, $w, $h, max(1, (int) round($w * $o)), max(1, (int) round($h * $o)), KOK . "/uploads/$ad")
        && fotoKaydet($r, (int) (($w - 480 * $kirp) / 2), (int) (($h - 300 * $kirp) / 2), (int) (480 * $kirp), (int) (300 * $kirp), 480, 300, KOK . "/uploads/k/$ad");
    if (!$tamam) {
        throw new RuntimeException('Fotoğraf kaydedilemedi. uploads klasörünün yazma iznini kontrol edin.');
    }
    return "uploads/$ad";
}

function pdfYukle(array $d): string
{
    if ($d['error'] === UPLOAD_ERR_INI_SIZE) {
        throw new RuntimeException('Dosya sunucunun izin verdiği boyuttan büyük.');
    }
    if ($d['error'] !== UPLOAD_ERR_OK || !is_uploaded_file($d['tmp_name'])) {
        throw new RuntimeException('Dosya yüklenemedi, tekrar deneyin.');
    }
    if ($d['size'] > 15 * 1024 * 1024) {
        throw new RuntimeException('Dosya en fazla 15 MB olabilir.');
    }
    if (strtolower(pathinfo((string) $d['name'], PATHINFO_EXTENSION)) !== 'pdf' || (new finfo(FILEINFO_MIME_TYPE))->file($d['tmp_name']) !== 'application/pdf') {
        throw new RuntimeException('Yalnızca PDF dosyası yükleyin.');
    }
    if (!is_dir(KOK . '/uploads/belge')) {
        @mkdir(KOK . '/uploads/belge', 0755);
    }
    $y = 'uploads/belge/' . slugYap(pathinfo((string) $d['name'], PATHINFO_FILENAME)) . '-' . bin2hex(random_bytes(6)) . '.pdf';
    if (!@move_uploaded_file($d['tmp_name'], KOK . '/' . $y)) {
        throw new RuntimeException('Dosya kaydedilemedi. uploads klasörünün yazma iznini kontrol edin.');
    }
    return $y;
}

function fotoKaydet(GdImage $r, int $x, int $y, int $w, int $h, int $yw, int $yh, string $yol): bool
{
    $t = imagecreatetruecolor($yw, $yh);
    imagefill($t, 0, 0, imagecolorallocate($t, 255, 255, 255));
    imagecopyresampled($t, $r, 0, 0, $x, $y, $yw, $yh, $w, $h);
    return @imagejpeg($t, $yol, 84);
}

/** Panelde küçük resim adresi */
function kucukFoto(string $y): string
{
    $k = preg_replace('~^(img|uploads)/~', '$1/k/', $y);
    return is_file(KOK . '/' . $k) ? $k : $y;
}

function fotoListesi(): array
{
    $l = [];
    foreach (['uploads', 'img'] as $k) {
        $d = glob(KOK . "/$k/*.{jpg,webp}", GLOB_BRACE) ?: [];
        $k === 'uploads' ? rsort($d) : sort($d);
        foreach (array_slice($d, 0, 120) as $y) {
            $l[] = "$k/" . basename($y);
        }
    }
    return $l;
}
