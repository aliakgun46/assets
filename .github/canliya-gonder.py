"""belediye-sitesi klasörünü hostinge şifreli FTP ile gönderir. Sunucudaki hiçbir dosyayı silmez.
Dokunulmayanlar: inc/config.php, veritabanı, panelden yüklenen fotoğraf ve belgeler (depoda yoklar)."""
import ftplib, hashlib, io, json, os, ssl, sys
from pathlib import Path

DEPO = Path(__file__).resolve().parent.parent / 'belediye-sitesi'
OZET = '.canli.json'  # sunucuda hangi dosyanın hangi hali var; .htaccess dışarıya kapatır
IMZA = 'index.html sayfasını veritabanındaki içerikle sunar'


class Ftp(ftplib.FTP_TLS):
    """Bazı sunucular veri bağlantısında aynı TLS oturumunu ister."""
    def ntransfercmd(self, cmd, rest=None):
        conn, size = ftplib.FTP.ntransfercmd(self, cmd, rest)
        return self.context.wrap_socket(conn, server_hostname=self.host, session=self.sock.session), size


def oku(f, yol):
    b = io.BytesIO()
    try:
        f.retrbinary('RETR ' + yol, b.write)
    except ftplib.error_perm:
        return None
    return b.getvalue()


def yaz(f, yol, veri):
    """Önce geçici ada yazar, boyutu tutarsa yerine koyar: site yarım dosya görmez."""
    gecici = yol + '.yeni'
    f.storbinary('STOR ' + gecici, io.BytesIO(veri))
    f.voidcmd('TYPE I')
    if f.size(gecici) != len(veri):
        raise OSError(f'{yol} eksik gitti')
    try:
        f.rename(gecici, yol)
    except ftplib.error_perm:  # var olanın üzerine taşımaya izin vermeyen sunucu
        f.delete(yol)
        f.rename(gecici, yol)


def main():
    sunucu, kadi, sifre = (os.environ.get(k, '').strip() for k in ('FTP_SUNUCU', 'FTP_KULLANICI', 'FTP_SIFRE'))
    if not (sunucu and kadi and sifre):
        print('::warning::Canlıya gönderilmedi: FTP_SUNUCU, FTP_KULLANICI ve FTP_SIFRE gizli değerleri eksik.')
        return 0
    ad, _, port = sunucu.partition(':')
    f = Ftp(context=ssl.create_default_context(cafile=os.environ.get('FTP_CA') or None), timeout=40)
    f.connect(ad, int(port or 21))
    f.login(kadi, sifre)
    f.prot_p()
    f.cwd(os.environ.get('FTP_KLASOR', '').strip() or '.')

    var = {x.rsplit('/', 1)[-1] for x in f.nlst()}
    index = oku(f, 'index.php')
    if (index is None and any(x.endswith(('.php', '.html', '.htm')) for x in var)) or (index is not None and IMZA not in index.decode('utf8', 'replace')):
        print('::error::Bu klasörde başka bir site var, hiçbir dosya gönderilmedi. FTP hesabının klasörünü kontrol edin.')
        return 1
    kurulu = oku(f, 'inc/config.php') is not None
    ozet = json.loads(oku(f, OZET) or b'{}')

    klasorler, giden = set(), 0
    # index.php en sona: ilk kurulumda site ancak bütün dosyalar gidince açılsın
    dosyalar = sorted((p for p in DEPO.rglob('*') if p.is_file()), key=lambda p: (p == DEPO / 'index.php', p.as_posix()))
    try:
        for p in dosyalar:
            yol = p.relative_to(DEPO).as_posix()
            if yol == '.gitignore' or (kurulu and yol.startswith('install/')):
                continue
            veri = p.read_bytes()
            h = hashlib.sha256(veri).hexdigest()
            if ozet.get(yol) == h:
                continue
            parcalar = yol.split('/')[:-1]
            for i in range(1, len(parcalar) + 1):
                k = '/'.join(parcalar[:i])
                if k not in klasorler:
                    klasorler.add(k)
                    try:
                        f.mkd(k)
                    except ftplib.error_perm:
                        pass  # zaten var
            yaz(f, yol, veri)
            ozet[yol] = h
            giden += 1
            print('gönderildi:', yol, flush=True)
    finally:
        if giden:
            yaz(f, OZET, json.dumps(ozet).encode())
    f.quit()
    print(f'Tamam: {giden} dosya canlıya gönderildi.')
    return 0


if __name__ == '__main__':
    sys.exit(main())
