<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
require __DIR__ . '/../inc/guncelleme.php';
$u = yetki('editor');
if (dbSurum() < SURUM) { // yeni sürümün dosyaları yüklendi, veritabanı sırada
    veritabaniGuncelle();
    guvenlikLog('güncelleme', 'Sürüm ' . SURUM);
    mesaj('Site ' . SURUM . '. sürüme güncellendi. Yeni bölümler soldaki menüde.');
}

$sayilar = [];
foreach (sorgu('SELECT tur, COUNT(*) n, SUM(yayinda) y FROM icerik GROUP BY tur') as $r) {
    $sayilar[$r['tur']] = [(int) $r['n'], (int) $r['y']];
}
$son = sorgu('SELECT id, tur, baslik, guncelleme FROM icerik ORDER BY guncelleme DESC, id DESC LIMIT 8')->fetchAll();

panelUst('Özet', 'index');
if (is_dir(KOK . '/install')) {
    echo '<p class="uyari">Kurulum bitti. Güvenlik için hostingdeki <b>install</b> klasörünü silin.</p>';
}
echo '<h1>Hoş geldiniz</h1>';
if ($u['rol'] === 'admin') {
    $b = sorgu("SELECT COUNT(*) t, COALESCE(SUM(durum='yeni'),0) y, COALESCE(SUM(durum='inceleniyor'),0) i FROM basvuru")->fetch();
    echo '<div class="ozet"><div class="kart vurgu"><a href="basvurular.php?durum=yeni"><b>' . (int) $b['y'] . '</b>Yeni başvuru</a><small>' . (int) $b['i'] . ' inceleniyor, toplam ' . (int) $b['t'] . '</small><a class="dugme" href="basvurular.php">Başvuruları aç</a></div></div>';
}
echo '<h2>Hızlı ekle</h2><div class="ozet">';
foreach (['haber', 'duyuru', 'etkinlik', 'proje', 'vefat'] as $k) {
    $t = TURLER[$k];
    [$n, $y] = $sayilar[$k] ?? [0, 0];
    echo '<div class="kart"><a href="icerik.php?tur=' . $k . '"><b>' . $n . '</b>' . e($t['ad']) . '</a><small>' . ($n - $y ? ($n - $y) . ' tanesi gizli' : 'Hepsi yayında') . '</small><a class="dugme" href="icerik.php?tur=' . $k . '&amp;duzenle=yeni">+ ' . e($t['tek']) . ' ekle</a></div>';
}
echo '</div><h2>Son değişiklikler</h2><div class="tablo"><table><tbody>';
foreach ($son as $r) {
    if (isset(TURLER[$r['tur']])) {
        echo '<tr><td><a href="icerik.php?tur=' . e($r['tur']) . '&amp;duzenle=' . (int) $r['id'] . '">' . e($r['baslik']) . '</a></td><td>' . e(TURLER[$r['tur']]['tek']) . '</td><td>' . e(date('d.m.Y H:i', strtotime($r['guncelleme']))) . '</td></tr>';
    }
}
echo '</tbody></table></div>';
panelAlt();
