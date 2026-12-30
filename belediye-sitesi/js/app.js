/* Site motoru: menü, sayfalar, formlar. İçerik için data.js dosyasına bakın. */
(() => {
  const $ = (s, r = document) => r.querySelector(s), $$ = (s, r = document) => [...r.querySelectorAll(s)];
  const duz = s => new DOMParser().parseFromString(s, 'text/html').body.textContent;
  const esc = s => String(s).replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  const kucuk = s => s.toLocaleLowerCase('tr');
  const ic = (n, c = '') => `<svg class="ic ${c}" viewBox="0 0 24 24" aria-hidden="true"><path d="${ICONS[n] || ICONS.doc}"/></svg>`;
  const pic = (img, alt = '', k = 1, c = '') => `<img class="${c}" src="${foto(img, k)}" alt="${esc(alt)}" loading="lazy">`;
  const main = $('#icerik'), ust = $('#ust');
  let sayaclar = [];
  const her = (ms, f) => sayaclar.push(setInterval(f, ms));
  const bildir = m => { const b = $('#bildirim'); b.textContent = m; b.className = 'on'; clearTimeout(bildir.t); bildir.t = setTimeout(() => b.className = '', 4200); };
  const canli = !!SITE.canli; // index.php ile çalışırken true: formlar gerçekten kaydedilir
  const dis = (u, ic_, c = '', ek = '') => `<a class="${c}" href="${u}" target="_blank" rel="noopener" ${ek}>${ic_}</a>`;
  const sosyal = `<span class="sosyal">${['facebook', 'twitter', 'youtube', 'instagram'].map(s => SITE[s] ? dis(SITE[s], ic(s), '', `aria-label="${s}"`) : canli ? '' : `<button type="button" data-demo="Sosyal medya hesabı henüz bağlanmadı." aria-label="${s}">${ic(s)}</button>`).join('')}</span>`;
  const amblem = `<svg viewBox="0 0 64 56" class="amblem" aria-hidden="true"><path d="M8 38V18h6v6h6v-6h6v6h12v-6h6v6h6v-6h6v20H36v-5a4 4 0 0 0-8 0v5z"/><path d="M6 46q6.500-5 13 0t13 0 13 0 13 0" fill="none" stroke="currentColor" stroke-width="4" stroke-linecap="round"/><path d="M32 2l4 8h-8z"/></svg>`;
  const logo = `<a class="logo" href="#/" aria-label="${SITE.tam} ana sayfa">${amblem}<span><b>${SITE.kisa}</b><b>${SITE.alt}</b></span></a>`;

  /* ---------- Üst menü ---------- */
  const kutu = (b, [id, ad, i]) => `<a class="kutu" href="#/${b}/${id}">${i ? `<i>${ic(i)}</i>` : ''}<span>${ad}</span></a>`;
  const kesfetKart = (n = 0) => `<div class="kesfet-kart" data-dongu="6000">${KESFET.filter(k => k[0] !== 'sanal-tur').map((k, i, h) => `<div class="kare${i === n % h.length ? ' on' : ''}">${pic(k[3], k[1], 0)}<div class="yazi"><small>${k[2]}</small><b>${k[1]}</b></div><a class="btn-kesfet" href="#/kent-rehberi/${k[0]}">${ic('map')}KEŞFET</a></div>`).join('')}<div class="oklar"><button data-ok="-1" aria-label="Önceki">${ic('left')}</button><button data-ok="1" aria-label="Sonraki">${ic('right')}</button></div></div>`;
  const PANEL = {
    kurumsal: () => `<div class="mm-iki"><div class="izgara uc">${MENU.kurumsal.items.map(x => kutu('kurumsal', x)).join('')}</div><div class="muhur">${amblem}<b>${SITE.kisa}</b><small>${SITE.alt}</small></div></div>`,
    baskan: () => `<div class="mm-baskan">${portre()}<div><h2>${SITE.baskan}</h2><p>${SITE.kisa} BELEDİYE BAŞKANI</p></div><ul>${MENU.baskan.items.map(([i, a]) => `<li><a href="#/baskan/${i}">${a}</a></li>`).join('')}</ul></div>`,
    guncel: () => `<div class="sekme-kutu">${MENU.guncel.items.map(([i, a, k]) => `<a href="#/guncel/${i}">${ic(k)}${a}</a>`).join('')}</div><div class="izgara uc mm-haber">${HABERLER.slice(0, 6).map(h => `<a href="#/guncel/haberler/${h.id}">${pic(h.img)}<b>${h.b}</b></a>`).join('')}</div><a class="tumu" href="#/guncel/haberler">TÜM HABERLER</a>`,
    projeler: () => `<div class="izgara iki mm-proje">${PROJELER.filter(p => p.d !== 'planlanan').slice(0, 2).map(p => `<a href="#/projeler/detay/${p.id}"><span><b>${p.b}</b><small>Başlama Tarihi | ${p.t}</small></span>${pic(p.img)}</a>`).join('')}</div><div class="izgara dort">${MENU.projeler.items.slice(0, 4).map(x => kutu('projeler', x)).join('')}</div>`,
    'belediye-rehberi': () => `<div class="izgara dort">${MENU['belediye-rehberi'].items.map(x => kutu('belediye-rehberi', x)).join('')}</div>`,
    'kent-rehberi': () => `<div class="mm-iki kent"><div class="izgara iki">${MENU['kent-rehberi'].items.map(x => kutu('kent-rehberi', x)).join('')}</div>${kesfetKart(1)}</div>`,
    'e-belediye': () => `<div class="izgara dort">${MENU['e-belediye'].items.map(x => kutu('e-belediye', x)).join('')}</div>`,
    yayinlar: () => `<div class="izgara alti">${YAYINLAR.slice(0, 6).map(yayinKart).join('')}</div><a class="tumu" href="#/yayinlar/tum">TÜM YAYINLAR</a>`,
    iletisim: () => `${iletisimKart()}<div class="izgara dort">${MENU.iletisim.items.map(x => kutu('iletisim', x)).join('')}</div>`
  };
  const portre = () => SAYFA.ozgecmis?.img ? pic(SAYFA.ozgecmis.img, SITE.baskan, 0, /\.webp$/.test(SAYFA.ozgecmis.img[0]) ? 'portre' : 'portre foto') : `<svg class="portre" viewBox="0 0 220 240" role="img" aria-label="Başkan için temsilî siluet"><path d="M20 240c0-62 34-88 68-94h44c34 6 68 32 68 94z" fill="#1b2a4a"/><path d="M88 146l22 34 22-34-8-8H96z" fill="#fff"/><path d="M104 160h12l8 60-14 20-14-20z" fill="#ffc20e"/><path d="M88 146l-18 20 32 60 8-46zM132 146l18 20-32 60-8-46z" fill="#243a66"/><path d="M92 112h36v32l-18 18-18-18z" fill="#c9d2e0"/><ellipse cx="110" cy="76" rx="42" ry="52" fill="#d9e0eb"/><path d="M66 74c-4-46 24-60 46-60s48 12 42 60c-6-20-16-28-30-30-22 6-44 2-52 8-4 6-5 14-6 22z" fill="#5a6a86"/></svg>`;
  const yayinKart = ([a, , renk, dosya, kapak]) => { const ic_ = `<span style="background:${renk}${kapak ? `;padding:0` : ''}">${kapak ? pic(kapak, '') : `${amblem}<em>${a}</em>`}</span><b>${a}</b>`; return dosya ? dis(dosya, ic_, 'yayin') : `<button type="button" class="yayin" data-demo="Bu yayının dosyası henüz eklenmedi.">${ic_}</button>`; };
  const iletisimKart = () => `<div class="izgara dort ilet">${[['pin', 'ADRES', SITE.adres, ''], ['phone', 'TELEFON', SITE.tel, SITE.masa + ' Beyaz Masa'], ['whatsapp', 'WHATSAPP', SITE.whatsapp, 'Beyaz Masa Hattı'], ['mail', 'EPOSTA', SITE.eposta, SITE.kep]].map(([i, b, x, y]) => `<div>${ic(i)}<b>${b}</b><span>${x}</span><span>${y}</span></div>`).join('')}</div>`;

  ust.innerHTML = `<div class="ust-ic">${logo}<div class="ust-sag"><div class="ust-bilgi"><span>${ic('headset')}${SITE.masa} Beyaz Masa</span><span>${ic('phone')}${SITE.tel}</span><span>${ic('whatsapp')}${SITE.whatsapp}</span>${sosyal}</div>
    <nav aria-label="Ana menü"><ul>${Object.entries(MENU).map(([k, m]) => `<li><button type="button" data-menu="${k}" aria-expanded="false">${k === 'e-belediye' ? ic('check') : ''}${m.ad}</button><div class="alt-mobil">${m.items.map(([i, a]) => `<a href="#/${k}/${i}">${a}</a>`).join('')}</div></li>`).join('')}<li><button type="button" class="ara-ac" aria-label="Sitede ara">${ic('search')}</button></li></ul></nav></div>
    <button type="button" class="hamburger" aria-label="Menüyü aç" aria-expanded="false">${ic('menu')}</button></div><div id="mega"><div class="mega-ic"></div></div>
    <form id="ara" role="search"><input name="q" placeholder="Haber, hizmet, proje ara..." aria-label="Arama"><button>${ic('search')}</button><button type="button" class="ara-kapa" aria-label="Aramayı kapat">${ic('close')}</button></form>`;
  const mega = $('#mega'), megaIc = $('.mega-ic');
  let acik = null, bekle;
  const genis = () => matchMedia('(min-width:1101px)').matches;
  const menuAc = k => {
    clearTimeout(bekle); if (acik === k) return; acik = k; megaIc.innerHTML = PANEL[k](); mega.className = 'on'; donguBaslat(megaIc);
    $$('[data-menu]').forEach(b => b.setAttribute('aria-expanded', b.dataset.menu === k));
  };
  const menuKapa = () => { acik = null; mega.className = ''; $$('[data-menu]').forEach(b => b.setAttribute('aria-expanded', false)); };
  $$('[data-menu]').forEach(b => {
    b.addEventListener('mouseenter', () => { if (genis()) { clearTimeout(bekle); bekle = setTimeout(() => menuAc(b.dataset.menu), 90); } });
    b.addEventListener('click', () => { if (genis()) menuAc(b.dataset.menu); else { const li = b.parentNode, a = li.classList.toggle('acik'); b.setAttribute('aria-expanded', a); } });
  });
  ust.addEventListener('mouseleave', () => { if (genis()) { clearTimeout(bekle); bekle = setTimeout(menuKapa, 220); } });
  mega.addEventListener('mouseenter', () => clearTimeout(bekle));
  $('.hamburger').onclick = e => { const a = document.body.classList.toggle('menu-acik'); e.currentTarget.setAttribute('aria-expanded', a); e.currentTarget.innerHTML = ic(a ? 'close' : 'menu'); };
  const araKapa = () => $('#ara').classList.remove('on');
  $('.ara-ac').onclick = () => { menuKapa(); $('#ara').classList.add('on'); $('#ara input').focus(); };
  $('.ara-kapa').onclick = araKapa;
  $('#ara').onsubmit = e => { e.preventDefault(); const q = e.target.q.value.trim(); if (q) { araKapa(); location.hash = '#/ara/' + encodeURIComponent(q); } };
  document.addEventListener('keydown', e => { if (e.key === 'Escape') { menuKapa(); araKapa(); } });

  /* ---------- Döngüler (slider) ---------- */
  const goster = (k, n) => { const s = $$(':scope > .kare, :scope > .kareler > .kare', k); if (!s.length) return; n = (n + s.length) % s.length; s.forEach((x, i) => { x.classList.toggle('on', i === n); x.inert = i !== n; }); $$('[data-nokta]', k).forEach((x, i) => x.classList.toggle('on', i === n)); k.dataset.n = n; };
  const donguBaslat = r => $$('[data-dongu]', r).forEach(k => {
    const ilk = $$('.kare', k).findIndex(x => x.classList.contains('on')); goster(k, Math.max(0, ilk));
    const ms = +k.dataset.dongu; if (ms && !matchMedia('(prefers-reduced-motion:reduce)').matches) her(ms, () => { if (k.isConnected && !k.matches(':hover,:focus-within')) goster(k, +k.dataset.n + 1); });
  });
  const noktalar = (n, sayi) => `<div class="noktalar${sayi ? ' sayi' : ''}">${[...Array(n)].map((_, i) => `<button type="button" data-nokta="${i}" aria-label="${i + 1}. sıradaki">${sayi ? i + 1 : ''}</button>`).join('')}</div>`;
  const oklar = `<button class="ok sol" data-ok="-1" aria-label="Önceki">${ic('left')}</button><button class="ok sag" data-ok="1" aria-label="Sonraki">${ic('right')}</button>`;

  /* ---------- Ana sayfa ---------- */
  const BOLUM = [['anasayfa', 'Ana Sayfa', 'home', 'mavi'], ['guncel', 'Güncel', 'news', 'kirmizi'], ['projeler', 'Projeler', 'project', 'turkuaz'], ['baskan', 'Başkan', 'user', 'altin'], ['multimedya', 'Multimedya', 'media', 'gri'], ['kesfet', 'Keşfet', 'map', 'mor'], ['hizmet-rehberi', 'Hizmet Rehberi', 'guide', 'yesil'], ['e-belediye', 'E-Belediye', 'check', 'gok'], ['etkinlik', 'Etkinlik', 'event', 'pembe'], ['afet', 'İletişim', 'alert', 'duman']];
  const kart2 = (b, x) => `<a class="hizmet" href="#/${b}/${x[0]}"><i>${ic(x[2])}</i>${x[1]}</a>`;
  const medyaIzgara = (t, n = 99) => MEDYA[t].slice(0, n).map(([a, i, v]) => `<button type="button" class="medya" data-buyut="${foto(i)}" data-video="${v || ''}" data-ad="${a}">${pic(i, a)}${t === 'foto' ? '' : ic('play', 'oynat')}<b>${a}</b></button>`).join('');
  const havaKutu = () => !HAVA.length ? '' : `<div class="hava-k"><h3>HAVA DURUMU</h3><a href="#/e-belediye/hava-durumu">${ic(HAVA[0][3])}<span><b>${HAVA[0][0]}</b>${HAVA[0][4]}</span><em>${HAVA[0][1]}°<small>${HAVA[0][2]}°</small></em></a></div>`;

  function anaSayfa(hedef) {
    document.body.className = 'ana'; document.title = duz(SITE.tam);
    const s = (id, tema, ic_, cls = '') => `<section id="${id}" class="bolum ${tema} ${cls}">${ic_}</section>`;
    main.innerHTML =
      s('anasayfa', 'mavi', `<div class="hero" data-dongu="6500">${HERO.map((h, i) => `<div class="kare${i ? '' : ' on'}"><img src="${foto(h.img)}" alt="" ${i ? 'loading="lazy"' : ''}><div class="hero-yazi"><p><b>${h.kalin}</b> ${h.ince}</p><a class="btn-sari" href="${h.href}">HEMEN KEŞFET!</a></div></div>`).join('')}${oklar}</div>`, 'tam') +
      s('guncel', 'kirmizi', `<div class="guncel"><div class="manset" data-dongu="5000"><div class="kareler">${HABERLER.slice(0, 10).map((h, i) => `<a class="kare${i ? '' : ' on'}" href="#/guncel/haberler/${h.id}">${pic(h.img, '', 0)}<h2>${h.b}</h2></a>`).join('')}</div>${oklar}${noktalar(Math.min(10, HABERLER.length), 1)}</div>
        <div class="yan-haber">${HABERLER.slice(4, 7).map(h => `<a href="#/guncel/haberler/${h.id}">${pic(h.img)}<b>${h.b}</b></a>`).join('')}</div>
        <div class="duyuru-k"><h3>DUYURULAR</h3><ul>${DUYURULAR.slice(0, 10).map(d => `<li><a href="#/guncel/duyurular/${d[0]}">${d[1]}</a></li>`).join('')}</ul><a href="#/guncel/duyurular">TÜM DUYURULAR</a></div>
        <div class="kisayol">${[['Tüm Haberler', 'news', 'guncel/haberler'], ['Ulaşım Rehberi', 'road', 'belediye-rehberi/ulasim-rehberi'], ['Meclis Kararları', 'council', 'e-belediye/meclis-kararlari'], ['İhale İlanları', 'tender', 'e-belediye/ihaleler'], ['Hal Fiyatları', 'cart', 'e-belediye/hal-fiyatlari']].map(([a, i, h]) => `<a href="#/${h}">${ic(i)}${a}</a>`).join('')}</div>
        <div class="eczane-k"><h3><span>E</span>NÖBETÇİ ECZANELER</h3><div data-dongu="4500"><div class="kareler">${ECZANELER.map((e, i) => `<a class="kare${i ? '' : ' on'}" href="#/e-belediye/nobetci-eczaneler"><b>${e[0]}</b><span>${ic('pin')}${e[1]}</span><span>${ic('phone')}${e[2]}</span></a>`).join('')}</div>${noktalar(ECZANELER.length)}</div></div>${havaKutu()}</div>`) +
      s('projeler', 'turkuaz', `<h2 class="baslik">Projeler</h2><div class="proje-s" data-dongu="6000"><div class="kareler">${PROJELER.filter(p => p.d === 'devam-eden').map((p, i) => `<div class="kare${i ? '' : ' on'}"><div><h3>${p.b}</h3><p>${p.m}</p><dl><dt>Başlama Tarihi</dt><dd>${p.t}</dd></dl><a class="btn-cizgi" href="#/projeler/detay/${p.id}">DETAY</a></div>${pic(p.img, p.b, 0)}</div>`).join('')}</div>${noktalar(PROJELER.filter(p => p.d === 'devam-eden').length)}</div><a class="btn-cizgi ortala" href="#/projeler">TÜM PROJELER</a>`) +
      s('baskan', 'altin', `<h2 class="baslik">Başkan</h2><blockquote>“${SITE.baskanSozu}”</blockquote><div class="baskan-b"><div><h3>${SITE.baskan}</h3><p>${SITE.kisa} BELEDİYE BAŞKANI</p><ul>${[['ozgecmis', 'Özgeçmişi'], ['mesaj', 'Başkanın Mesajı'], ['fotograflar', 'Fotoğrafları'], ['baskana-yazin', 'Başkana Yazın']].map(([i, a]) => `<li><a href="#/baskan/${i}">${a}</a></li>`).join('')}</ul>${sosyal}</div>${portre()}</div>`) +
      s('multimedya', 'gri', `<h2 class="gizli">Multimedya</h2><div class="sekmeler" role="tablist">${[['canli', 'Canlı Yayın', 'cam'], ['video', 'Video Galeri', 'play'], ['foto', 'Foto Galeri', 'photo']].map(([k, a, i], n) => `<button type="button" role="tab" aria-selected="${!n}" data-medya="${k}">${ic(i)}${a}</button>`).join('')}</div><div class="medya-izgara" id="medya">${medyaIzgara('canli', 4)}</div><a class="btn-cizgi ortala" id="medya-tum" href="#/guncel/canli-yayin">TÜMÜ</a>`) +
      s('kesfet', 'mor', `<h2 class="baslik">Şehri Keşfet</h2><div class="kesfet"><div class="kesfet-menu">${KESFET.map((k, i) => `<button type="button" data-kesfet="${i}" class="${i ? '' : 'on'}">${k[1]}</button>`).join('')}</div><div class="kesfet-foto" id="kesfet-foto"></div></div>`) +
      s('hizmet-rehberi', 'yesil', `<h2 class="baslik">Belediye Rehberi</h2><div class="hizmetler">${MENU['belediye-rehberi'].items.map(x => kart2('belediye-rehberi', x)).join('')}</div>`) +
      s('e-belediye', 'gok', `<h2 class="baslik">E-Belediye</h2><div class="hizmetler">${MENU['e-belediye'].items.map(x => kart2('e-belediye', x)).join('')}</div>`) +
      s('etkinlik', 'pembe', `<h2 class="baslik">Etkinlikler</h2><div class="etkinlikler">${ETKINLIKLER.slice(0, 4).map(etkKart).join('')}</div><a class="btn-cizgi ortala" href="#/guncel/etkinlikler">TÜM ETKİNLİKLER</a>`) +
      s('afet', 'duman', `<h2 class="gizli">İletişim</h2><div class="son"><div class="cagri"><div>${ic('phone')}<span>ÇAĞRI MERKEZİ<b>${SITE.tel}</b></span></div><div>${ic('headset')}<span>BEYAZ MASA<b>${SITE.masa}</b></span></div>${sosyal}</div>
        <div class="son-link">${[['alert', 'Afet Yönetimi', 'e-belediye/afet-yonetimi'], ['star', 'Kalite', 'kurumsal/kalite'], ['shield', 'KVKK', 'kurumsal/kvkk'], ['mobile', 'Mobil Uygulamalar', 'iletisim/mobil-uygulamalar'], ['map', 'Haritada Gör', 'iletisim/harita'], ['book', 'Telefon Rehberi', 'iletisim/telefon-rehberi']].map(([i, a, h]) => `<a href="#/${h}">${ic(i)}${a}</a>`).join('')}</div><p>${SITE.adres}<br>${SITE.altbilgi}</p></div>`) +
      `<nav class="alt-menu" aria-label="Bölümler">${BOLUM.map(b => `<a href="#${b[0]}" data-git="${b[0]}">${ic(b[2])}<span>${b[1]}</span></a>`).join('')}</nav>`;
    kesfetSec(0);
    const goz = new IntersectionObserver(es => es.forEach(e => { if (e.isIntersecting) { const b = BOLUM.find(x => x[0] === e.target.id); document.body.dataset.tema = b[3]; $$('.alt-menu a').forEach(a => { const v = a.dataset.git === b[0], n = a.parentNode; a.classList.toggle('on', v); if (v) n.scrollLeft = a.offsetLeft - (n.clientWidth - a.offsetWidth) / 2; }); } }), { rootMargin: '-45% 0px -50% 0px' });
    $$('.bolum').forEach(x => goz.observe(x));
    if (hedef && $('#' + hedef)) requestAnimationFrame(() => $('#' + hedef).scrollIntoView({ behavior: 'instant' })); else scrollTo(0, 0);
  }
  const etkKart = e => `<a class="etk" href="#/guncel/etkinlikler/${e.id}"><time><b>${e.g}</b><i>${e.a}</i>${e.yil}</time><span><b>${e.b}</b><small>${e.y}</small></span>${pic(e.img)}</a>`;
  const kesfetSec = i => { const k = KESFET[i]; $$('[data-kesfet]').forEach((b, n) => b.classList.toggle('on', n === i)); $('#kesfet-foto').innerHTML = `${pic(k[3], k[1], 0)}<div class="yazi"><small>${k[2]}</small><b>${k[1]}</b></div><a class="btn-kesfet" href="#/kent-rehberi/${k[0]}">${ic('map')}KEŞFET</a>`; };

  /* ---------- İç sayfa parçaları ---------- */
  const p = a => a.map(x => `<p>${x}</p>`).join('');
  const liste = a => `<ul class="maddeler">${a.map(x => `<li>${x}</li>`).join('')}</ul>`;
  const satir = (a, h) => `<div class="satirlar">${a.map(h).join('')}</div>`;
  const tablo = (b, s) => `<div class="tablo"><table><thead><tr>${b.map(x => `<th>${x}</th>`).join('')}</tr></thead><tbody>${s.map(r => `<tr>${r.map(x => `<td>${x}</td>`).join('')}</tr>`).join('')}</tbody></table></div>`;
  const acilir = (b, s, ic_) => `<details class="acilir"><summary><span>${b}</span><b>${s}</b></summary><div>${ic_}</div></details>`;
  const bilgi = d => `<dl class="bilgi">${d.map(([a, b]) => `<dt>${a}</dt><dd>${b}</dd>`).join('')}</dl>`;
  const belge = (a, dosya) => { const ic_ = `${ic('doc')}<span>${a}</span>${ic('download')}`; return dosya ? dis(dosya, ic_, 'belge') : `<button type="button" class="belge" data-demo="Bu belge henüz eklenmedi.">${ic_}</button>`; };
  const metin = s => p(SAYFA[s].m) + (SAYFA[s].l.length ? liste(SAYFA[s].l) : '');
  const alan = (ad, et, tip = 'text', ek = '') => `<label>${et}${tip === 'textarea' ? `<textarea name="${ad}" rows="5" required ${ek}></textarea>` : `<input name="${ad}" type="${tip}" required ${ek}>`}</label>`;
  const formAlt = canli ? `<label class="onay"><input type="checkbox" name="kvkk" value="1" required><span><a href="#/kurumsal/kvkk">KVKK Aydınlatma Metni</a>’ni okudum.</span></label><input class="bos" name="web" tabindex="-1" autocomplete="off" aria-hidden="true">` : '<p class="not">Bu bir tanıtım sitesidir. Yazdıklarınız hiçbir yere gönderilmez ve kaydedilmez, gerçek kişisel bilgi girmeyin.</p>';
  const HESAP = ['borc', 'imar', 'sayac']; // yalnızca ekranda hesap yapan formlar
  const form = (tur, ic_, dugme, ek = {}) => `<form class="form" data-form="${tur}">${Object.entries(ek).map(([k, v]) => `<input type="hidden" name="${k}" value="${v}">`).join('')}${ic_}${HESAP.includes(tur) ? '' : formAlt}<button class="btn">${dugme}</button><div class="sonuc" role="status"></div></form>`;
  const kimlik = () => alan('ad', 'Adınız Soyadınız', 'text', 'maxlength="100" autocomplete="name"') + alan('iletisim', 'Telefon veya e-posta', 'text', 'maxlength="100"');
  const mesajForm = (d, tur) => form('mesaj', kimlik() + alan('msj', 'Mesajınız', 'textarea', 'maxlength="4000"'), d, { tur });
  const kisiKart = (a, f, g) => `<div>${f ? pic(f, a) : ic('user')}<b>${a}</b><span>${g}</span></div>`;
  const kisiler = a => `<div class="kisiler">${a.map(([ad, g, f]) => kisiKart(ad, f, g)).join('')}</div>`;
  const sema = () => { const k = (a, b, c = '') => `<li class="${c}"><div><b>${a}</b><span>${b || ''}</span></div>`, mud = g => `<ul>${MUDURLUK.filter(m => m.bagli === g).map(m => k(m.b, m.mudur) + '</li>').join('')}</ul>`; return `<ul class="sema">${k('Belediye Başkanı', SITE.baskan, 'kok')}<ul>${['Belediye Meclisi', 'Belediye Encümeni', 'Komisyonlar'].map(x => k(x) + '</li>').join('')}${k('Başkana Bağlı Müdürlükler')}${mud(0)}</li>${KADRO.yardimci.map((y, i) => k(y[1], y[0]) + mud(i + 1) + '</li>').join('')}</ul></li></ul>`; };
  const projeKart = x => `<a class="pk" href="#/projeler/detay/${x.id}">${pic(x.img, '')}<span><b>${x.b}</b><small>Tür <em>${DURUM[x.d]}</em></small></span></a>`;
  const haberListe = () => `<div class="kartlar">${HABERLER.map(h => `<a href="#/guncel/haberler/${h.id}">${pic(h.img)}<span><time>${h.t}</time><b>${h.b}</b></span></a>`).join('')}</div>`;
  const harita = () => `<svg class="harita" viewBox="0 0 800 460" role="img" aria-label="Temsilî şehir haritası"><rect width="800" height="460" fill="#eef2ea"/><path d="M0 360Q200 300 380 370T800 340V460H0Z" fill="#a9d5ea"/><path d="M80 60h150v110H80zM560 60h170v90H560z" fill="#cde5b8"/><g stroke="#fff" stroke-width="16" fill="none"><path d="M0 210H800M400 0V350M180 0V330M610 0V330M0 100L800 290"/></g><g stroke="#f7cf6b" stroke-width="7" fill="none"><path d="M0 210H800M400 0V350"/></g><g font-family="Poppins,sans-serif" font-size="15" fill="#46556b"><text x="118" y="120">Kent Ormanı</text><text x="600" y="110">Üniversite</text><text x="330" y="430">Gümüş Gölü</text><text x="430" y="200">Çınar Caddesi</text></g><path d="M400 210c-26-34-34-46-34-62a34 34 0 0 1 68 0c0 16-8 28-34 62z" fill="#c3121f"/><circle cx="400" cy="148" r="13" fill="#fff"/></svg>`;

  /* ---------- İç sayfalar ---------- */
  const S = {
    kurumsal: {
      'yonetim-semasi': () => sema(),
      'baskan-yardimcilari': () => kisiler(KADRO.yardimci),
      'meclis-uyeleri': () => `<p>Belediye meclisi, seçimle göreve gelen üyelerden oluşur ve her ayın ilk haftası toplanır.</p>` + kisiler(KADRO.meclis),
      'encumen-uyeleri': () => kisiler([[SITE.baskan, 'Encümen Başkanı'], ...KADRO.encumen]),
      komisyonlar: () => KOMISYON.map(([k, u]) => acilir(ic('people'), k, liste(u))).join(''),
      mudurlukler: d => { const x = MUDURLUK[d - 1]; return d && x ? [x.b, bilgi([['Müdür', x.mudur], ['Telefon', SITE.tel + (x.dahili ? ' / Dahili ' + x.dahili : '')], ['Eposta', x.eposta], ['Çalışma Saatleri', 'Hafta içi 08.00 - 17.00']].filter(y => y[1])) + (x.m ? `<h3>Görev Alanı</h3><p>${x.m}</p>` : '')] : satir(MUDURLUK, (m, i) => `<a href="#/kurumsal/mudurlukler/${i + 1}"><b>${m.b}</b>${ic('right')}</a>`); },
      'eski-baskanlar': () => tablo(['Dönem', 'Ad Soyad'], KADRO.eski.map(([a, d]) => [d, a])),
      'kurumsal-kimlik': () => `<div class="kimlik"><div class="mavi">${amblem}</div><div class="beyaz">${amblem}</div><div class="siyah">${amblem}</div></div><p>Amblemde kale siluetinin üç burcu şehrin tarihini, altındaki dalga Gümüş Gölü’nü, tepedeki işaret Kar Tepesi’ni anlatır.</p><h3>Kurumsal Renkler</h3><div class="renkler">${[['#1D4A94', 'Kale Mavisi'], ['#FFC20E', 'Güneş Sarısı'], ['#12806F', 'Göl Yeşili'], ['#B0101F', 'Nar Kırmızısı']].map(([r, a]) => `<div><i style="background:${r}"></i><b>${a}</b>${r}</div>`).join('')}</div>`,
      kalite: () => metin('kalite'),
      yonetmelikler: () => BELGELER.yonetmelik.map(b => belge(...b)).join(''),
      kvkk: () => metin('kvkk') + (canli ? '' : p(['Bu tanıtım sürümünde formlara yazılanlar hiçbir sunucuya gönderilmez.'])),
      'kurumsal-eposta': () => p(['Kurumsal e-posta, belediye personelinin kullanımına açıktır. Hesap ve erişim talepleri Bilgi İşlem Müdürlüğü tarafından karşılanır.']) + bilgi([['Destek', SITE.eposta]])
    },
    baskan: {
      ozgecmis: () => `<div class="oz">${portre()}<div><h3>${SITE.baskan}</h3>${metin('ozgecmis')}</div></div>`,
      mesaj: () => `<blockquote class="soz">“${SITE.baskanSozu}”</blockquote>` + metin('mesaj') + `<p><b>${SITE.baskan}</b></p>`,
      fotograflar: () => `<p>Ziyaret, açılış ve buluşmalardan kareler.${canli ? '' : ' (Temsilî görseller)'}</p>` + galeri(MEDYA.baskan),
      'baskanla-fotografiniz': () => p(['Etkinliklerde Başkan ile çektirdiğiniz fotoğraflar bu sayfada yayımlanır. Fotoğrafınızı paylaşmak için bize yazın.']) + mesajForm('TALEP GÖNDER', 'foto'),
      'baskana-yazin': () => p(['Görüş, öneri ve taleplerinizi doğrudan Başkan’a iletin.']) + mesajForm('MESAJI GÖNDER', 'baskan')
    },
    guncel: {
      haberler: d => { const h = HABERLER.find(x => x.id === d); return h ? [h.b, `<time class="tarih">${ic('clock')}${h.t}</time>${pic(h.img, h.b, 0, 'buyuk')}${p(h.m)}<h3>Diğer Haberler</h3>` + satir(HABERLER.filter(x => x !== h).slice(0, 4), x => `<a href="#/guncel/haberler/${x.id}"><span>${x.t}</span><b>${x.b}</b></a>`)] : haberListe(); },
      etkinlikler: d => { const e = ETKINLIKLER.find(x => x.id === d); return e ? [e.b, pic(e.img, e.b, 0, 'buyuk') + bilgi([['Tarih', `${+e.g} ${e.a} ${e.yil}`], ['Saat', e.s], ['Yer', e.y]]) + `<p>${e.m}</p>`] : `<div class="etk-liste">${ETKINLIKLER.map(etkKart).join('')}</div>`; },
      duyurular: d => { const x = DUYURULAR.find(y => y[0] === d); return x ? [x[1], `<time class="tarih">${ic('clock')}${x[2]}</time><p>${x[3]}</p>${x[4] || !canli ? belge(x[1], x[4]) : ''}`] : satir(DUYURULAR, y => `<a href="#/guncel/duyurular/${y[0]}"><span>${y[2]}</span><b>${y[1]}</b></a>`); },
      'foto-galeri': () => galeri(MEDYA.foto),
      'video-galeri': () => (canli ? '' : `<p>Video dosyaları eklenene kadar kapak görselleri gösterilir.</p>`) + `<div class="galeri">${medyaIzgara('video')}</div>`,
      'canli-yayin': () => (canli ? '' : `<p>Şehir kameraları için örnek yayın alanı. Kamera bağlantısı eklenene kadar sabit görsel gösterilir.</p>`) + `<div class="galeri">${medyaIzgara('canli')}</div>`,
      anketler: () => !ANKET ? '<p>Şu anda açık bir anket yok.</p>' : `<h3>${ANKET.soru}</h3><form class="anket" data-form="anket">${ANKET.id ? `<input type="hidden" name="anket" value="${ANKET.id}">` : ''}${ANKET.sik.map(([a], i) => `<label><input type="radio" name="s" value="${i}" required> ${a}</label>`).join('')}<button class="btn">OY VER</button><div class="sonuc" role="status"></div></form>`
    },
    'belediye-rehberi': {
      'ulasim-rehberi': () => p(['Şehir içi hatların güzergâhları aşağıdadır. Araçların örnek konumlarını Otobüsüm Nerede sayfasında görebilirsiniz.']) + tablo(['Hat', 'Ad', 'Güzergâh'], HATLAR.map(h => [`<i class="hat" style="background:${h[3]}">${h[0]}</i>`, h[1], h[2]])) + `<a class="btn" href="#/e-belediye/otobusum-nerede">OTOBÜSÜM NEREDE</a>`,
      'tahsilat-noktalari': () => tablo(['Nokta', 'Adres', 'Saat'], TAHSILAT),
      'beyanname-formlari': () => BELGELER.form.map(b => belge(...b)).join(''),
      'revizyon-imar': () => p(['Askıya çıkan imar planı değişiklikleri 30 gün boyunca incelenebilir.']) + BELGELER.plan.map(b => belge(...b)).join(''),
      'rehber-yonetmelikler': () => BELGELER.yonetmelik.map(b => belge(...b)).join('')
    },
    'kent-rehberi': {
      'muzeler-360': () => tur(MUZELER[0] ? MUZELER[0][1] : ['muze', 1], 'Müze salonunu gezmek için sürükleyin'),
      'sanal-tur': () => tur((KESFET.find(k => k[0] === 'sanal-tur') || KESFET[0])[3], 'Şehri gezmek için sürükleyin'),
      muzeler: () => MUZELER.map(m => `<article class="yer">${pic(m[1], m[0])}<div><h3>${m[0]}</h3><p>${m[2]}</p><p>${m[3] || 'Salı - Pazar, 09.00 - 17.00'}</p></div></article>`).join(''),
      ilcelerimiz: () => tablo(['İlçe', 'Nüfus'], ILCELER.map(([a, n]) => [a, n.toLocaleString('tr')])),
      nufus: () => { const t = ILCELER.reduce((a, b) => a + b[1], 0); return `<p>Toplam nüfus: <b>${t.toLocaleString('tr')}</b>${canli ? '' : ' (kurgusal veri)'}</p><div class="cubuk">${ILCELER.map(([a, n]) => `<div><span>${a}</span><i style="width:${n / Math.max(1, ...ILCELER.map(x => x[1])) * 100}%"></i><b>${n.toLocaleString('tr')}</b></div>`).join('')}</div>`; },
      muhtarlar: () => tablo(['Mahalle', 'Muhtar', 'Telefon'], MUHTARLAR.map(m => m.slice(0, 3))),
      'kardes-sehirler': () => tablo(['Şehir', 'İş Birliği', 'Yıl'], KARDES)
    },
    'e-belediye': {
      'borc-sorgula': () => SITE.borc ? p(['Borç sorgulama ve ödeme işlemleri güvenli ödeme sayfasında yapılır.']) + dis(SITE.borc, 'BORÇ SORGULA VE ÖDE', 'btn') : p(['Borç sorgulama ekranının nasıl çalışacağını örnek sicil numarasıyla deneyebilirsiniz: <b>1001</b> veya <b>1002</b>']) + form('borc', alan('no', 'Örnek Sicil No', 'text', 'inputmode="numeric" maxlength="4" pattern="[0-9]{4}" value="1001"'), 'SORGULA'),
      'beyaz-masa': () => form('basvuru', kimlik() + `<label>Konu<select name="konu">${['Yol ve kaldırım', 'Park ve bahçe', 'Temizlik', 'Su ve kanalizasyon', 'Ulaşım', 'Diğer'].map(x => `<option>${x}</option>`).join('')}</select></label><label>Mahalle<select name="mah">${MUHTARLAR.map(m => `<option>${m[0]}</option>`).join('')}</select></label>` + alan('msj', 'Talebiniz', 'textarea', 'maxlength="4000"'), 'BAŞVURU OLUŞTUR', { tur: 'beyaz-masa' }) + takip(),
      'bilgi-edinme': () => p(['Bilgi edinme başvurularına yasal olarak 15 iş günü içinde yanıt verilir.']) + form('basvuru', kimlik() + alan('msj', 'İstenen bilgi veya belge', 'textarea', 'maxlength="4000"'), 'BAŞVURU OLUŞTUR', { tur: 'bilgi-edinme' }) + takip(),
      'meclis-kararlari': () => MECLIS.map(([a, g, k]) => acilir(ic('council'), a, belge('Meclis Gündemi', g) + belge('Meclis Kararları', k))).join(''),
      ihaleler: () => tablo(['İhale', 'Tür', 'Tarih', 'Durum'], IHALELER.map(x => [`<b>${x[0]}</b>`, x[1], x[2], `<em class="durum ${x[3] === 'Açık' ? 'acik' : ''}">${x[3]}</em>`])),
      'e-imar': () => SITE.imar ? p(['İmar durumu sorgulama işlemi E-İmar sisteminde yapılır.']) + dis(SITE.imar, 'E-İMAR SİSTEMİNE GİT', 'btn') : p(['Ada ve parsel girerek örnek imar durumunu görün.']) + form('imar', `<label>Mahalle<select name="mah">${MUHTARLAR.map(m => `<option>${m[0]}</option>`).join('')}</select></label>` + alan('ada', 'Ada No', 'number', 'min="1" max="9999" value="125"') + alan('parsel', 'Parsel No', 'number', 'min="1" max="999" value="8"'), 'İMAR DURUMU GÖSTER'),
      'dijital-kutuphane': () => (SAYFA['dijital-kutuphane'].img ? pic(SAYFA['dijital-kutuphane'].img, 'Kütüphane', 0, 'buyuk') : '') + metin('dijital-kutuphane') + YAYINLAR.map(y => belge(y[0], y[3])).join(''),
      'e-sayac': () => p(['Endeksinizi girin, su faturanızı hesaplayalım.' + (canli ? '' : ' (Kurgusal tarife)')]) + form('sayac', alan('ilk', 'Önceki Endeks (m³)', 'number', 'min="0" value="420"') + alan('son', 'Güncel Endeks (m³)', 'number', 'min="0" value="436"'), 'HESAPLA'),
      'hal-fiyatlari': () => `<div class="filtre"><input type="search" placeholder="Ürün ara..." aria-label="Ürün ara" data-filtre="tbody tr"></div>` + tablo(['Ürün', 'Tür', 'En Az', 'En Çok'], HAL.map(h => [`<b>${h[0]}</b>`, h[1], h[2] + ' ₺/kg', h[3] + ' ₺/kg'])),
      'vefat-edenler': () => `<p>Cenazeye ait detaylar için ismin üzerine tıklayınız.${canli ? '' : ' (Tüm isimler kurgusaldır)'}</p>` + VEFAT.map(v => acilir(ic('clock') + v.t, v.ad, bilgi([['Adı Soyadı', v.ad], ['Vefat Tarihi', v.t], ['Cenaze Sahibi', v.yakin], ['Defin Yeri', v.yer], ['Taziye Bilgisi', v.taziye]]))).join(''),
      'mezarlik-bilgi': () => `<div class="filtre"><input type="search" placeholder="Ad soyad ara..." aria-label="Ad soyad ara" data-filtre="tbody tr"></div>` + tablo(['Ad Soyad', 'Mezarlık', 'Ada / Sıra'], VEFAT.map((v, i) => [v.ad, v.yer, canli ? v.ada || '-' : `${i % 5 + 1} / ${i * 7 + 3}`])),
      'nobetci-eczaneler': () => `<p>${new Date().toLocaleDateString('tr-TR', { day: 'numeric', month: 'long', year: 'numeric' })}</p>` + ECZANELER.map(e => `<div class="eczane"><span>E</span><div><b>${e[0]}</b><p>${e[1]}</p><p>${e[2]}</p></div></div>`).join(''),
      'hava-durumu': () => !HAVA.length ? '<p>Hava durumu bilgisi şu anda yok.</p>' : `<div class="hava">${HAVA.map(h => `<div><b>${h[0]}</b>${ic(h[3])}<em>${h[1]}°</em><small>${h[2]}°</small><span>${h[4]}</span></div>`).join('')}</div><p>${canli ? SITE.havaKaynak || '' : 'Örnek veridir, canlı hava durumu bağlantısı yapılmamıştır.'}</p>`,
      'e-devlet': () => metin('e-devlet'),
      degerlendirin: () => p([`${SITE.tam} web sitesi hakkındaki öneri ve görüşlerinizi önemsiyoruz.`]) + form('puan', `<fieldset class="yildiz"><legend>Puanınız</legend>${[5, 4, 3, 2, 1].map(n => `<input type="radio" id="y${n}" name="puan" value="${n}" required><label for="y${n}" aria-label="${n} yıldız">${ic('starf')}</label>`).join('')}</fieldset>` + alan('msj', 'Mesajınız', 'textarea', 'maxlength="4000"'), 'MESAJINI GÖNDER', { tur: 'puan' }),
      'hayvan-sahiplenme': d => { const h = HAYVANLAR[d - 1]; return d && h ? [h[0], pic(h[3], h[0], 0, 'buyuk') + bilgi([['Tür', h[1]], ['Bilgi', h[2]]]) + `<h3>Sahiplenme başvurusu</h3>` + form('basvuru', kimlik() + alan('msj', 'Evinizi ve bakım koşullarınızı kısaca anlatın', 'textarea', 'maxlength="4000"'), 'BAŞVUR', { tur: 'sahiplenme', konu: h[0] })] : p(['Barınağımızdaki dostlarımız sıcak bir yuva arıyor.']) + `<div class="kartlar">${HAYVANLAR.map((h, i) => `<a href="#/e-belediye/hayvan-sahiplenme/${i + 1}">${pic(h[3], h[0])}<span><time>${h[1]}, ${h[2]}</time><b>${h[0]}</b><em>Sahiplenmek istiyorum</em></span></a>`).join('')}</div>`; },
      'afet-yonetimi': () => metin('afet-yonetimi') + `<h3>Toplanma Alanları</h3>` + tablo(['Mahalle', 'Alan'], MUHTARLAR.filter(m => m[3]).map(m => [m[0], m[3]]))
    },
    iletisim: {
      bilgiler: () => iletisimKart() + mesajForm('MESAJI GÖNDER', 'iletisim'),
      'mobil-uygulamalar': () => [['gplay', 'Google Play'], ['appstore', 'App Store', 'apple']].map(([k, a, i]) => SITE[k] ? dis(SITE[k], ic(i || k) + a + '’den İndirin!', 'magaza') : `<button type="button" class="magaza" data-demo="Mobil uygulama henüz yayımlanmadı.">${ic(i || k)}${a}’den İndirin!</button>`).join('') + p([SITE.ad + ' Mobil ile haber, etkinlik, duyuru ve kent bilgilerine her an ulaşabilirsiniz.']),
      harita: () => harita() + p([SITE.adres + ' (Temsilî harita)']) + (SITE.harita ? dis(SITE.harita, 'YOL TARİFİ AL', 'btn') : ''),
      'telefon-rehberi': () => `<div class="filtre"><input type="search" placeholder="Birim ara..." aria-label="Birim ara" data-filtre="tbody tr"></div>` + tablo(['Birim', 'Dahili'], MUDURLUK.map(m => [m.b, m.dahili || '-']))
    }
  };
  const takip = () => !canli ? '' : `<h3>Başvurum ne durumda?</h3><form class="form" data-form="takip">${alan('no', 'Başvuru numarası', 'text', 'maxlength="20"')}${alan('kod', 'Takip kodu', 'text', 'maxlength="12" autocomplete="off"')}<button class="btn">SORGULA</button><div class="sonuc" role="status"></div></form>`;
  const galeri = a => `<div class="galeri">${a.map(([ad, i]) => `<button type="button" class="medya" data-buyut="${foto(i)}" data-ad="${ad}">${pic(i, ad)}<b>${ad}</b></button>`).join('')}</div>`;
  const tur = (i, m) => `<div class="tur" tabindex="0" style="background-image:url(${foto(i)})"><span>${ic('tour')}${m}</span></div><p>Geniş açılı görsel üzerinde sağa sola kaydırarak gezinebilirsiniz.</p>`;

  function icerikBul(b, s, d) {
    if (b === 'projeler') {
      const det = s === 'detay' && PROJELER.find(x => x.id === d);
      if (det) return [det.b, pic(det.img, det.b, 0, 'buyuk') + bilgi([['Durum', DURUM[det.d]], ['Başlama Tarihi', det.t], ['Kategori', MENU.projeler.items.find(x => x[0] === det.kat)[1]]]) + `<p>${det.m}</p>`];
      const kats = MENU.projeler.items.slice(4), blok = k => `<div class="pk-baslik"><h3>${k[1]}</h3><a href="#/projeler/${k[0]}">TÜMÜ</a></div><div class="pk-izgara">${PROJELER.filter(x => x.kat === k[0]).map(projeKart).join('')}</div>`;
      if (!s) return ['Projeler', kats.map(blok).join('')];
      const f = PROJELER.filter(x => x.kat === s || x.d === s || (s === 'donem-2019-2024' && x.d === 'tamamlanan' && +x.t.slice(-4) <= 2024)), m = MENU.projeler.items.find(x => x[0] === s);
      return m && [m[1], `<div class="pk-izgara">${f.map(projeKart).join('')}</div>`];
    }
    if (b === 'yayinlar') { const m = MENU.yayinlar.items.find(x => x[0] === (s || 'tum')); return m && [m[1], `<div class="yayin-izgara">${YAYINLAR.filter(y => m[0] === 'tum' || y[1] === m[0]).map(yayinKart).join('')}</div>`]; }
    const m = MENU[b].items.find(x => x[0] === s), f = S[b] && S[b][s];
    if (f) { const r = f(d); return Array.isArray(r) ? r : m ? [m[1], r] : null; }
    if (m && Object.hasOwn(SAYFA, s)) { const x = SAYFA[s], bas = x.img ? pic(x.img, m[1], 0, 'buyuk') : ''; return [m[1], bas + p(x.m) + (x.l.length ? (b === 'belediye-rehberi' ? '<h3>Gerekli Belgeler</h3>' : '') + liste(x.l) : '') + (b === 'belediye-rehberi' ? '<a class="btn" href="#/e-belediye/beyaz-masa">BAŞVURU OLUŞTUR</a>' : '')]; }
    const k = b === 'kent-rehberi' && KESFET.find(x => x[0] === s);
    return k ? [k[1], pic(k[3], k[1], 0, 'buyuk') + `<blockquote class="soz">${k[2]}</blockquote><p>${k[4]}</p>`] : null;
  }

  function icSayfa(b, s, d) {
    const m = MENU[b]; if (m && !s && !['projeler', 'yayinlar'].includes(b)) s = m.items[0][0];
    const r = m && icerikBul(b, s, d); if (!r) return bulunamadi();
    const [baslik, govde] = r, ust_ = m.items.find(x => x[0] === s);
    const hizli = MENU['e-belediye'].items.filter(x => x[0] !== s), bas = (b.length + (s || '').length) % 9;
    duzen(m.tema, m.ad, m.items.map(x => `<a href="#/${b}/${x[0]}" ${x[0] === s ? 'aria-current="page"' : ''}>${x[1]}</a>`).join(''), [`<a href="#/">Ana Sayfa</a>`, baslik !== m.ad ? `<a href="#/${b}">${m.ad}</a>` : '', ust_ && ust_[1] !== baslik ? `<a href="#/${b}/${s}">${ust_[1]}</a>` : '', ''].filter(Boolean).join(''), baslik, govde, hizli.slice(bas, bas + 9), d ? `#/${b}/${s === 'detay' ? '' : s}` : '#/');
  }
  function duzen(tema, yanBaslik, yan, iz, baslik, govde, hizli, geri) {
    document.body.className = 'ic-sayfa'; document.body.dataset.tema = tema; document.title = duz(`${baslik} - ${SITE.tam}`);
    main.innerHTML = `<div class="uc-sutun ${tema}"><aside class="yan"><h2>${yanBaslik}</h2><nav aria-label="${yanBaslik}">${yan}</nav><div class="masa">${ic('headset')}<span>ALO BEYAZ MASA<b>${SITE.masa}</b></span></div><div class="masa">${ic('whatsapp')}<span>WHATSAPP<b>${SITE.whatsapp}</b></span></div></aside>
      <article class="orta"><div class="orta-ust"><a class="kapat" href="${geri}" aria-label="Kapat">${ic('close')}</a><div class="iz">${iz}<span>${baslik}</span></div></div><h1>${baslik}</h1><div class="govde">${govde}</div></article>
      <aside class="sag">${kesfetKart(new Date().getMinutes() % 7)}<h2>HIZLI İŞLEMLER</h2><div class="hizli">${hizli.map(x => kutu('e-belediye', x)).join('')}</div><p>${SITE.tam}<br>${SITE.altbilgi}</p></aside></div>`;
    scrollTo(0, 0); turBagla();
  }
  const bulunamadi = () => duzen('mavi', 'Menü', Object.entries(MENU).map(([k, m]) => `<a href="#/${k}">${m.ad}</a>`).join(''), '<a href="#/">Ana Sayfa</a>', 'Sayfa Bulunamadı', '<p>Aradığınız sayfa taşınmış veya hiç eklenmemiş olabilir.</p><a class="btn" href="#/">ANA SAYFAYA DÖN</a>', MENU['e-belediye'].items.slice(0, 9), '#/');

  function arama(q) {
    const k = kucuk(q), v = a => kucuk(a).includes(k), r = [];
    HABERLER.forEach(h => (v(h.b) || h.m.some(v)) && r.push(['Haber', h.b, 'guncel/haberler/' + h.id]));
    DUYURULAR.forEach(d => (v(d[1]) || v(d[3])) && r.push(['Duyuru', d[1], 'guncel/duyurular/' + d[0]]));
    ETKINLIKLER.forEach(e => (v(e.b) || v(e.m)) && r.push(['Etkinlik', e.b, 'guncel/etkinlikler/' + e.id]));
    PROJELER.forEach(x => (v(x.b) || v(x.m)) && r.push(['Proje', x.b, 'projeler/detay/' + x.id]));
    KESFET.forEach(x => (v(x[1]) || v(x[4])) && r.push(['Keşfet', x[1], 'kent-rehberi/' + x[0]]));
    Object.entries(MENU).forEach(([b, m]) => m.items.forEach(x => v(x[1]) && r.push([m.ad, x[1], b + '/' + x[0]])));
    MUDURLUK.forEach((m, i) => v(m.b) && r.push(['Müdürlük', m.b, 'kurumsal/mudurlukler/' + (i + 1)]));
    Object.entries(MENU).forEach(([b, mn]) => mn.items.forEach(x => SAYFA[x[0]] && !v(x[1]) && [...SAYFA[x[0]].m, ...SAYFA[x[0]].l].some(v) && r.push([mn.ad, x[1], b + '/' + x[0]])));
    duzen('mavi', 'Menü', Object.entries(MENU).map(([k, m]) => `<a href="#/${k}">${m.ad}</a>`).join(''), '<a href="#/">Ana Sayfa</a>', 'Arama Sonuçları', `<p>“${esc(q)}” için ${r.length} sonuç bulundu.</p>` + satir(r, x => `<a href="#/${x[2]}"><span>${x[0]}</span><b>${x[1]}</b></a>`), MENU['e-belediye'].items.slice(0, 9), '#/');
  }

  /* ---------- Otobüsüm Nerede ---------- */
  const YOL = ['M60 420L240 380 420 340 640 300 900 240 1140 180', 'M420 340L460 460 600 560 820 600 1060 580', 'M120 180L300 120 560 100 820 130 1020 220 1080 380 960 500', 'M160 560L280 480 420 340 560 200 760 120', 'M420 340L520 260 660 240 760 340 720 460', 'M900 240L960 360 1080 480 1160 620', 'M240 380L380 260 640 300 860 400 1140 420'];
  function otobus() {
    document.body.className = 'otobus-s'; document.body.dataset.tema = 'gok'; document.title = duz('Otobüsüm Nerede - ' + SITE.tam);
    let sokak = ''; for (let i = 0; i < 26; i++) sokak += `M${i * 50 - 40} 0L${i * 50 + 60} 700M0 ${i * 30 - 20}L1200 ${i * 30 - 80}`;
    main.innerHTML = `<div class="oto"><aside><h1>${ic('bus')} Otobüsüm Nerede</h1><p>Örnek simülasyon, gerçek araç konumu değildir.</p><input type="search" placeholder="Hat ara..." aria-label="Hat ara" data-filtre=".hatlar button"><div class="hatlar"><button type="button" data-hat="-1" class="on"><i style="background:#64748b">${ic('road')}</i><span><b>Tüm Hatlar</b><small>${HATLAR.length} hat</small></span></button>${HATLAR.map((h, i) => `<button type="button" data-hat="${i}"><i style="background:${h[3]}">${h[0]}</i><span><b>${h[1]}</b><small>${h[2]}</small></span></button>`).join('')}</div><a href="#/e-belediye">${ic('left')} E-Belediye’ye dön</a></aside>
      <div class="oto-harita"><svg viewBox="0 0 1200 700" preserveAspectRatio="xMidYMid slice" role="img" aria-label="Otobüs hatları haritası"><rect width="1200" height="700" fill="#0c1220"/><path d="${sokak}" stroke="#1a2438" stroke-width="2" fill="none"/><path d="M0 640Q300 600 560 660T1200 650V700H0Z" fill="#12304a"/>${YOL.slice(0, HATLAR.length).map((d, i) => `<g class="hatg"><path id="hy${i}" d="${d}" stroke="${HATLAR[i][3]}" stroke-width="5" fill="none" stroke-linejoin="round" stroke-linecap="round"/>${d.slice(1).split(/[ L]/).reduce((a, x, n, t) => n % 2 ? a : a + `<circle cx="${x}" cy="${t[n + 1]}" r="6" fill="#fff" stroke="${HATLAR[i][3]}" stroke-width="3"/>`, '')}<g class="arac"></g><g class="arac"></g></g>`).join('')}</svg><div class="oto-dugme"><button type="button" data-zoom="1.25" aria-label="Yakınlaştır">${ic('plus')}</button><button type="button" data-zoom="0.8" aria-label="Uzaklaştır">${ic('minus')}</button><button type="button" data-egim>3D</button></div></div></div>`;
    scrollTo(0, 0);
    const ar = $$('.hatg').map((g, i) => { const y = $('#hy' + i), u = y.getTotalLength(); return $$('.arac', g).map((a, n) => { a.innerHTML = `<circle r="15" fill="${HATLAR[i][3]}" stroke="#fff" stroke-width="3"/><text text-anchor="middle" y="5" font-size="15" font-weight="700" fill="#0c1220">${HATLAR[i][0]}</text>`; return { a, y, u, t: n * u + i * 40 }; }); }).flat();
    const kare = () => ar.forEach(x => { x.t = (x.t + 1.1) % (2 * x.u); const q = x.y.getPointAtLength(x.t > x.u ? 2 * x.u - x.t : x.t); x.a.setAttribute('transform', `translate(${q.x.toFixed(1)} ${q.y.toFixed(1)})`); });
    kare(); if (!matchMedia('(prefers-reduced-motion:reduce)').matches) her(60, kare);
  }
  let zoom = 1, egim = false;
  const haritaCiz = () => { const s = $('.oto-harita svg'); if (s) s.style.transform = (egim ? 'perspective(900px) rotateX(38deg) ' : '') + `scale(${zoom * (egim ? 1.25 : 1)})`; };

  function turBagla() { const t = $('.tur'); if (!t) return; let x0 = null, p0 = 50, k = 50; const git = v => { k = Math.max(0, Math.min(100, v)); t.style.backgroundPosition = k + '% 50%'; };
    t.onpointerdown = e => { x0 = e.clientX; p0 = k; t.setPointerCapture(e.pointerId); }; t.onpointermove = e => { if (x0 !== null) git(p0 - (e.clientX - x0) / t.clientWidth * 100); }; t.onpointerup = t.onpointercancel = () => x0 = null; t.onkeydown = e => { if (e.key === 'ArrowLeft') git(k - 6); if (e.key === 'ArrowRight') git(k + 6); }; }

  /* ---------- Tıklamalar ve formlar ---------- */
  document.addEventListener('click', e => {
    const t = s => e.target.closest(s); let x;
    if (x = t('[data-demo]')) bildir(x.dataset.demo);
    if (x = t('[data-ok]')) { const k = x.closest('[data-dongu]'); goster(k, +k.dataset.n + +x.dataset.ok); }
    if (x = t('[data-nokta]')) goster(x.closest('[data-dongu]'), +x.dataset.nokta);
    if (x = t('[data-git]')) { e.preventDefault(); $('#' + x.dataset.git).scrollIntoView({ behavior: matchMedia('(prefers-reduced-motion:reduce)').matches ? 'instant' : 'smooth' }); }
    if (x = t('.atla')) { e.preventDefault(); main.focus(); }
    if (x = t('[data-medya]')) { $$('[data-medya]').forEach(b => b.setAttribute('aria-selected', b === x)); $('#medya').innerHTML = medyaIzgara(x.dataset.medya, 4); $('#medya-tum').href = '#/guncel/' + { canli: 'canli-yayin', video: 'video-galeri', foto: 'foto-galeri' }[x.dataset.medya]; }
    if (x = t('[data-kesfet]')) kesfetSec(+x.dataset.kesfet);
    if (x = t('[data-buyut]')) { const d = document.createElement('dialog'); d.className = 'buyut'; d.innerHTML = `<button aria-label="Kapat">${ic('close')}</button>${x.dataset.video ? `<iframe src="https://www.youtube-nocookie.com/embed/${esc(x.dataset.video)}?autoplay=1" title="${esc(x.dataset.ad)}" allow="autoplay; fullscreen; picture-in-picture" allowfullscreen></iframe>` : `<img src="${x.dataset.buyut}" alt="">`}<p>${esc(x.dataset.ad)}</p>`; d.onclick = ev => { if (ev.target === d || ev.target.closest('button')) d.close(); }; d.onclose = () => d.remove(); document.body.append(d); d.showModal(); }
    if (x = t('[data-hat]')) { const n = +x.dataset.hat; $$('[data-hat]').forEach(b => b.classList.toggle('on', b === x)); $$('.hatg').forEach((g, i) => g.style.opacity = n < 0 || n === i ? 1 : .1); }
    if (x = t('[data-zoom]')) { zoom = Math.max(1, Math.min(3, zoom * +x.dataset.zoom)); haritaCiz(); }
    if (x = t('[data-egim]')) { egim = !egim; x.textContent = egim ? '2D' : '3D'; haritaCiz(); }
    if (t('#ust a')) { menuKapa(); if (document.body.classList.contains('menu-acik')) $('.hamburger').click(); }
  });
  document.addEventListener('input', e => { const f = e.target.dataset.filtre; if (f) { const q = kucuk(e.target.value.trim()); $$(f, main).forEach(r => r.hidden = !kucuk(r.textContent).includes(q)); } });
  const tl = n => n.toLocaleString('tr', { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + ' ₺';
  const F = {
    mesaj: () => '<b>Teşekkürler.</b> Mesajınız örnek olarak alındı, hiçbir yere gönderilmedi.',
    puan: v => `<b>${v.puan} yıldız için teşekkürler.</b> Değerlendirmeniz örnek olarak alındı, hiçbir yere gönderilmedi.`,
    basvuru: () => `<b>Örnek başvuru numaranız: DEMO-${Math.floor(1000 + Math.random() * 9000)}</b><br>Bu bir denemedir, belediyeye başvuru yapılmadı.`,
    borc: v => { const b = { 1001: [['Emlak Vergisi 2. Taksit', 1240.5], ['Çevre Temizlik Vergisi', 318], ['Su Faturası (Kasım)', 286.4]], 1002: [] }[v.no]; if (!b) return 'Bu numara örneklerde yok. 1001 veya 1002 deneyin.'; return b.length ? tablo(['Açıklama', 'Tutar'], [...b.map(x => [x[0], tl(x[1])]), ['<b>Toplam</b>', `<b>${tl(b.reduce((a, x) => a + x[1], 0))}</b>`]]) + '<button type="button" class="btn" data-demo="Ödeme bu tanıtım sitesinde kapalıdır, kart bilgisi istenmez.">ÖDEMEYE GEÇ</button>' : '<b>Bu sicile ait borç bulunmuyor.</b>'; },
    imar: v => { const n = (+v.ada * 3 + +v.parsel) % 4; return bilgi([['Taşınmaz', `${esc(v.mah)} Mah. ${esc(v.ada)} Ada ${esc(v.parsel)} Parsel`], ['Kullanım', ['Konut', 'Konut + Ticaret', 'Ticaret', 'Yeşil Alan'][n]], ['Kat Adedi', n === 3 ? '-' : 3 + n], ['TAKS / KAKS', n === 3 ? '-' : `0,30 / ${(0.9 + n * .3).toFixed(2).replace('.', ',')}`]]) + '<p>Kurgusal veridir, resmî belge yerine geçmez.</p>'; },
    sayac: v => { const m = v.son - v.ilk; return m < 0 ? 'Güncel endeks, önceki endeksten küçük olamaz.' : bilgi([['Tüketim', m + ' m³'], ['Su Bedeli', tl(m * SITE.su)], ['Atık Su Bedeli', tl(m * SITE.atiksu)], ['Toplam', `<b>${tl(m * (+SITE.su + +SITE.atiksu))}</b>`]]); },
    anket: v => anketSonuc(ANKET.sik.map(([a, n], i) => [a, n + (i === +v.s)])) + '<p>Örnek sonuçlardır.</p>'
  };
  const anketSonuc = o => { const t = o.reduce((a, x) => a + x[1], 0) || 1; return `<div class="cubuk">${o.map(([a, n]) => `<div><span>${a}</span><i style="width:${n / t * 100}%"></i><b>%${Math.round(n / t * 100)}</b></div>`).join('')}</div>`; };
  const API = { mesaj: 'basvuru', basvuru: 'basvuru', puan: 'basvuru', takip: 'takip', anket: 'oy' };
  const YANIT = {
    basvuru: c => `<b>Başvurunuz alındı.</b>${bilgi([['Başvuru No', esc(c.no)], ['Takip Kodu', esc(c.kod)]])}<p>Bu bilgileri not edin. Durumu Beyaz Masa sayfasından sorgulayabilirsiniz.</p>`,
    takip: c => bilgi([['Başvuru No', esc(c.no)], ['Tarih', esc(c.tarih)], ['Durum', `<b>${esc(c.durum)}</b>`]]) + (c.cevap ? `<h3>Yanıt</h3><p>${esc(c.cevap).replace(/\n/g, '<br>')}</p>` : ''),
    oy: c => (c.uyari ? `<p>${esc(c.uyari)}</p>` : '') + anketSonuc(c.sonuc.map(([a, n]) => [esc(a), n])) + `<p>Toplam ${+c.toplam} oy</p>`
  };
  document.addEventListener('submit', async e => {
    const el = e.target, f = el.dataset.form; if (!f) return; e.preventDefault();
    const v = Object.fromEntries(new FormData(el)), yaz = (h, hata) => { $('.sonuc', el).innerHTML = `<div class="sonuc-ic${hata ? ' hatali' : ''}">${h}</div>`; $('.sonuc', el).scrollIntoView({ block: 'nearest' }); };
    if (!canli || !API[f]) return yaz(F[f](v));
    const d = $('.btn', el); d.disabled = true;
    try {
      const y = await fetch(`api/${API[f]}.php`, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(v) }), c = await y.json();
      if (!y.ok) yaz(esc(c.hata || 'İşlem yapılamadı.'), 1); else { yaz(YANIT[API[f]](c)); if (API[f] === 'basvuru') $$('input:not([type=hidden]):not([type=radio]):not([type=checkbox]),textarea', el).forEach(x => x.value = ''); }
    } catch { yaz('Bağlantı kurulamadı. İnternetinizi kontrol edip tekrar deneyin.', 1); }
    d.disabled = false;
  });

  /* ---------- Yönlendirme ---------- */
  function git() {
    sayaclar.forEach(clearInterval); sayaclar = []; menuKapa(); zoom = 1; egim = false;
    const h = location.hash;
    if (!h.startsWith('#/') || h === '#/') anaSayfa(h.slice(1).replace('/', ''));
    else {
      let y; try { y = h.slice(2).split('/').map(decodeURIComponent); } catch { y = ['yok']; }
      const [b, s, d] = y.filter(Boolean);
      if (b === 'ara') arama(s || ''); else if (b === 'e-belediye' && s === 'otobusum-nerede') otobus(); else if (Object.hasOwn(MENU, b)) icSayfa(b, s, d); else bulunamadi();
    }
    donguBaslat(main);
  }
  addEventListener('hashchange', git); git();
})();
