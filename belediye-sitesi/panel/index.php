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

// Gizli dosyalar yüklemede sık unutulur: ana klasörün koruma kuralları yoksa eklenir (hostingin kendi satırları kalır)
$ht = KOK . '/.htaccess';
$kural = (string) file_get_contents(KOK . '/inc/kok-htaccess.txt');
$eski = is_file($ht) ? (string) file_get_contents($ht) : '';
$korumaYok = !str_contains($eski, 'FilesMatch "(?i)(^\\.|\\.(sql|md|') && @file_put_contents($ht, ($eski === '' ? '' : rtrim($eski) . "\n\n") . $kural, LOCK_EX) === false;

$sayilar = [];
foreach (sorgu('SELECT tur, COUNT(*) n, SUM(yayinda) y FROM icerik GROUP BY tur') as $r) {
    $sayilar[$r['tur']] = [(int) $r['n'], (int) $r['y']];
}
$son = sorgu('SELECT id, tur, baslik, guncelleme FROM icerik ORDER BY guncelleme DESC, id DESC LIMIT 8')->fetchAll();

panelUst('Özet', 'index');
if (is_dir(KOK . '/install')) {
    echo '<p class="uyari">Kurulum bitti. Güvenlik için hostingdeki <b>install</b> klasörünü silin.</p>';
}
if ($korumaYok) {
    echo '<p class="uyari">Ana klasördeki <b>.htaccess</b> dosyası yazılamadı. <b>inc/kok-htaccess.txt</b> içindeki satırları bu dosyaya ekleyin.</p>';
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
