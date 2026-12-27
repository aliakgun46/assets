<?php
declare(strict_types=1);
require __DIR__ . '/../inc/auth.php';
$ben = yetki('admin');
if (dbSurum() < 3) {
    yonlendir('index.php');
}

const ROLLER = ['admin' => 'Yönetici (her şey)', 'editor' => 'Editör (yalnızca içerikler)'];
$hata = '';
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    csrfKontrol();
    $islem = girdi('islem');
    $sifre = is_string($_POST['sifre'] ?? null) ? $_POST['sifre'] : '';
    if ($islem === 'ekle') {
        $kadi = girdi('kadi');
        $ep = girdi('eposta');
        $rol = girdi('rol');
        if (!preg_match('/^[A-Za-z0-9._-]{3,60}$/D', $kadi)) {
            $hata = 'Kullanıcı adı en az 3 karakter olmalı; harf, rakam, nokta ve tire kullanılabilir (Türkçe harf olmadan).';
        } elseif ($ep !== '' && !filter_var($ep, FILTER_VALIDATE_EMAIL)) {
            $hata = 'Geçerli bir e-posta adresi yazın.';
        } elseif (!isset(ROLLER[$rol])) {
            $hata = 'Yetkiyi seçin.';
        } elseif ($h = sifreHatasi($sifre)) {
            $hata = $h;
        } elseif (sorgu('SELECT 1 FROM kullanici WHERE kadi=?', [$kadi])->fetchColumn()) {
            $hata = 'Bu kullanıcı adı zaten var.';
        } else {
            sorgu('INSERT INTO kullanici (kadi, sifre, rol, eposta) VALUES (?,?,?,?)', [$kadi, password_hash($sifre, PASSWORD_DEFAULT), $rol, $ep]);
            guvenlikLog('kullanıcı eklendi', "$kadi ($rol)");
            mesaj("$kadi eklendi.");
            yonlendir('kullanicilar.php');
        }
    } else {
        $id = girdi('id');
        $u = ctype_digit($id) ? sorgu('SELECT * FROM kullanici WHERE id=?', [(int) $id])->fetch() : false;
        if (!$u || (int) $u['id'] === (int) $ben['id']) { // kendi hesabını silip dışarıda kalmasın
            mesaj('Bu işlem yapılamaz.');
        } elseif ($islem === 'sil') {
            sorgu('DELETE FROM kullanici WHERE id=?', [$u['id']]);
            guvenlikLog('kullanıcı silindi', $u['kadi']);
            mesaj($u['kadi'] . ' silindi.');
        } elseif ($islem === 'sifre') {
            if ($h = sifreHatasi($sifre)) {
                mesaj($h);
            } else {
                sorgu('UPDATE kullanici SET sifre=?, sifirlama=NULL WHERE id=?', [password_hash($sifre, PASSWORD_DEFAULT), $u['id']]);
                guvenlikLog('kullanıcı şifresi değişti', $u['kadi']);
                mesaj($u['kadi'] . ' için yeni şifre kaydedildi.');
            }
        }
        yonlendir('kullanicilar.php');
    }
}
panelUst('Kullanıcılar', 'kullanicilar');
echo '<h1>Kullanıcılar</h1><div class="tablo"><table class="liste"><thead><tr><th>Kullanıcı</th><th>Yetki</th><th>İşlemler</th></tr></thead><tbody>';
foreach (sorgu('SELECT * FROM kullanici ORDER BY kadi') as $u) {
    $gizli = csrfAlani() . '<input type="hidden" name="id" value="' . (int) $u['id'] . '">';
    echo '<tr><td class="bas"><b>' . e($u['kadi']) . '</b><small>' . e($u['eposta']) . '</small></td><td>' . e(ROLLER[$u['rol']] ?? $u['rol']) . '</td><td class="islem">'
        . ((int) $u['id'] === (int) $ben['id'] ? '<a class="dugme" href="hesap.php">Hesabım</a>' : '<form method="post" class="yan">' . $gizli . '<input type="password" name="sifre" placeholder="Yeni şifre" aria-label="' . e($u['kadi']) . ' için yeni şifre" autocomplete="new-password" required><button name="islem" value="sifre">Şifreyi değiştir</button></form><form method="post" class="sil" data-onay="' . e($u['kadi']) . ' silinsin mi?">' . $gizli . '<button name="islem" value="sil">Sil</button></form>') . '</td></tr>';
}
echo '</tbody></table></div><h2>Yeni kullanıcı</h2>' . ($hata ? '<p class="hata" role="alert">' . e($hata) . '</p>' : '') . '<form method="post" class="kart form">' . csrfAlani() . '<input type="hidden" name="islem" value="ekle"><div class="iki">'
    . '<div class="alan"><label for="k">Kullanıcı adı</label><input id="k" name="kadi" maxlength="60" required autocomplete="off" value="' . e(girdi('kadi')) . '"></div>'
    . '<div class="alan"><label for="ep">E-posta <small>(şifre sıfırlama için)</small></label><input id="ep" name="eposta" type="email" maxlength="100" value="' . e(girdi('eposta')) . '"></div>'
    . '<div class="alan"><label for="s">Şifre (en az 10 karakter)</label><input id="s" name="sifre" type="password" required autocomplete="new-password"></div><div class="alan"><label for="r">Yetki</label><select id="r" name="rol">';
foreach (array_reverse(ROLLER) as $k => $a) {
    echo '<option value="' . $k . '"' . (girdi('rol') === $k ? ' selected' : '') . '>' . $a . '</option>';
}
echo '</select></div></div><button class="ana">Kullanıcıyı ekle</button></form>';
panelAlt();
