<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
yetki('admin');

$alanlar = SITE_ALANLARI + GIZLI_ALANLAR;
$v = ayarlar();
$hata = [];
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    foreach ($alanlar as $k => [$et, $sinir, $zorunlu, $tip]) {
        $x = trim(preg_replace('/\s+/u', ' ', girdi($k)) ?? '');
        if ($tip === 'sayi' || $tip === 'konum') {
            $x = str_replace(',', '.', $x);
        }
        $v[$k] = $x;
        if ($x === '') {
            if ($zorunlu) {
                $hata[$k] = "$et boş bırakılamaz.";
            }
        } elseif (mb_strlen($x) > $sinir) {
            $hata[$k] = "$et en fazla $sinir karakter olabilir.";
        } elseif ($tip === 'eposta' && !filter_var($x, FILTER_VALIDATE_EMAIL)) {
            $hata[$k] = 'Geçerli bir e-posta adresi yazın.';
        } elseif ($tip === 'link' && !(preg_match('~^https?://~i', $x) && filter_var($x, FILTER_VALIDATE_URL))) {
            $hata[$k] = 'Adres https:// ile başlamalı.';
        } elseif ($tip === 'sayi' && !preg_match('/^\d{1,6}(\.\d{1,2})?$/D', $x)) {
            $hata[$k] = 'Geçerli bir tutar yazın. Örnek: 14,50';
        } elseif ($tip === 'konum' && (!preg_match('/^-?\d{1,3}(\.\d{1,7})?$/D', $x) || abs((float) $x) > ($k === 'enlem' ? 90 : 180))) {
            $hata[$k] = 'Geçerli bir konum yazın. Örnek: 38.6748';
        }
    }
    if (($v['enlem'] === '') !== ($v['boylam'] === '')) {
        $hata['boylam'] = 'Enlem ve boylamı birlikte yazın ya da ikisini de boş bırakın.';
    }
    if (!$hata) {
        ayarYaz(array_intersect_key($v, $alanlar));
        guvenlikLog('site bilgileri değişti');
        mesaj('Site bilgileri kaydedildi.');
        yonlendir('ayarlar.php');
    }
}
panelUst('Site Bilgileri', 'ayarlar');
echo '<h1>Site Bilgileri</h1>' . ($hata ? '<p class="hata" role="alert">Kaydedilmedi. İşaretli alanları düzeltin.</p>' : '') . '<form method="post" class="kart form">' . csrfAlani();
$grup = '';
foreach ($alanlar as $k => [$et, $sinir, $zorunlu, $tip, $g, $not]) {
    if ($g !== $grup) {
        echo '<h2>' . e($grup = $g) . '</h2>';
    }
    echo '<div class="alan"><label for="f-' . $k . '">' . e($et) . ($zorunlu ? '' : ' <small>(isteğe bağlı)</small>') . '</label><input id="f-' . $k . '" name="' . $k . '" maxlength="' . $sinir . '"' . ($zorunlu ? ' required' : '') . ' value="' . e($v[$k] ?? '') . '"' . (isset($hata[$k]) ? ' aria-invalid="true"' : '') . '>'
        . ($not !== '' ? '<small>' . e($not) . '</small>' : '') . (isset($hata[$k]) ? '<p class="alan-hata">' . e($hata[$k]) . '</p>' : '') . '</div>';
}
echo '<div class="dugmeler"><button class="ana">Kaydet</button></div></form>';
panelAlt();
