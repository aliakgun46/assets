<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
yetki('admin');

$sayilar = [];
foreach (sorgu('SELECT tur, COUNT(*) n, SUM(yayinda) y FROM icerik GROUP BY tur') as $r) {
    $sayilar[$r['tur']] = [(int) $r['n'], (int) $r['y']];
}
$son = sorgu('SELECT id, tur, baslik, guncelleme FROM icerik ORDER BY guncelleme DESC, id DESC LIMIT 8')->fetchAll();

panelUst('Özet', 'index');
if (is_dir(KOK . '/install')) {
    echo '<p class="uyari">Kurulum bitti. Güvenlik için hostingdeki <b>install</b> klasörünü silin.</p>';
}
echo '<h1>Hoş geldiniz</h1><div class="ozet">';
foreach (TURLER as $k => $t) {
    [$n, $y] = $sayilar[$k] ?? [0, 0];
    echo '<div class="kart"><a href="icerik.php?tur=' . e($k) . '"><b>' . $n . '</b>' . e($t['ad']) . '</a><small>' . ($n - $y ? ($n - $y) . ' tanesi gizli' : 'Hepsi yayında') . '</small><a class="dugme" href="icerik.php?tur=' . e($k) . '&amp;duzenle=yeni">+ ' . e($t['tek']) . ' ekle</a></div>';
}
echo '</div><h2>Son değişiklikler</h2><div class="tablo"><table><tbody>';
foreach ($son as $r) {
    if (isset(TURLER[$r['tur']])) {
        echo '<tr><td><a href="icerik.php?tur=' . e($r['tur']) . '&amp;duzenle=' . (int) $r['id'] . '">' . e($r['baslik']) . '</a></td><td>' . e(TURLER[$r['tur']]['tek']) . '</td><td>' . e(date('d.m.Y H:i', strtotime($r['guncelleme']))) . '</td></tr>';
    }
}
echo '</tbody></table></div>';
panelAlt();
