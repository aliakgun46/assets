<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
yetki('admin');

$v = ayarlar();
$hata = [];
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    foreach (SITE_ALANLARI as $k => [$et, $sinir]) {
        $v[$k] = trim(preg_replace('/\s+/u', ' ', girdi($k)) ?? '');
        if ($v[$k] === '') {
            $hata[$k] = "$et boş bırakılamaz.";
        } elseif (mb_strlen($v[$k]) > $sinir) {
            $hata[$k] = "$et en fazla $sinir karakter olabilir.";
        }
    }
    if (!isset($hata['eposta']) && !filter_var($v['eposta'], FILTER_VALIDATE_EMAIL)) {
        $hata['eposta'] = 'Geçerli bir e-posta adresi yazın.';
    }
    if (!$hata) {
        ayarYaz(array_intersect_key($v, SITE_ALANLARI));
        guvenlikLog('site bilgileri değişti');
        mesaj('Site bilgileri kaydedildi.');
        yonlendir('ayarlar.php');
    }
}
panelUst('Site Bilgileri', 'ayarlar');
echo '<h1>Site Bilgileri</h1>' . ($hata ? '<p class="hata" role="alert">Kaydedilmedi. İşaretli alanları düzeltin.</p>' : '') . '<form method="post" class="kart form">' . csrfAlani();
foreach (SITE_ALANLARI as $k => [$et, $sinir]) {
    echo '<div class="alan"><label for="f-' . $k . '">' . e($et) . '</label><input id="f-' . $k . '" name="' . $k . '" maxlength="' . $sinir . '" required value="' . e($v[$k] ?? '') . '"' . (isset($hata[$k]) ? ' aria-invalid="true"' : '') . '>'
        . ($k === 'ad' ? '<small>Yalnızca şehir adını yazın, “Belediyesi” kendiliğinden eklenir.</small>' : '')
        . (isset($hata[$k]) ? '<p class="alan-hata">' . e($hata[$k]) . '</p>' : '') . '</div>';
}
echo '<div class="dugmeler"><button class="ana">Kaydet</button></div></form>';
panelAlt();
