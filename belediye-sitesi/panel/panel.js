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
document.querySelectorAll('input[name=img]').forEach(r => r.addEventListener('change', () => { dosya.value = ''; if (r.value) goster('../' + r.value); else on.hidden = true; }));
document.querySelectorAll('input[type=file][name^=yukle_]').forEach(d => d.addEventListener('change', () => { if (d.files[0]?.size > 15 * 1024 * 1024) { alert('Dosya en fazla 15 MB olabilir.'); d.value = ''; } }));

document.querySelectorAll('form').forEach(f => f.addEventListener('submit', e => {
  if (f.dataset.onay && !confirm(f.dataset.onay)) { e.preventDefault(); return; }
  // Uzun metinler base64 gider: hosting güvenlik duvarı sıradan cümleleri saldırı sanıp engellemesin
  f.querySelectorAll('[data-kodla]').forEach(t => {
    const g = document.createElement('input');
    g.type = 'hidden'; g.name = t.name + '__b64';
    g.value = btoa(Array.from(new TextEncoder().encode(t.value), b => String.fromCharCode(b)).join(''));
    f.append(g); t.removeAttribute('name');
  });
  if ('indir' in f.dataset) return;
  setTimeout(() => f.querySelectorAll('button').forEach(b => { b.disabled = true; }));
}));
// Geri tuşuyla dönülünce form yeniden kullanılabilsin
addEventListener('pageshow', e => { if (e.persisted) location.reload(); });
