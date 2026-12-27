# Harputova Belediyesi (kurgusal tanıtım sitesi)

**Panelli kullanım (PHP hosting):** `KURULUM.md` dosyasındaki adımları izleyin.

**Yalnızca bakmak için:** `index.html` dosyasına çift tıklayın. Bu halde panel yoktur, örnek içerik görünür.

İçeriğin tamamı panelden değişir. Panelde olmayanlar:

| Ne değişecek? | Nerede? |
|---|---|
| Menü başlıkları | `js/data.js` içinde `MENU` |
| Renkler ve tasarım | `css/style.css` (renkler en üstte) |
| Amblem | `js/app.js` içinde `amblem`, sekme ikonu `img/logo.svg` |
| Fotoğraflar | `img/` (küçük boylar `img/k/`), kaynaklar `FOTOGRAFLAR.md` |

- Kişiler, telefonlar, tutarlar ve haberler kurgusaldır.
- Panelli sürümde formlar veritabanına kaydedilir; `index.html` sürümünde hiçbir bilgi gönderilmez. Ödeme alınmaz.
- Borç sorgulama, E-İmar ve otobüs konumları örnektir; gerçek sistemlerin adresleri panelden girilebilir.
- Hava durumu konum girilirse Open-Meteo.com servisinden gelir (ücretsiz kullanım ticari olmayan siteler içindir).
- Yazı tipleri SIL OFL, ikonlar Apache 2.0 (Material Design Icons), fotoğraflar Pexels lisanslıdır.
