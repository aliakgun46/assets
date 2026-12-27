/* Fotoğraflar img/ klasöründedir (küçük boyları img/k/). Hepsi Pexels'ten, ücretsiz lisanslıdır; kaynaklar: FOTOGRAFLAR.md
   Kendi fotoğrafınızı kullanmak için data.js içinde img: ['img/benim-fotom.jpg'] yazın. */
const FOTO = {"gol": 4, "kale": 3, "gece": 3, "baraj": 1, "park": 5, "kayak": 4, "kaplica": 3, "carsi": 4, "yol": 4, "sahne": 5, "otobus": 3, "gunes": 3, "sinif": 5, "santiye": 3, "cocuk": 2, "muze": 4, "kedi": 5, "kopek": 1, "sehir": 4, "cicek": 3, "teleferik": 2, "bina": 4};
const foto = (img, kucuk) => {
  const [t, n = 1] = img;
  if (/^uploads\//.test(t) && kucuk) return t.replace('uploads/', 'uploads/k/');
  if (/[./]/.test(t)) return t;
  return 'img/' + (kucuk ? 'k/' : '') + t + '-' + ((n - 1) % FOTO[t] + 1) + '.jpg';
};
