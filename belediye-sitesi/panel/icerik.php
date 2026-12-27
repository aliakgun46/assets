<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
require __DIR__ . '/../inc/foto.php';
yetki('admin');

$tur = girdi('tur', $_GET);
if (!isset(TURLER[$tur])) {
    yonlendir('index.php');
}
$T = TURLER[$tur];
$sirali = !empty($T['sirali']);
$liste = "icerik.php?tur=$tur";

function kayitBul(string $tur, string $id): array
{
    $r = ctype_digit($id) ? sorgu('SELECT * FROM icerik WHERE id=? AND tur=?', [(int) $id, $tur])->fetch() : false;
    if (!$r) {
        mesaj('Kayıt bulunamadı, silinmiş olabilir.');
        yonlendir("icerik.php?tur=$tur");
    }
    return $r;
}

/** Ana sayfa slaytsız kalmasın. */
function sonSlaytMi(string $tur, array $r): bool
{
    return $tur === 'slider' && $r['yayinda']
        && (int) sorgu("SELECT COUNT(*) FROM icerik WHERE tur='slider' AND yayinda=1")->fetchColumn() <= 1;
}

$hata = [];
$v = [];
$duzenle = girdi('duzenle', $_GET);
$kayit = null;
$yayinda = 1;

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    $islem = girdi('islem');

    if ($islem === 'sil' || $islem === 'yayin') {
        $r = kayitBul($tur, girdi('id'));
        if (sonSlaytMi($tur, $r)) {
            mesaj('Ana sayfada en az bir slayt yayında kalmalı. Önce yeni bir slayt ekleyin.');
        } elseif ($islem === 'sil') {
            sorgu('DELETE FROM icerik WHERE id=? AND tur=?', [$r['id'], $tur]);
            guvenlikLog('silindi', $T['tek'] . ': ' . $r['baslik']);
            mesaj('“' . $r['baslik'] . '” silindi.');
        } else {
            sorgu('UPDATE icerik SET yayinda=? WHERE id=? AND tur=?', [$r['yayinda'] ? 0 : 1, $r['id'], $tur]);
            guvenlikLog($r['yayinda'] ? 'gizlendi' : 'yayınlandı', $T['tek'] . ': ' . $r['baslik']);
            mesaj('“' . $r['baslik'] . '” ' . ($r['yayinda'] ? 'siteden gizlendi.' : 'yayınlandı.'));
        }
        yonlendir($liste);
    }

    if ($sirali && ($islem === 'yukari' || $islem === 'asagi')) {
        $r = kayitBul($tur, girdi('id'));
        db()->beginTransaction();
        try {
            $ids = sorgu('SELECT id FROM icerik WHERE tur=? ORDER BY sira, id FOR UPDATE', [$tur])->fetchAll(PDO::FETCH_COLUMN);
            $i = array_search($r['id'], $ids);
            $j = $i + ($islem === 'yukari' ? -1 : 1);
            if (isset($ids[$j])) {
                [$ids[$i], $ids[$j]] = [$ids[$j], $ids[$i]];
                foreach ($ids as $s => $id) {
                    sorgu('UPDATE icerik SET sira=?, guncelleme=guncelleme WHERE id=?', [$s, $id]);
                }
            }
            db()->commit();
        } catch (Throwable $h) {
            db()->rollBack();
            throw $h;
        }
        yonlendir($liste);
    }

    if ($islem === 'kaydet') {
        $duzenle = girdi('id') ?: 'yeni';
        $kayit = $duzenle === 'yeni' ? null : kayitBul($tur, $duzenle);
        $yayinda = girdi('yayinda') === '1' ? 1 : 0;
        if (isset($T['alan']['img'], $_FILES['yukle']) && $_FILES['yukle']['error'] !== UPLOAD_ERR_NO_FILE) {
            try {
                $_POST['img'] = fotoYukle($_FILES['yukle']);
            } catch (RuntimeException $h) {
                $hata['img'] = $h->getMessage();
            }
        }
        [$v, $h] = alanlariOku($tur);
        $hata += $h;
        if (!$yayinda && $kayit && sonSlaytMi($tur, $kayit)) {
            $hata['yayinda'] = 'Ana sayfada en az bir slayt yayında kalmalı.';
        }
        if (!$hata) {
            if ($kayit) {
                $b = $v['b'] ?? trim($v['kalin'] . ' ' . $v['ince']);
                sorgu('UPDATE icerik SET baslik=?, tarih=?, yayinda=?, veri=? WHERE id=? AND tur=?', [
                    $b, $v['tarih'] ?? null, $yayinda, json_encode($v, JSON_UNESCAPED_UNICODE | JSON_THROW_ON_ERROR), $kayit['id'], $tur,
                ]);
                guvenlikLog('düzenlendi', $T['tek'] . ': ' . $b);
            } else {
                $sira = (int) sorgu('SELECT COALESCE(MAX(sira),-1)+1 FROM icerik WHERE tur=?', [$tur])->fetchColumn();
                icerikEkle($tur, $v, $yayinda, $sirali ? $sira : 0);
                guvenlikLog('eklendi', $T['tek'] . ': ' . ($v['b'] ?? $v['kalin']));
            }
            mesaj($yayinda ? 'Kaydedildi ve sitede yayında.' : 'Kaydedildi. Bu kayıt gizli, sitede görünmüyor.');
            yonlendir($liste);
        }
    }
}

/* ---------- Form ---------- */
if ($duzenle !== '') {
    if (!$v) {
        if ($duzenle === 'yeni') {
            $v = isset($T['alan']['tarih']) ? ['tarih' => date('Y-m-d')] : [];
        } else {
            $kayit = kayitBul($tur, $duzenle);
            $v = json_decode($kayit['veri'], true, 16, JSON_THROW_ON_ERROR);
            $yayinda = (int) $kayit['yayinda'];
        }
    } elseif ($hata) { // hatalı formda kullanıcının yazdığı aynen geri gelsin
        foreach ($T['alan'] as $k => $_) {
            $v[$k] = girdi($k);
        }
    }
    panelUst($kayit ? $T['tek'] . ' düzenle' : 'Yeni ' . mb_strtolower($T['tek']), $tur);
    echo '<p><a href="' . e($liste) . '">‹ ' . e($T['ad']) . '</a></p><h1>' . e($kayit ? $T['tek'] . ' düzenle' : $T['tek'] . ' ekle') . '</h1>';
    if ($hata) {
        echo '<p class="hata" role="alert">Kaydedilmedi. İşaretli alanları düzeltin.</p>';
    }
    echo '<form method="post" enctype="multipart/form-data" class="kart form" action="' . e($liste) . '">' . csrfAlani() . '<input type="hidden" name="islem" value="kaydet"><input type="hidden" name="id" value="' . ($kayit ? (int) $kayit['id'] : '') . '">';
    foreach ($T['alan'] as $k => $a) {
        [$et, $tip, $zorunlu] = $a;
        $x = $v[$k] ?? '';
        $ozel = 'id="f-' . $k . '" name="' . $k . '"' . ($zorunlu && $tip !== 'foto' ? ' required' : '') . (isset($hata[$k]) ? ' aria-invalid="true" aria-describedby="h-' . $k . '"' : '');
        echo '<div class="alan"><label for="f-' . $k . '">' . e($et) . ($zorunlu ? '' : ' <small>(isteğe bağlı)</small>') . '</label>';
        if ($tip === 'uzun') {
            echo "<textarea $ozel rows=\"9\" maxlength=\"20000\" data-kodla>" . e($x) . '</textarea>';
        } elseif ($tip === 'secim') {
            echo "<select $ozel>";
            foreach ($a[3] as $d => $ad) {
                echo '<option value="' . e($d) . '"' . ((string) $x === (string) $d ? ' selected' : '') . '>' . e($ad) . '</option>';
            }
            echo '</select>';
        } elseif ($tip === 'foto') {
            $x = is_string($x) && fotoGecerli($x) ? $x : '';
            echo '<img id="onizleme" alt="Seçili fotoğraf"' . ($x ? ' src="../' . e($x) . '"' : ' hidden') . '>'
                . '<input type="file" id="f-img" name="yukle" accept="image/jpeg,image/png,image/webp"><small>Bilgisayardan veya telefondan yükleyin (JPG, PNG, WEBP, en fazla 8 MB) ya da aşağıdan seçin.</small>'
                . '<details><summary>Sitedeki fotoğraflardan seç</summary><div class="fotolar">';
            $l = fotoListesi();
            if ($x && !in_array($x, $l, true)) {
                array_unshift($l, $x);
            }
            foreach ($l as $f) {
                echo '<label><input type="radio" name="img" value="' . e($f) . '"' . ($f === $x ? ' checked' : '') . '><img loading="lazy" width="120" height="75" src="../' . e(kucukFoto($f)) . '" alt="' . e(basename($f, '.jpg')) . '"></label>';
            }
            echo '</div></details>';
        } else {
            $tipler = ['tarih' => 'type="date"', 'saat' => 'type="time"', 'sayi' => 'inputmode="decimal"'];
            $g = $tip === 'sayi' && is_numeric($x) && !is_string($x) ? rtrim(rtrim(number_format((float) $x, 2, ',', ''), '0'), ',') : $x;
            echo "<input $ozel " . ($tipler[$tip] ?? 'maxlength="180"') . ' value="' . e($g) . '">';
        }
        if ($tip !== 'secim' && isset($a[3])) {
            echo '<small>' . e($a[3]) . '</small>';
        }
        if (isset($hata[$k])) {
            echo '<p class="alan-hata" id="h-' . $k . '">' . e($hata[$k]) . '</p>';
        }
        echo '</div>';
    }
    echo '<label class="onay"><input type="checkbox" name="yayinda" value="1"' . ($yayinda ? ' checked' : '') . '> Sitede yayınla</label>'
        . (isset($hata['yayinda']) ? '<p class="alan-hata">' . e($hata['yayinda']) . '</p>' : '')
        . '<div class="dugmeler"><button class="ana">Kaydet</button><a class="dugme" href="' . e($liste) . '">Vazgeç</a></div></form>';
    panelAlt();
    exit;
}

/* ---------- Liste ---------- */
$ara = mb_substr(girdi('ara', $_GET), 0, 80);
$sayfa = max(1, min(10000, (int) girdi('s', $_GET)));
$kosul = 'tur=?';
$p = [$tur];
if ($ara !== '') {
    $kosul .= ' AND baslik LIKE ?';
    $p[] = '%' . addcslashes($ara, '%_\\') . '%';
}
$toplam = (int) sorgu("SELECT COUNT(*) FROM icerik WHERE $kosul", $p)->fetchColumn();
$adet = 25;
$sirala = $sirali ? 'sira, id' : 'tarih DESC, id DESC';
$kayitlar = sorgu("SELECT * FROM icerik WHERE $kosul ORDER BY $sirala LIMIT $adet OFFSET " . ($sayfa - 1) * $adet, $p)->fetchAll();

panelUst($T['ad'], $tur);
echo '<div class="ust-satir"><h1>' . e($T['ad']) . '</h1><a class="ana dugme" href="' . e($liste) . '&amp;duzenle=yeni">+ ' . e($T['tek']) . ' ekle</a></div>'
    . '<form class="ara"><input type="hidden" name="tur" value="' . e($tur) . '"><input type="search" name="ara" value="' . e($ara) . '" placeholder="Listede ara" aria-label="Listede ara"><button>Ara</button></form>';
if (!$kayitlar) {
    echo '<p class="kart">' . ($ara !== '' ? 'Aramanıza uyan kayıt yok.' : 'Henüz kayıt yok. Sağ üstteki düğmeyle ekleyin.') . '</p>';
} else {
    echo '<div class="tablo"><table class="liste"><thead><tr><th>Başlık</th>' . (isset($T['alan']['tarih']) ? '<th>Tarih</th>' : '') . '<th>Durum</th><th>İşlemler</th></tr></thead><tbody>';
    foreach ($kayitlar as $r) {
        $d = json_decode($r['veri'], true);
        $f = $d['img'] ?? '';
        $form = fn (string $i, string $ad, string $ek = '') => '<form method="post" action="' . e($liste) . '"' . $ek . '>' . csrfAlani() . '<input type="hidden" name="id" value="' . (int) $r['id'] . '"><button name="islem" value="' . $i . '">' . $ad . '</button></form>';
        echo '<tr><td class="bas">' . ($f && fotoGecerli($f) ? '<img loading="lazy" src="../' . e(kucukFoto($f)) . '" alt="" width="64" height="40">' : '')
            . '<a href="' . e($liste) . '&amp;duzenle=' . (int) $r['id'] . '">' . e($r['baslik']) . '</a></td>'
            . (isset($T['alan']['tarih']) ? '<td>' . e($r['tarih'] ? date('d.m.Y', strtotime($r['tarih'])) : '-') . '</td>' : '')
            . '<td><span class="durum' . ($r['yayinda'] ? ' acik' : '') . '">' . ($r['yayinda'] ? 'Yayında' : 'Gizli') . '</span></td><td class="islem">'
            . '<a class="dugme" href="' . e($liste) . '&amp;duzenle=' . (int) $r['id'] . '">Düzenle</a>'
            . $form('yayin', $r['yayinda'] ? 'Gizle' : 'Yayınla')
            . ($sirali && $ara === '' ? $form('yukari', '<span aria-label="Yukarı taşı">↑</span>') . $form('asagi', '<span aria-label="Aşağı taşı">↓</span>') : '')
            . (isset($T['link']) && $r['yayinda'] ? '<a class="dugme" target="_blank" rel="noopener" href="../#/' . e($T['link'] . $r['slug']) . '">Sitede gör</a>' : '')
            . $form('sil', 'Sil', ' class="sil" data-onay="' . e('“' . $r['baslik'] . '” kalıcı olarak silinsin mi?') . '"') . '</td></tr>';
    }
    echo '</tbody></table></div>';
    $son = (int) ceil($toplam / $adet);
    if ($son > 1) {
        echo '<nav class="sayfalar" aria-label="Sayfalar">';
        for ($i = 1; $i <= $son; $i++) {
            echo '<a' . ($i === $sayfa ? ' aria-current="page"' : '') . ' href="' . e($liste . '&ara=' . rawurlencode($ara) . '&s=' . $i) . '">' . $i . '</a>';
        }
        echo '</nav>';
    }
}
panelAlt();
