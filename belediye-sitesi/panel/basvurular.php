<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
yetki('admin');
if (dbSurum() < 3) {
    yonlendir('index.php');
}

$durum = girdi('durum', $_GET);
$tur = girdi('tur', $_GET);
$ara = mb_substr(girdi('ara', $_GET), 0, 80);
$kosul = '1=1';
$p = [];
if (isset(BASVURU_DURUMLARI[$durum])) {
    $kosul .= ' AND durum=?';
    $p[] = $durum;
}
if (isset(BASVURU_TURLERI[$tur])) {
    $kosul .= ' AND tur=?';
    $p[] = $tur;
}
if ($ara !== '') {
    $kosul .= ' AND (no LIKE ? OR ad LIKE ? OR konu LIKE ? OR mesaj LIKE ?)';
    array_push($p, ...array_fill(0, 4, '%' . addcslashes($ara, '%_\\') . '%'));
}
$suzgec = http_build_query(['durum' => $durum, 'tur' => $tur, 'ara' => $ara]);

if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    $islem = girdi('islem');
    if ($islem === 'indir') {
        guvenlikLog('başvurular indirildi');
        header('Content-Type: text/csv; charset=utf-8');
        header('Content-Disposition: attachment; filename="basvurular-' . date('Y-m-d') . '.csv"');
        $f = fopen('php://output', 'w');
        fwrite($f, "\xEF\xBB\xBF");
        fputcsv($f, ['No', 'Tarih', 'Bölüm', 'Ad Soyad', 'İletişim', 'Konu', 'Mesaj', 'Durum', 'Yanıt'], ';', '"', '');
        foreach (sorgu("SELECT * FROM basvuru WHERE $kosul ORDER BY id DESC LIMIT 5000", $p) as $r) {
            $s = [$r['no'], date('d.m.Y H:i', strtotime($r['zaman'])), BASVURU_TURLERI[$r['tur']] ?? $r['tur'], $r['ad'], $r['iletisim'], $r['konu'], $r['mesaj'], BASVURU_DURUMLARI[$r['durum']] ?? '', (string) $r['cevap']];
            // Excel'de formül gibi çalışmasın
            fputcsv($f, array_map(fn ($x) => preg_match('/^[=+\-@\t\r]/', $x) ? "'" . $x : $x, $s), ';', '"', '');
        }
        exit;
    }
    $id = girdi('id');
    $r = ctype_digit($id) ? sorgu('SELECT * FROM basvuru WHERE id=?', [(int) $id])->fetch() : false;
    if (!$r) {
        mesaj('Başvuru bulunamadı.');
    } elseif ($islem === 'sil') {
        sorgu('DELETE FROM basvuru WHERE id=?', [$r['id']]);
        guvenlikLog('başvuru silindi', $r['no']);
        mesaj($r['no'] . ' numaralı başvuru silindi.');
    } elseif ($islem === 'kaydet' && isset(BASVURU_DURUMLARI[girdi('yeni_durum')])) {
        sorgu('UPDATE basvuru SET durum=?, cevap=?, ic_not=? WHERE id=?', [girdi('yeni_durum'), mb_substr(girdi('cevap'), 0, 4000), mb_substr(girdi('ic_not'), 0, 4000), $r['id']]);
        guvenlikLog('başvuru güncellendi', $r['no'] . ': ' . BASVURU_DURUMLARI[girdi('yeni_durum')]);
        mesaj($r['no'] . ' numaralı başvuru kaydedildi.');
    }
    yonlendir('basvurular.php?' . $suzgec);
}

/* ---------- Ayrıntı ---------- */
$no = girdi('id', $_GET);
if ($no !== '') {
    $r = ctype_digit($no) ? sorgu('SELECT * FROM basvuru WHERE id=?', [(int) $no])->fetch() : false;
    if (!$r) {
        mesaj('Başvuru bulunamadı.');
        yonlendir('basvurular.php');
    }
    panelUst('Başvuru ' . $r['no'], 'basvurular');
    echo '<p><a href="basvurular.php?' . e($suzgec) . '">‹ Başvurular</a></p><h1>Başvuru ' . e($r['no']) . '</h1><div class="kart form"><dl class="bilgi">';
    foreach (['Bölüm' => BASVURU_TURLERI[$r['tur']] ?? $r['tur'], 'Tarih' => date('d.m.Y H:i', strtotime($r['zaman'])), 'Ad soyad' => $r['ad'], 'İletişim' => $r['iletisim'], 'Konu' => $r['konu']] as $k => $x) {
        echo $x !== '' ? '<dt>' . $k . '</dt><dd>' . e($x) . '</dd>' : '';
    }
    echo '</dl><p class="mesaj-metin">' . nl2br(e($r['mesaj'])) . '</p></div><form method="post" class="kart form" action="basvurular.php?' . e($suzgec) . '">' . csrfAlani() . '<input type="hidden" name="id" value="' . (int) $r['id'] . '"><input type="hidden" name="islem" value="kaydet">'
        . '<div class="alan"><label for="d">Durum</label><select id="d" name="yeni_durum">';
    foreach (BASVURU_DURUMLARI as $k => $x) {
        echo '<option value="' . $k . '"' . ($k === $r['durum'] ? ' selected' : '') . '>' . $x . '</option>';
    }
    echo '</select></div><div class="alan"><label for="c">Yanıt</label><textarea id="c" name="cevap" rows="6" maxlength="4000" data-kodla>' . e($r['cevap']) . '</textarea><small>Vatandaş başvuru numarası ve takip koduyla sorguladığında bunu görür.</small></div>'
        . '<div class="alan"><label for="n">İç not</label><textarea id="n" name="ic_not" rows="3" maxlength="4000" data-kodla>' . e($r['ic_not']) . '</textarea><small>Yalnızca panelde görünür.</small></div><div class="dugmeler"><button class="ana">Kaydet</button></div></form>'
        . '<form method="post" class="sil" data-onay="Bu başvuru kalıcı olarak silinsin mi?" action="basvurular.php?' . e($suzgec) . '">' . csrfAlani() . '<input type="hidden" name="id" value="' . (int) $r['id'] . '"><button name="islem" value="sil">Başvuruyu sil</button></form>';
    panelAlt();
    exit;
}

/* ---------- Liste ---------- */
$sayfa = max(1, min(10000, (int) girdi('s', $_GET)));
$toplam = (int) sorgu("SELECT COUNT(*) FROM basvuru WHERE $kosul", $p)->fetchColumn();
$liste = sorgu("SELECT * FROM basvuru WHERE $kosul ORDER BY id DESC LIMIT 25 OFFSET " . ($sayfa - 1) * 25, $p)->fetchAll();
$sec = function (string $ad, string $bos, array $l, string $x): string {
    $h = '<select name="' . $ad . '" aria-label="' . $bos . '"><option value="">' . $bos . '</option>';
    foreach ($l as $k => $a) {
        $h .= '<option value="' . $k . '"' . ($k === $x ? ' selected' : '') . '>' . $a . '</option>';
    }
    return $h . '</select>';
};
panelUst('Başvurular', 'basvurular');
echo '<div class="ust-satir"><h1>Başvurular</h1><form method="post" action="basvurular.php?' . e($suzgec) . '" data-indir>' . csrfAlani() . '<button name="islem" value="indir">Excel’e indir</button></form></div>'
    . '<form class="ara genis">' . $sec('durum', 'Bütün durumlar', BASVURU_DURUMLARI, $durum) . $sec('tur', 'Bütün bölümler', BASVURU_TURLERI, $tur) . '<input type="search" name="ara" value="' . e($ara) . '" placeholder="No, ad veya konu ara" aria-label="Ara"><button>Süz</button></form>';
if (!$liste) {
    echo '<p class="kart">' . ($suzgec !== 'durum=&tur=&ara=' ? 'Uyan başvuru yok.' : 'Henüz başvuru yok. Sitedeki formlardan gelenler burada görünecek.') . '</p>';
} else {
    echo '<div class="tablo"><table class="liste"><thead><tr><th>Başvuru</th><th>Bölüm</th><th>Tarih</th><th>Durum</th></tr></thead><tbody>';
    foreach ($liste as $r) {
        echo '<tr><td class="bas"><a href="basvurular.php?' . e($suzgec . '&id=' . $r['id']) . '">' . e($r['no'] . ($r['ad'] !== '' ? ' - ' . $r['ad'] : '')) . '</a><small>' . e(mb_strimwidth($r['konu'] !== '' ? $r['konu'] : $r['mesaj'], 0, 90, '…')) . '</small></td><td>' . e(BASVURU_TURLERI[$r['tur']] ?? $r['tur']) . '</td><td>' . e(date('d.m.Y H:i', strtotime($r['zaman']))) . '</td><td><span class="durum ' . e($r['durum']) . '">' . e(BASVURU_DURUMLARI[$r['durum']] ?? $r['durum']) . '</span></td></tr>';
    }
    echo '</tbody></table></div>' . sayfalar($toplam, 25, $sayfa, 'basvurular.php?' . $suzgec);
}
panelAlt();
