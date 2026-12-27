/* Panelden gelen içeriği data.js içindeki örneklerin yerine koyar (yalnızca index.php ile). */
(() => {
  const kacis = s => s.replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c])).replace(/\n/g, '<br>');
  // Siteye yazılmadan önce bütün metinler etkisizleştirilir: panele yazılan HTML çalışmaz, düz yazı görünür.
  const temizle = x => typeof x === 'string' ? kacis(x) : Array.isArray(x) ? x.map(temizle) : x && typeof x === 'object' ? Object.fromEntries(Object.entries(x).map(([k, v]) => [k, temizle(v)])) : x;
  const fotoCevir = x => { // 'img/sahne-1.jpg' -> ['sahne', 1] (küçük boyu da kullanılabilsin)
    const m = typeof x === 'string' && x.match(/^img\/([a-z]+)-(\d+)\.jpg$/);
    return m && FOTO[m[1]] ? [m[1], +m[2]] : null;
  };
  const gez = x => { if (Array.isArray(x)) { const f = x.length === 1 && fotoCevir(x[0]); return f || x.map(gez); } return x && typeof x === 'object' ? Object.fromEntries(Object.entries(x).map(([k, v]) => [k, gez(v)])) : x; };
  const c = gez(temizle(JSON.parse(document.getElementById('canli').textContent)));
  const eskiAd = SITE.ad;
  Object.assign(SITE, c.SITE);
  SITE.kisa = SITE.ad.toLocaleUpperCase('tr'); SITE.tam = SITE.ad + ' Belediyesi';
  const hedef = { HERO, HABERLER, DUYURULAR, ETKINLIKLER, PROJELER, IHALELER, HAL, ECZANELER, VEFAT, HAYVANLAR, KOMISYON, MUDURLUK, MUHTARLAR, TAHSILAT, MECLIS, YAYINLAR, KESFET, MUZELER, ILCELER, KARDES, HATLAR, HAVA };
  for (const k in hedef) if (c[k]) hedef[k].splice(0, Infinity, ...c[k]);
  for (const [k, n] of Object.entries({ MEDYA, KADRO, BELGELER, SAYFA })) if (c[k]) Object.assign(n, c[k]);
  if ('ANKET' in c) ANKET = c.ANKET;
  if (SITE.ad !== eskiAd) Object.values(MENU).forEach(m => m.items.forEach(x => x[1] = x[1].replaceAll(eskiAd, SITE.ad)));
})();
