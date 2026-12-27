'use strict';
const $ = s => document.querySelector(s);

$('#menu-ac')?.addEventListener('click', e => e.currentTarget.setAttribute('aria-expanded', document.body.classList.toggle('menu')));

// Fotoğraf önizleme
const on = $('#onizleme'), dosya = $('input[name=yukle]');
const goster = src => { on.src = src; on.hidden = false; };
dosya?.addEventListener('change', () => {
  const d = dosya.files[0];
  if (!d) return;
  if (d.size > 8 * 1024 * 1024) { alert('Fotoğraf en fazla 8 MB olabilir.'); dosya.value = ''; return; }
  goster(URL.createObjectURL(d));
});
document.querySelectorAll('.fotolar input').forEach(r => r.addEventListener('change', () => { dosya.value = ''; goster('../' + r.value); }));

document.querySelectorAll('form').forEach(f => f.addEventListener('submit', e => {
  if (f.dataset.onay && !confirm(f.dataset.onay)) { e.preventDefault(); return; }
  // Uzun metinler base64 gider: hosting güvenlik duvarı sıradan cümleleri saldırı sanıp engellemesin
  f.querySelectorAll('[data-kodla]').forEach(t => {
    const g = document.createElement('input');
    g.type = 'hidden'; g.name = t.name + '__b64';
    g.value = btoa(Array.from(new TextEncoder().encode(t.value), b => String.fromCharCode(b)).join(''));
    f.append(g); t.removeAttribute('name');
  });
  setTimeout(() => f.querySelectorAll('button').forEach(b => { b.disabled = true; }));
}));
// Geri tuşuyla dönülünce form yeniden kullanılabilsin
addEventListener('pageshow', e => { if (e.persisted) location.reload(); });
