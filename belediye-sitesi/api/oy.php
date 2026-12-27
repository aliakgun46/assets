<?php
declare(strict_types=1);
require __DIR__ . '/../inc/api.php';

$g = apiGirdi();
$id = girdi('anket', $g);
$a = ctype_digit($id) ? sorgu("SELECT id, veri FROM icerik WHERE id=? AND tur='anket' AND yayinda=1", [(int) $id])->fetch() : false;
if (!$a) {
    yanit(['hata' => 'Bu anket kapandı.'], 404);
}
$sec = satirlar(json_decode($a['veri'], true)['m']);
$s = girdi('s', $g);
if (!ctype_digit($s) || !isset($sec[(int) $s])) {
    yanit(['hata' => 'Bir seçenek seçin.'], 422);
}
$cerez = 'anket_' . $a['id'];
$uyari = '';
if (isset($_COOKIE[$cerez])) {
    $uyari = 'Bu ankete daha önce oy verdiniz.';
} elseif (!sinirUygun('oy' . $a['id'], ip(), 10, 1440)) { // aynı ağdan (ev, okul, mobil hat) birkaç kişi oy verebilsin
    $uyari = 'Bu bağlantıdan çok fazla oy verildi, oyunuz sayılmadı.';
} else {
    sorgu('INSERT INTO anket_oy (anket_id, secenek) VALUES (?,?)', [$a['id'], (int) $s]);
    setcookie($cerez, '1', ['expires' => time() + 31536000, 'path' => '/', 'httponly' => true, 'samesite' => 'Lax']);
}
$oy = sorgu('SELECT secenek, COUNT(*) FROM anket_oy WHERE anket_id=? GROUP BY secenek', [$a['id']])->fetchAll(PDO::FETCH_KEY_PAIR);
yanit(['uyari' => $uyari, 'toplam' => array_sum($oy), 'sonuc' => array_map(fn ($x, $i) => [$x, (int) ($oy[$i] ?? 0)], $sec, array_keys($sec))]);
