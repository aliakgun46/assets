"""Uzman incelemesi için Word dosyası üretir ve doldurulmuş dosyadaki onayları uygulamaya aktarır.

python araclar/uzman_dosyasi.py yaz santiye cikti.docx
python araclar/uzman_dosyasi.py aktar santiye doldurulmus.docx [--kaydet]
"""
import glob, hashlib, json, os, re, sys
from docx import Document
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Cm, Pt, RGBColor

KOK = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
AYAR = dict(
    santiye=dict(ad="Şantiye Nöbeti", renk="8A5A00", zemin="FBEFD0", kim=["İş güvenliği uzmanı", "Hekim ya da ilk yardım eğitmeni"],
        giris="İş güvenliği adımlarını iş güvenliği uzmanı, ilk yardım adımlarını hekim ya da ilk yardım eğitmeni incelemelidir.",
        oncelik=["Kazı, merdiven, kapalı alan ve sıcak çalışma ölçülerinin çoğu Amerikan (OSHA, NFPA) kaynaklıdır. Türkiye'de uygulanacak değerle karşılaştır.",
            "Türk mevzuatına ait değerler çoğunlukla arama özetlerinden doğrulandı, resmî metinler baştan sona okunmadı.",
            "Vinç vakasındaki 50 km/sa rüzgâr sınırı örnektir. Metin, sınırın vincin kılavuzundan alınacağını söyler.",
            "Sıcak vakasındaki soğutma sırası, asılı kalan işçinin yatırılması ve göz yıkama adımları ilk yardım açısından ayrıca incelenmeli.",
            "Elektrik vakasında işçi yan yatırıldıktan sonra da resimde sırtüstü görünür. Metni esas al."]),
    ambulans=dict(ad="Ambulans Nöbeti", renk="A3222A", zemin="FBE3E4", kim=["Acil tıp hekimi", "Paramedik"],
        giris="Tanı, ilaç ve doz bilgilerini acil tıp hekimi, uygulama sırasını ve ekip yetkilerini deneyimli bir paramedik incelemelidir.",
        oncelik=["Bütün ilaç adlarını, dozları, veriliş yollarını ve tekrar sürelerini ülkemizdeki güncel uygulamayla karşılaştır.",
            "Kaynakların çoğu Avrupa ve İngiltere kılavuzlarıdır. Türkiye'deki ambulans ekibinin yetkisini aşan adım varsa yaz.",
            "Oyundaki süreler gerçek süre değildir, oyun akışı için kısaltıldı."]),
    isg=dict(ad="İSG Nöbeti", renk="0F5B3C", zemin="DDF0E5", kim=["İş güvenliği uzmanı (tercihen A sınıfı)", "İşyeri hekimi", "Psikolog (psikososyal ders ve vaka için)"],
        giris="Mevzuat, tehlike ve önlemleri iş güvenliği uzmanı; sağlık ve ilk yardım içeriğini işyeri hekimi incelemelidir.",
        oncelik=["Güvenlik işaretlerinin renk ve biçimini gösteren resmî eke ulaşılamadı. \"Güvenlik ve sağlık işaretleri\" dersini yönetmelik ekiyle karşılaştır.",
            "Gürültü, titreşim, elle taşıma, ekranlı araçlar ve ilkyardım yönetmelikleri Resmî Gazete'deki ilk hâlinden okundu. Sonraki değişiklikleri denetle.",
            "Kapalı alan, sıcak iş, elektrik, merdiven ve ilk yardım adımlarının bir bölümü mevzuatta tek tek yazmaz, genel uygulama bilgisidir.",
            "İş kazası ve meslek hastalığının hukuki sonuçları dersinde kişisel sorumluluk bölümünü ayrıca incele.",
            "Göz yıkama, kalp masajı, omurga şüphesi ve bel incinmesi adımları hekim denetimi bekliyor.",
            "Kapalı alan ve sıcak iş derslerinin resimleri Şantiye Nöbeti'nden alındı."]),
)
RITIM = dict(sinus="sinüs", st="ST yükselmesi", af="atriyal fibrilasyon", vf="ventriküler fibrilasyon", nea="nabızsız elektriksel aktivite", asistoli="asistoli")
OLCUT = "karşılaştırılmadı"

def oku(yol): return json.load(open(yol, encoding="utf-8"))
def ozet(m):
    m = {k: v for k, v in m.items() if k != "uzmanOnayi"}
    return hashlib.sha256(json.dumps(m, ensure_ascii=False, sort_keys=True).encode()).hexdigest()[:6]
def dosyalar(app):
    a = os.path.join(KOK, app, "src/main/assets"); return sorted(glob.glob(a + "/vakalar/*.json")), a + "/sorular.json", a + "/kutuphane.json", a + "/egitim.json"
def maddeler(app):
    """Kod -> (dosya, belge, madde)"""
    v, s, k, e = dosyalar(app); r = {}
    for y in v: d = oku(y); r["V:" + d["id"]] = (y, d, d)
    if os.path.exists(s): d = oku(s); r.update({"S:" + m["id"]: (s, d, m) for m in d["sorular"]})
    if os.path.exists(k): d = oku(k); r.update({"K:" + m["id"]: (k, d, m) for b in d["bolumler"] for m in b["maddeler"]})
    if os.path.exists(e):
        d = oku(e); r.update({"D:" + m["id"]: (e, d, m) for b in d["bolumler"] for m in b["dersler"]}); r.update({"A:" + m["id"]: (e, d, m) for m in d["avlar"]})
    return r

# ---- yazma
def boya(h, renk):
    t = OxmlElement("w:shd"); t.set(qn("w:val"), "clear"); t.set(qn("w:color"), "auto"); t.set(qn("w:fill"), renk); h._tc.get_or_add_tcPr().append(t)
def yaz(h, metin, kalin=False, boy=10, renk=None, ilk=True):
    p = h.paragraphs[0] if ilk else h.add_paragraph(); p.paragraph_format.space_after = Pt(2); c = p.add_run(metin); c.bold = kalin; c.font.size = Pt(boy)
    if renk: c.font.color.rgb = RGBColor.from_string(renk)
    return p
def tablo(b, basliklar, en, zemin):
    t = b.add_table(rows=1, cols=len(en)); t.style = "Table Grid"; t.alignment = WD_TABLE_ALIGNMENT.CENTER; t.autofit = False
    for g, e in zip(t._tbl.tblGrid.findall(qn("w:gridCol")), en): g.set(qn("w:w"), str(int(e * 567)))
    for h, m, e in zip(t.rows[0].cells, basliklar, en): h.width = Cm(e); yaz(h, m, True); boya(h, zemin)
    u = OxmlElement("w:tblHeader"); u.set(qn("w:val"), "true"); t.rows[0]._tr.get_or_add_trPr().append(u); return t
def satir(t, en, bolunmez=True):
    r = t.add_row()
    if bolunmez: r._tr.get_or_add_trPr().append(OxmlElement("w:cantSplit"))
    for h, e in zip(r.cells, en): h.width = Cm(e)
    return r.cells
def karar(b, kod, m, zemin):
    en = [4.2, 2.6, 10.2]; t = tablo(b, ["Kod", "Karar (U / D)", "Düzeltme ya da not"], en, zemin); h = satir(t, en); yaz(h[0], kod); yaz(h[0], ozet(m), boy=8, renk="777777", ilk=False); yaz(h[2], ""); yaz(h[2], "", ilk=False)
def baslik(b, metin, duzey, renk):
    p = b.add_heading(metin, duzey); p.paragraph_format.keep_with_next = True
    for c in p.runs: c.font.color.rgb = RGBColor.from_string(renk); c.font.name = "Calibri"
    return p
def alan(b, ad, metin):
    p = b.add_paragraph(); p.paragraph_format.space_after = Pt(3); p.add_run(ad + ": ").bold = True; p.add_run(metin)
def sonuclar(i): return " / ".join(s["metin"] for s in i.get("sonuc", []) if s["metin"] != "-")

def dosya_yaz(app, cikti):
    A = AYAR[app]; R, Z = A["renk"], A["zemin"]; surum = re.search(r'versionName = "([^"]+)"', open(os.path.join(KOK, app, "build.gradle.kts")).read())[1]
    v, s, k, e = dosyalar(app); V = [oku(y) for y in v]; S = oku(s) if os.path.exists(s) else dict(konular=[], sorular=[]); K = oku(k) if os.path.exists(k) else dict(bolumler=[]); E = oku(e) if os.path.exists(e) else dict(bolumler=[], avlar=[]); ders = [m for x in E["bolumler"] for m in x["dersler"]]; kart = [m for x in K["bolumler"] for m in x["maddeler"]]
    b = Document(); bol = b.sections[0]; bol.page_width, bol.page_height = Cm(21), Cm(29.7)
    for y in ("left_margin", "right_margin", "top_margin", "bottom_margin"): setattr(bol, y, Cm(2))
    n = b.styles["Normal"]; n.font.name = "Calibri"; n.font.size = Pt(11); n.element.rPr.rFonts.set(qn("w:eastAsia"), "Calibri")
    for d in ("Title", "Heading 1", "Heading 2", "Heading 3"):
        f = b.styles[d].element.get_or_add_rPr().get_or_add_rFonts()
        for x in list(f.attrib): del f.attrib[x]
        for x in ("ascii", "hAnsi", "cs", "eastAsia"): f.set(qn("w:" + x), "Calibri")
    b.core_properties.title = f"{A['ad']} uzman inceleme dosyası"; b.core_properties.author = ""; b.core_properties.language = "tr-TR"
    p = bol.footer.paragraphs[0]; p.add_run(f"{A['ad']} {surum} · uzman inceleme dosyası · sayfa ").font.size = Pt(9); c = p.add_run(); c.font.size = Pt(9)
    for tur, m in (("begin", None), (None, "PAGE"), ("end", None)):
        e = OxmlElement("w:fldChar" if tur else "w:instrText"); e.set(qn("w:fldCharType"), tur) if tur else setattr(e, "text", m); c._r.append(e)
    b.add_heading(f"{A['ad']}: uzman inceleme dosyası", 0)
    b.add_paragraph(f"Bu dosyada oyunun {surum} sürümündeki {" ve ".join(", ".join(f"{n} {a_}" for n, a_ in ((len(ders), "ders"), (len(E["avlar"]), "tehlike avı"), (len(V), "vaka"), (len(S["sorular"]), "soru"), (len(kart), "bilgi kartı")) if n).rsplit(", ", 1))} var. Oyun, onaylanmayan içerikle yayımlanmıyor. " + A["giris"])
    baslik(b, "Nasıl doldurulur?", 1, R)
    for m in ("Her maddenin Karar kutusuna U (uygun) ya da D (düzeltilsin) yaz. Boş kalan madde onaylanmamış sayılır.", "D yazdıysan yanındaki kutuya doğrusunu ve varsa kaynağını ekle.", "Kod sütununu değiştirme. Kararını uygulamaya bu kodla aktarıyoruz.", "Aşağıdaki tabloyu doldur ve dosyayı Word biçiminde geri gönder. İki uzman ayrı dosya doldurabilir."): b.add_paragraph(m, style="List Number")
    baslik(b, "İnceleyen uzman", 1, R); en = [5.5, 11.5]; t = tablo(b, ["Bilgi", "Yanıt"], en, Z)
    for m in ("Ad soyad", "Unvan", "Tarih (gün.ay.yıl)"): h = satir(t, en); yaz(h[0], m, True); yaz(h[1], "")
    p = b.add_paragraph("Beklenen uzmanlar: " + ", ".join(A["kim"]) + ". Adın, unvanın ve tarih onayladığın maddelerle birlikte uygulamanın dosyalarına yazılır."); p.paragraph_format.space_before = Pt(6)
    baslik(b, "Önce bunlara bak", 1, R)
    for m in A["oncelik"]: b.add_paragraph(m, style="List Bullet")
    zayif = [x["id"] for x in S["sorular"] if OLCUT in x["kaynak"]]; zk = [x["id"] for x in kart if OLCUT in x["kaynak"]]
    if zayif: b.add_paragraph(f"Güncel bir kaynakla karşılaştırılmayan {len(zayif)} soru ve {len(zk)} kart var. Bunların kaynak satırı kalın yazıldı.", style="List Bullet")
    baslik(b, "Vakalar", 1, R).paragraph_format.page_break_before = True
    b.add_paragraph("Sıra sütununda \"Önce\", olay yerine yaklaşmadan ya da ilk adımda yapılanları; \"Ek\", sırası puanlanmayan işlemleri gösterir. Bar, durumun ne kadar iyi olduğunu 0-100 arasında gösterir. Doğru işlem barı yükseltir, zararlı işlem düşürür.")
    for i, d in enumerate(V):
        p = baslik(b, f"{i + 1}. {d['baslik']}", 2, R); p.paragraph_format.page_break_before = i > 0
        for a_, m in (("Anons", d["anons"]), ("Yer", d["yer"]), ("Kişi", d["kisi"]), ("İlk bakış", d["ilkBakis"]), ("Kaynak", d["kaynak"])): alan(b, a_, m)
        isl = [x for x in d["islemler"] if "zarar" not in x]; zor = sorted([x for x in isl if x.get("sira")], key=lambda x: x["sira"]); on = [x for x in isl if not x.get("sira") and (x.get("disarida") or "yaklasti" in (x.get("etki") or {}).get("ekle", []))]; diger = [x for x in isl if not x.get("sira") and x not in on]
        mz = {m["id"]: m["ad"] for m in d["malzemeler"]}
        baslik(b, "Doğru işlemler ve sırası", 3, R); en = [1.5, 4.9, 5.3, 5.3]; t = tablo(b, ["Sıra", "İşlem", "Oyuncunun gördüğü sonuç", "Gerekçe"], en, Z)
        for x in on + zor + diger:
            h = satir(t, en); yaz(h[0], str(x.get("sira") or ("Önce" if x in on else "Ek"))); yaz(h[1], x["ad"], True)
            if x.get("malzeme"): yaz(h[1], "Malzeme: " + mz.get(x["malzeme"], x["malzeme"]), boy=9, renk="555555", ilk=False)
            if x.get("kosulMesaj"): yaz(h[1], "Yapılamıyorsa: " + x["kosulMesaj"], boy=9, renk="555555", ilk=False)
            yaz(h[2], sonuclar(x)); yaz(h[3], x.get("gerekce") or "")
        za = [x for x in d["islemler"] if "zarar" in x]
        if za:
            baslik(b, "Zararlı işlemler", 3, R); en = [5.6, 9.4, 2]; t = tablo(b, ["İşlem", "Oyuncuya yapılan açıklama", "Bar"], en, Z)
            for x in za: h = satir(t, en); yaz(h[0], x["ad"], True); yaz(h[1], x.get("zararAciklama") or ""); yaz(h[2], str((x.get("zararEtki") or {}).get("bar", "-")))
        if d.get("olaylar"):
            baslik(b, "Kendiliğinden olan gelişmeler", 3, R)
            for x in d["olaylar"]: b.add_paragraph(x["metin"], style="List Bullet")
        baslik(b, "Ölçümlerin alabileceği değerler", 3, R)
        for x in d["olcumler"]: b.add_paragraph(f"{x['ad']}: " + ", ".join(dict.fromkeys(RITIM.get(y["metin"], y["metin"]) if x["id"] == "ritim" else y["metin"] for y in x["degerler"])) + (f" {x['birim']}" if x["birim"] else ""), style="List Bullet")
        q = d["teslim"]; baslik(b, "Vaka sonu sorusu", 3, R); b.add_paragraph(q["soru"]).paragraph_format.keep_with_next = True
        for x in sorted(q["secenekler"], key=lambda x: not x.get("dogru")):
            p = b.add_paragraph(style="List Bullet"); p.add_run(("Doğru: " if x.get("dogru") else "Yanlış: ") + x["metin"]).bold = bool(x.get("dogru")); p.add_run(". " + (x.get("aciklama") or ""))
        baslik(b, "Bu vaka için kararın", 3, R); karar(b, "V:" + d["id"], d, Z)
    def liste(ad, gruplar, on, doldur, bol=True):
        baslik(b, ad, 1, R).paragraph_format.page_break_before = True
        for g_ad, ms in gruplar:
            baslik(b, g_ad, 2, R); en = [2.9, 8.7, 1.8, 3.6]; t = tablo(b, ["Kod", "İçerik", "Karar (U / D)", "Düzeltme ya da not"], en, Z)
            for m in ms:
                h = satir(t, en, bol); yaz(h[0], on + m["id"], boy=9); yaz(h[0], ozet(m), boy=8, renk="777777", ilk=False); doldur(h[1], m)
                yaz(h[1], "Kaynak: " + m["kaynak"], OLCUT in m["kaynak"], 9, "555555", False)
    def soru(h, m):
        yaz(h, m["soru"], True); yaz(h, "Doğru: " + m["dogru"], ilk=False, renk="1F6B45"); yaz(h, "Yanlış: " + " · ".join(m["yanlislar"]), ilk=False); yaz(h, m["aciklama"], ilk=False)
    def kart_(h, m):
        yaz(h, m["baslik"], True); yaz(h, m["ozet"], ilk=False)
        for x in m["bloklar"]:
            yaz(h, x["ad"], True, ilk=False)
            for j, y in enumerate(x["satirlar"]): yaz(h, (f"{j + 1}. " if x.get("tur") == "SIRALI" else "– ") + y.replace("|", ": "), ilk=False)
    def ders_(h, m):
        yaz(h, m["baslik"], True); yaz(h, m["ozet"], ilk=False)
        for x in m["sayfalar"]:
            yaz(h, x["baslik"], True, ilk=False); yaz(h, x["metin"], ilk=False)
            for y in x.get("maddeler", []): yaz(h, "– " + y, ilk=False)
        for a_, l in (("Ders sorusu", m["ara"]), ("Sınav sorusu", m["sinav"])):
            for q in l: yaz(h, f"{a_}: {q['soru']}", True, ilk=False); yaz(h, "Doğru: " + q["dogru"], ilk=False, renk="1F6B45"); yaz(h, "Yanlış: " + " · ".join(q["yanlislar"]), ilk=False); yaz(h, q["aciklama"], ilk=False)
    def av_(h, m):
        yaz(h, f"{m['baslik']}: {m['yer']}", True)
        for t in m["tehlikeler"]: yaz(h, t["ad"], True, ilk=False); yaz(h, t["neden"], ilk=False); yaz(h, "Doğru önlem: " + t["onlem"], ilk=False, renk="1F6B45"); yaz(h, "Yanlış: " + " · ".join(t["yanlislar"]), ilk=False); yaz(h, t["aciklama"], ilk=False)
    if ders: liste("Dersler", [(x["ad"], x["dersler"]) for x in E["bolumler"]], "D:", ders_, bol=False); liste("Tehlike avları", [("Avlar", E["avlar"])], "A:", av_)
    if S["sorular"]: liste("Soru bankası", [(x["ad"], [m for m in S["sorular"] if m["konu"] == x["id"]]) for x in S["konular"]], "S:", soru)
    if kart: liste("Bilgi kartları", [(x["ad"], x["maddeler"]) for x in K["bolumler"]], "K:", kart_)
    for f in b.styles["Title"].element.rPr.findall(qn("w:color")): b.styles["Title"].element.rPr.remove(f)
    b.styles["Title"].font.color.rgb = RGBColor.from_string(R); b.settings.element.find(qn("w:zoom")).set(qn("w:percent"), "100")
    b.save(cikti); print(cikti, len(V), len(S["sorular"]), len(kart), len(ders), len(E["avlar"]))

# ---- aktarma
def aktar(app, dosya, kaydet):
    b = Document(dosya); M = maddeler(app); bilgi = {}; K = []
    for t in b.tables:
        for r in t.rows:
            h = [c.text.strip() for c in r.cells]
            if len(h) == 2: bilgi[h[0]] = h[1]
            m = re.match(r"^([VSKDA]:\w+)\s+([0-9a-f]{6})$", h[0])
            if m: K.append((m[1], m[2], h[-2], h[-1]))
    ad, unvan, tarih = (bilgi.get(x, "") for x in ("Ad soyad", "Unvan", "Tarih (gün.ay.yıl)"))
    onay, duzelt, eski, bos, anlasilmaz = [], [], [], [], []
    for kod, oz, k, notu in K:
        k_ = k.upper().rstrip(".")
        if not k: (duzelt if notu else bos).append((kod, notu))
        elif k_ in ("D", "DÜZELTILSIN", "DÜZELTİLSİN"): duzelt.append((kod, notu))
        elif k_ not in ("U", "UYGUN"): anlasilmaz.append((kod, k))
        elif kod not in M or ozet(M[kod][2]) != oz: eski.append((kod, notu))
        elif notu: duzelt.append((kod, "U yazılmış ama not var: " + notu))
        else: onay.append(kod)
    print(f"Onay: {len(onay)} · Düzeltme ya da not: {len(duzelt)} · İçeriği sonradan değişen: {len(eski)} · Boş: {len(bos)} · Anlaşılmayan: {len(anlasilmaz)}")
    for ad_, l in (("DÜZELT", duzelt), ("DEĞİŞMİŞ", eski), ("ANLAŞILMADI", anlasilmaz)):
        for kod, n in l: print(f"  {ad_} {kod}: {n}")
    if not kaydet: return onay, duzelt
    if not (ad and unvan and re.fullmatch(r"\d{1,2}\.\d{1,2}\.\d{4}", tarih)): sys.exit("Kaydedilmedi: uzmanın adı, unvanı ya da tarihi eksik.")
    g, a, y = tarih.split("."); yazilan = {}
    kaldir = [kod for kod, _ in duzelt if kod in M]
    for kod in onay + kaldir:
        yol = M[kod][0]; d = yazilan.setdefault(yol, oku(yol))
        hedef = d if kod[0] == "V" else next(m for m in (d["sorular"] if kod[0] == "S" else d["avlar"] if kod[0] == "A" else [m for x in d["bolumler"] for m in x["dersler" if kod[0] == "D" else "maddeler"]]) if m["id"] == kod[2:])
        eski_onay = hedef.pop("uzmanOnayi", None)
        if kod in kaldir: continue  # bir uzman düzeltme istediyse önceki onay da düşer
        yeni = dict(ad=ad, unvan=unvan, tarih=f"{y}-{int(a):02}-{int(g):02}")
        if eski_onay and ad not in eski_onay["ad"].split(", "):
            yeni = dict(ad=f"{eski_onay['ad']}, {ad}", unvan=f"{eski_onay['unvan']}, {unvan}", tarih=max(eski_onay["tarih"], yeni["tarih"]))
        hedef["uzmanOnayi"] = yeni
    for yol, d in yazilan.items():
        son = "\n" if open(yol, encoding="utf-8").read().endswith("\n") else ""; open(yol, "w", encoding="utf-8").write(json.dumps(d, ensure_ascii=False, indent=1) + son)
    print("Kaydedildi:", len(onay)); return onay, duzelt

if __name__ == "__main__":
    if len(sys.argv) < 4 or sys.argv[1] not in ("yaz", "aktar") or sys.argv[2] not in AYAR: sys.exit(__doc__)
    dosya_yaz(sys.argv[2], sys.argv[3]) if sys.argv[1] == "yaz" else aktar(sys.argv[2], sys.argv[3], "--kaydet" in sys.argv)
