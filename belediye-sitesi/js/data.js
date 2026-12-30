/* ------------------------------------------------------------------
   SİTENİN TÜM İÇERİĞİ BU DOSYADA.
   İsim, telefon, haber, proje... değiştirmek için burayı düzenleyin.
   Kişiler, telefonlar, tutarlar ve haberler tamamen KURGUSALDIR.
   img: ['foto adı', sayı]  veya  ['img/foto.jpg']
------------------------------------------------------------------- */
const SITE = {
  ad: 'Harputova', kisa: 'HARPUTOVA', alt: 'BELEDİYESİ', tam: 'Harputova Belediyesi',
  tel: '0000 000 00 00', whatsapp: '0000 000 00 01', masa: '153',
  eposta: 'bilgi@harputova.example', kep: 'harputova@kep.example',
  adres: 'Merkez Mah. Çınar Caddesi No: 1, Harputova',
  baskan: 'Deniz ÖRNEKOĞLU',
  baskanSozu: 'Bu şehrin her sokağında emeğimiz, her çocuğunun gülüşünde sorumluluğumuz var.',
  altbilgi: 'Kurgusal tanıtım sitesi, gerçek bir kurumla ilgisi yoktur.',
  facebook: '', twitter: '', youtube: '', instagram: '', gplay: '', appstore: '', harita: '', borc: '', imar: '', su: 14.5, atiksu: 7.25
};

const HERO = [
  { img: ['img/hero-gece.jpg'], kalin: 'Şehri', ince: 'yeniden keşfet!', href: '#/projeler' },
  { img: ['img/hero-gol.jpg'], kalin: 'Maviyle', ince: 'nefes al!', href: '#/kent-rehberi/gumus-golu' },
  { img: ['img/hero-kale.jpg'], kalin: 'Tarihe', ince: 'dokun!', href: '#/kent-rehberi/yukari-kale' },
  { img: ['img/hero-park.jpg'], kalin: 'Yeşili', ince: 'birlikte büyüt!', href: '#/kent-rehberi/mesire-yerleri' }
];

/* Menü bölümleri: [adres, başlık, ikon] */
const MENU = {
  kurumsal: { ad: 'Kurumsal', tema: 'mavi', items: [
    ['yonetim-semasi', 'Belediye Yönetim Şeması'], ['baskan-yardimcilari', 'Başkan Yardımcıları'], ['meclis-uyeleri', 'Meclis Üyeleri'],
    ['encumen-uyeleri', 'Encümen Üyeleri'], ['komisyonlar', 'Komisyonlar'], ['mudurlukler', 'Müdürlükler'],
    ['eski-baskanlar', 'Eski Başkanlarımız'], ['kurumsal-kimlik', 'Kurumsal Kimlik'], ['kalite', 'Kalite'],
    ['yonetmelikler', 'Yönetmelikler'], ['kvkk', 'KVKK Aydınlatma Metni'], ['kurumsal-eposta', 'Kurumsal Eposta']] },
  baskan: { ad: 'Başkan', tema: 'altin', items: [
    ['ozgecmis', 'Özgeçmişi'], ['mesaj', 'Başkanın Mesajı'], ['fotograflar', 'Başkanın Fotoğrafları'], ['baskanla-fotografiniz', 'Başkanla Fotoğrafınız'], ['baskana-yazin', 'Başkana Yazın']] },
  guncel: { ad: 'Güncel', tema: 'kirmizi', items: [
    ['haberler', 'Haberler', 'news'], ['etkinlikler', 'Etkinlikler', 'event'], ['duyurular', 'Duyurular', 'doc'], ['foto-galeri', 'Foto Galeri', 'photo'], ['video-galeri', 'Video Galeri', 'play'], ['canli-yayin', 'Canlı Yayın', 'cam'], ['anketler', 'Anketler', 'poll']] },
  projeler: { ad: 'Projeler', tema: 'turkuaz', items: [
    ['donem-2019-2024', '2019-2024 Dönemi Tamamlanan'], ['planlanan', 'Planlanan Projeler'], ['tamamlanan', 'Tamamlanan Projeler'], ['devam-eden', 'Devam Eden Projeler'],
    ['ulasim', 'Ulaşımda Harputova Vizyonu'], ['cevre', 'Çevre ve Şehircilikte Harputova Vizyonu'], ['teknoloji', 'Bilim ve Teknolojide Harputova Vizyonu'], ['turizm', 'Tarih ve Turizmde Harputova Vizyonu'], ['sosyal', 'Sosyal Belediyecilikte Harputova Vizyonu'], ['kultur', 'Kültür ve Sanatta Harputova Vizyonu']] },
  'belediye-rehberi': { ad: 'Belediye Rehberi', tema: 'yesil', items: [
    ['su-kanalizasyon', 'Su ve Kanalizasyon', 'water'], ['ulasim-rehberi', 'Ulaşım Rehberi', 'road'], ['emlak-islemleri', 'Emlak İşlemleri', 'estate'], ['cenaze-islemleri', 'Cenaze İşlemleri', 'moon'],
    ['evlendirme-islemleri', 'Evlendirme İşlemleri', 'heart'], ['imar-ruhsat', 'İmar-Ruhsat İşlemleri', 'shield'], ['isyeri-ruhsati', 'İşyeri Açma-Çalışma Ruhsatı', 'shop'], ['tahsilat-noktalari', 'Hizmet-Tahsilat Noktaları', 'pin2'],
    ['beyanname-formlari', 'Beyanname Formları', 'folder'], ['altyapi-koordinasyon', 'Altyapı Koordinasyon Merkezi', 'crane'], ['revizyon-imar', 'Revizyon İmar Planları', 'plan'], ['rehber-yonetmelikler', 'Yönetmelikler', 'doc']] },
  'kent-rehberi': { ad: 'Kent Rehberi', tema: 'mor', items: [
    ['muzeler-360', 'Müzeler 360 Sanal Tur', 'tour'], ['sanal-tur', 'Sanal 360 Tur', 'tour'], ['muzeler', 'Müzeler', 'museum'], ['tarih', 'Tarih', 'history'], ['kultur', 'Kültür', 'culture'], ['turizm', 'Turizm', 'map'],
    ['cografi-yapi', 'Coğrafi Yapı', 'terrain'], ['ilcelerimiz', 'İlçelerimiz', 'pin'], ['ekonomi', 'Ekonomi', 'chart'], ['nufus', 'Nüfus', 'people'], ['muhtarlar', 'Mahalle Muhtarlarımız', 'book'], ['kardes-sehirler', 'Kardeş Şehirlerimiz', 'globe']] },
  'e-belediye': { ad: 'E-Belediye', tema: 'gok', items: [
    ['borc-sorgula', 'Borç Sorgula - Öde', 'pay'], ['otobusum-nerede', 'Otobüsüm Nerede', 'bus'], ['beyaz-masa', 'Beyaz Masa Başvuru', 'headset'], ['bilgi-edinme', 'Bilgi Edinme', 'info'],
    ['meclis-kararlari', 'Meclis Gündem ve Kararları', 'council'], ['ihaleler', 'İhale ve Doğrudan Teminler', 'tender'], ['e-imar', 'E-İmar', 'imar'], ['dijital-kutuphane', 'Dijital Kütüphane', 'library'],
    ['e-sayac', 'E-Sayaç', 'meter'], ['hal-fiyatlari', 'Hal Fiyatları', 'price'], ['vefat-edenler', 'Vefat Edenler', 'moon'], ['mezarlik-bilgi', 'Mezarlık Bilgi Sistemi', 'grave'],
    ['nobetci-eczaneler', 'Nöbetçi Eczaneler', 'pharmacy'], ['hava-durumu', 'Hava Durumu', 'weather'], ['e-devlet', 'e-Devlet Hizmetleri', 'gov'], ['degerlendirin', 'Web Sitemizi Değerlendirin', 'rate'],
    ['hayvan-sahiplenme', 'Evcil Hayvan Sahiplenme', 'paw'], ['afet-yonetimi', 'Afet Yönetimi', 'alert']] },
  yayinlar: { ad: 'Yayınlar', tema: 'mavi', items: [['tum', 'Tüm Yayınlar'], ['faaliyet', 'Faaliyet Raporları'], ['yonetmelik', 'Yönetmelikler'], ['plan', 'Stratejik Planlar'], ['dergi', 'Dergi ve Bültenler']] },
  iletisim: { ad: 'İletişim', tema: 'mavi', items: [['bilgiler', 'İletişim Bilgileri', 'pin'], ['mobil-uygulamalar', 'Mobil Uygulamalar', 'mobile'], ['harita', 'Haritada Gör', 'map'], ['telefon-rehberi', 'Telefon Rehberi', 'book']] }
};

const HABERLER = [
  { id: 'genc-sesler-yari-final', b: '“Genç Sesler” Yarışmasında Yarı Final Heyecanı', t: '25 Aralık 2026', img: ['sahne', 1], m: ['Kültür Müdürlüğü tarafından düzenlenen “Genç Sesler” yarışmasında yarı final gecesi, Çınar Kültür Merkezi’nde yoğun katılımla gerçekleşti.', 'On iki yarışmacının sahne aldığı gecede jüri, altı ismi finale taşıdı. Dinleyici oylarının da hesaba katıldığı değerlendirme salonda heyecanla takip edildi.', 'Büyük final 16 Ocak’ta aynı salonda yapılacak. Katılım ücretsiz, yer sayısı 600 kişiyle sınırlı.'] },
  { id: 'halk-muzigi-geceleri', b: 'Halk Müziği Geceleri Yeniden Başladı', t: '24 Aralık 2026', img: ['sahne', 2], m: ['Kış sezonunun sevilen etkinliği Halk Müziği Geceleri, ilk konseriyle kapılarını açtı.', 'Belediye konservatuvarı topluluğu iki saat boyunca yöresel ezgiler seslendirdi. Konserler mart sonuna kadar her perşembe akşamı sürecek.'] },
  { id: 'yol-yenileme', b: 'Çınar Caddesi’nde Yol Yenileme Çalışmaları Sürüyor', t: '23 Aralık 2026', img: ['yol', 1], m: ['Fen İşleri ekipleri, Çınar Caddesi’nin 3,2 kilometrelik bölümünde altyapı ve asfalt yenileme çalışmalarına devam ediyor.', 'Çalışmanın ilk etabı tamamlandı. İkinci etap boyunca trafik, Göl Bulvarı üzerinden yönlendirilecek.'] },
  { id: 'ogrencilere-rehberlik', b: 'Sınava Hazırlanan Öğrencilere Birebir Rehberlik', t: '22 Aralık 2026', img: ['sinif', 3], m: ['Gençlik Merkezi, üniversite sınavına hazırlanan öğrenciler için ücretsiz birebir rehberlik programını başlattı.', 'Program kapsamında her öğrenciye kişisel çalışma planı hazırlanıyor ve iki haftada bir değerlendirme görüşmesi yapılıyor.'] },
  { id: 'ailece-okuyoruz', b: '“Ailece Okuyoruz” Atölyesi Devam Ediyor', t: '21 Aralık 2026', img: ['sinif', 1], m: ['Şehir Kütüphanesi’nde düzenlenen okuma atölyesinde aileler ve çocuklar aynı kitabı birlikte okuyup tartışıyor.', 'Atölyeye katılmak isteyenler kütüphane danışmasından kayıt yaptırabilir.'] },
  { id: 'vezneler-ek-mesai', b: 'Veznelerde Yıl Sonu Ek Mesai Uygulaması Başladı', t: '20 Aralık 2026', img: ['bina', 1], m: ['Yıl sonu yoğunluğu nedeniyle tahsilat vezneleri 31 Aralık’a kadar hafta içi 20.00’ye, cumartesi günleri 16.00’ya kadar açık olacak.', 'Vatandaşlarımız işlemlerini e-belediye üzerinden de sıra beklemeden yapabilir.'] },
  { id: 'gunes-santrali', b: 'Güneş Enerjisi Santralinde İlk Üretim', t: '18 Aralık 2026', img: ['gunes', 1], m: ['Belediyenin yenilenebilir enerji yatırımı olan güneş santrali deneme üretimine başladı.', 'Santral tam kapasiteye ulaştığında hizmet binalarının elektrik ihtiyacının önemli bir bölümünü karşılayacak.'] },
  { id: 'yeni-otobusler', b: 'Toplu Taşımaya 20 Yeni Otobüs Katıldı', t: '16 Aralık 2026', img: ['otobus', 1], m: ['Alçak tabanlı, klimalı ve engelli erişimine uygun yirmi yeni otobüs hizmete girdi.', 'Yeni araçlar ilk olarak üniversite ve hastane hatlarında çalışacak.'] },
  { id: 'kis-hazirligi', b: 'Kış Hazırlıkları Tamamlandı', t: '14 Aralık 2026', img: ['kayak', 2], m: ['Karla mücadele için 45 araç ve 120 personel 24 saat esasıyla görev yapacak.', 'Vatandaşlar kapanan yolları 153 Beyaz Masa hattından bildirebilir.'] },
  { id: 'park-acilisi', b: 'Çocuklar İçin Yeni Park Açıldı', t: '12 Aralık 2026', img: ['cocuk', 1], m: ['Bahçelievler Mahallesi’nde 14 bin metrekarelik yeni park hizmete açıldı.', 'Parkta engelsiz oyun alanı, yürüyüş yolu ve küçük bir gölet bulunuyor.'] }
];

const DUYURULAR = [
  ['tarife-2027', '2027 Yılı Evsel Atık Tarife Raporu', '26 Aralık 2026', '2027 yılı evsel katı atık toplama tarifesi belediye meclisince kabul edilmiştir. Rapor, bir ay süreyle ilan panosunda askıda kalacaktır.'],
  ['rehberlik-kursu', 'Danışmanlık ve Rehberlik Sertifika Programı', '24 Aralık 2026', 'Sertifika programı kayıtları 15 Ocak’a kadar Gençlik Merkezi’nde yapılacaktır. Kontenjan 40 kişidir.'],
  ['sinav-sonuc', 'Unvan Değişikliği Sınavı Sonuç Duyurusu', '22 Aralık 2026', 'Sınav sonuçları adaylara kurumsal e-posta ile bildirilmiştir. İtirazlar beş iş günü içinde yazılı olarak yapılabilir.'],
  ['metruk-bina', 'Metruk Binalar Hakkında Duyuru', '19 Aralık 2026', 'Tehlike oluşturan metruk yapıların tespiti yapılmıştır. Mal sahiplerinin Yapı Kontrol Müdürlüğü’ne başvurması gerekmektedir.'],
  ['diksiyon', 'Hitabet ve Diksiyon Kursu Başlıyor', '17 Aralık 2026', 'Sekiz haftalık ücretsiz kurs 11 Ocak’ta başlıyor. Başvurular Kültür Merkezi danışmasından alınır.'],
  ['isaret-dili', 'İşaret Dili Kursu Başlıyor', '15 Aralık 2026', 'Temel düzey işaret dili kursu hafta sonu grupları için kayıtlar açılmıştır.'],
  ['su-kesintisi', 'Planlı Su Kesintisi: Göl Mahallesi', '13 Aralık 2026', 'Şebeke bakım çalışması nedeniyle Göl Mahallesi’nde 09.00-15.00 saatleri arasında su verilemeyecektir.'],
  ['ced-duyurusu', 'Çevresel Etki Değerlendirme Süreci Duyurusu', '10 Aralık 2026', 'Geri kazanım tesisi projesi için halkın katılımı toplantısı Belediye Meclis Salonu’nda yapılacaktır.'],
  ['otobus-saat', 'Kış Tarifesi Otobüs Saatleri', '8 Aralık 2026', 'Kış tarifesine geçilmiştir. İlk seferler 06.15, son seferler 23.30’dadır.'],
  ['ihale-sonuc', 'Güneş Santrali İhale Sonuç Bilgi Formu', '5 Aralık 2026', 'İhale sonuç bilgi formu ilgililerin bilgisine sunulmuştur.']
];

const ETKINLIKLER = [
  { id: 'enstruman-kurslari', b: 'Enstrüman Kursları', y: 'Çınar Kültür Merkezi', g: '09', a: 'Ocak', yil: '2027', s: '10.00', img: ['sahne', 4], m: 'Bağlama, gitar, keman ve ritim kursları bahar dönemi için başlıyor. Kayıt ücretsizdir.' },
  { id: 'saglikli-yaslanma', b: 'Sağlıklı Yaşlanma Semineri', y: 'Meclis Salonu, Kat 2', g: '13', a: 'Ocak', yil: '2027', s: '14.00', img: ['sinif', 4], m: 'Uzman konuşmacılarla hafıza sağlığı, beslenme ve hareket üzerine söyleşi.' },
  { id: 'genc-sesler-final', b: '“Genç Sesler” Büyük Final', y: 'Çınar Kültür Merkezi', g: '16', a: 'Ocak', yil: '2027', s: '19.00', img: ['sahne', 5], m: 'Altı finalistin sahne alacağı büyük final gecesi. Giriş ücretsizdir.' },
  { id: 'gezici-tiyatro', b: 'Gezici Tiyatro Her Mahallede', y: 'Bahçelievler Mahalle Konağı', g: '23', a: 'Ocak', yil: '2027', s: '15.00', img: ['sahne', 3], m: 'Çocuk oyunu “Rüzgârın Sakladığı Harita” mahalle mahalle geziyor.' },
  { id: 'kis-senligi', b: 'Kar Tepesi Kış Şenliği', y: 'Kar Tepesi Kayak Merkezi', g: '30', a: 'Ocak', yil: '2027', s: '11.00', img: ['kayak', 3], m: 'Kızak yarışları, kardan heykel atölyesi ve sıcak içecek ikramı.' },
  { id: 'kitap-gunleri', b: 'Harputova Kitap Günleri', y: 'Şehir Kütüphanesi', g: '12', a: 'Şubat', yil: '2027', s: '10.00', img: ['sinif', 2], m: 'Otuz yayınevi, imza günleri ve çocuk atölyeleri.' }
];

/* kat: vizyon başlığı, d: durum */
const PROJELER = [
  ['cinar-kavsak', 'Çınar Kavşağı Projesi', 'ulasim', 'tamamlanan', '5 Ağustos 2025', ['yol', 2], 'Şehrin en yoğun kavşağında alt geçit ve kesintisiz akış düzeni.'],
  ['ulasim-ana-plani', 'Ulaşım Ana Planı', 'ulasim', 'planlanan', '1 Mart 2027', ['otobus', 3], 'Gelecek yirmi yılın toplu taşıma, bisiklet ve yaya ağını kurgulayan plan.'],
  ['gol-seyir-yolu', 'Göl Seyir Yolu', 'ulasim', 'devam-eden', '10 Mayıs 2024', ['gol', 2], 'Göl kıyısı boyunca 11 kilometrelik seyir, yürüyüş ve bisiklet yolu.'],
  ['iklim-eylem', 'İklim Değişikliği Eylem Planı', 'cevre', 'planlanan', '15 Şubat 2027', ['gunes', 2], 'Karbon salımını azaltma hedefleri ve uyum çalışmaları.'],
  ['yerinde-donusum', 'Yerinde Dönüşüm: İstasyon Mahallesi', 'cevre', 'devam-eden', '13 Mayıs 2024', ['santiye', 1], 'Riskli yapıların mahalle dokusunu koruyarak yenilenmesi.'],
  ['millet-parki', 'Kent Ormanı ve Büyük Park', 'cevre', 'tamamlanan', '20 Eylül 2023', ['park', 4], '240 bin metrekarelik yeşil alan, spor sahaları ve gölet.'],
  ['bilim-merkezi', 'Bilim Merkezi ve Gözlemevi', 'teknoloji', 'planlanan', '1 Haziran 2027', ['bina', 2], 'Planetaryum, deney atölyeleri ve halka açık gözlem geceleri.'],
  ['cocuk-akademisi', 'Çocuk Akademisi', 'teknoloji', 'devam-eden', '9 Eylül 2025', ['cocuk', 2], 'Kodlama, robotik ve doğa bilimleri atölyeleri.'],
  ['teleferik', 'Yukarı Kale Teleferik Hattı', 'turizm', 'planlanan', '15 Nisan 2027', ['teleferik', 1], 'Şehir merkezini Yukarı Kale’ye bağlayacak 1,8 kilometrelik hat.'],
  ['antik-bahceler', 'Antik Bahçeler', 'turizm', 'tamamlanan', '3 Ekim 2022', ['cicek', 1], 'Bölgenin eski tarım geleneğini yaşatan tematik bahçeler.'],
  ['mahalle-mutfagi', 'Mahalle Mutfağı', 'sosyal', 'tamamlanan', '11 Kasım 2023', ['carsi', 3], 'Günlük iki bin kişilik sıcak yemek kapasitesi.'],
  ['kadin-emegi', 'Kadın Emeği Pazarı', 'sosyal', 'devam-eden', '8 Mart 2025', ['carsi', 2], 'Ev üreticilerinin ürünlerini doğrudan sattığı kapalı pazar.'],
  ['kultur-merkezi', 'Çınar Kültür Merkezi', 'kultur', 'tamamlanan', '29 Ekim 2023', ['bina', 3], '600 kişilik salon, sergi alanı ve prova odaları.'],
  ['acik-hava-sahnesi', 'Göl Kıyısı Açık Hava Sahnesi', 'kultur', 'devam-eden', '19 Mayıs 2025', ['gol', 3], 'Üç bin kişilik yaz konserleri alanı.']
].map(([id, b, kat, d, t, img, m]) => ({ id, b, kat, d, t, img, m }));
const DURUM = { planlanan: 'Planlanan', tamamlanan: 'Tamamlanan', 'devam-eden': 'Devam Eden' };

/* Keşfet: [adres, ad, slogan, foto, metin] */
const KESFET = [
  ['sanal-tur', 'Sanal 360 Tur', 'Kısa bir şehir turuna çıkmak ister misiniz?', ['sehir', 1], 'Şehrin meydanlarını ve seyir noktalarını bulunduğunuz yerden gezin.'],
  ['yukari-kale', 'Yukarı Kale', 'Taşlara kazınmış bir şehir hikâyesi', ['kale', 2], 'Kayalık tepenin üzerindeki kale, şehrin ilk yerleşim noktası kabul edilir. Surların üzerinden ovanın tamamı görülür; gün batımı için en sevilen yerdir.'],
  ['gumus-golu', 'Gümüş Gölü', 'Dağların arasında saklı mavi', ['gol', 1], 'Berrak suyu ve uzun kumsalıyla yaz aylarının gözdesi. Yelken, kano ve kıyı yürüyüşleri için hazır parkurlar bulunur.'],
  ['ata-baraji', 'Ata Barajı', 'Bölgenin enerji kaynağı', ['baraj', 1], 'Dar bir vadiye kurulan baraj, seyir terasından izlenebilen dolusavaklarıyla ünlüdür.'],
  ['mesire-yerleri', 'Mesire Yerleri', 'Yeşiliyle nefes aldıran duraklar', ['park', 2], 'Şehir içinde ve çevresinde on iki mesire alanı var. Hepsinde piknik masası, çeşme ve oyun alanı bulunur.'],
  ['kar-tepesi', 'Kayak Merkezi', 'Göl manzarasına karşı kar keyfi', ['kayak', 1], 'Kar Tepesi, aralık ortasından mart sonuna kadar altı pistiyle hizmet verir. Şehir merkezinden servis kalkar.'],
  ['saglik-turizmi', 'Sağlık Turizmi', 'Şifalı sular, doğal kaplıcalar', ['kaplica', 1], 'Vadideki doğal kaynaklar yıl boyunca 38-42 derece sıcaklıktadır.'],
  ['alisveris', 'Alışveriş', 'Kahvesiyle, tatlısıyla yöresel lezzetler', ['carsi', 1], 'Eski Kapalı Çarşı’da bakırcılar, kuru yemişçiler ve yöresel tatlılar yan yana.']
];

const REHBER = {
  'su-kanalizasyon': ['Yeni abonelik, abone devri ve arıza bildirimi işlemleri Su ve Kanalizasyon Müdürlüğü tarafından yürütülür.', ['Kimlik belgesi', 'Tapu veya kira sözleşmesi', 'DASK poliçesi', 'Son sayaç endeksi']],
  'emlak-islemleri': ['Emlak ve çevre temizlik vergisi bildirimleri mülkün edinildiği yılın sonuna kadar yapılmalıdır.', ['Emlak vergisi bildirimi', 'Tapu fotokopisi', 'Kimlik belgesi', 'Vekâleten başvurularda vekâletname']],
  'cenaze-islemleri': ['Defin işlemleri 7 gün 24 saat ücretsizdir. 153 hattını aramanız yeterlidir; araç, defin yeri ve taziye çadırı ekiplerimizce sağlanır.', ['Ölüm belgesi', 'Yakının kimlik belgesi', 'Defin yeri tercihi']],
  'evlendirme-islemleri': ['Nikâh başvurusu çiftin birlikte gelmesiyle yapılır. Salon tarihleri iki ay öncesinden ayrılabilir.', ['Kimlik belgeleri', 'Evlenme ehliyet belgesi', 'Sağlık raporu', 'Dörder adet vesikalık fotoğraf']],
  'imar-ruhsat': ['İmar durumu, yapı ruhsatı ve yapı kullanma izin belgesi başvuruları randevuyla alınır.', ['Başvuru dilekçesi', 'Tapu senedi', 'Aplikasyon krokisi', 'Mimari ve statik projeler']],
  'isyeri-ruhsati': ['İşyeri açma ve çalışma ruhsatı, evrakların tamamlanmasından sonra ortalama beş iş günü içinde verilir.', ['Başvuru formu', 'Vergi levhası', 'Kira sözleşmesi veya tapu', 'Yangın yeterlilik raporu', 'Ustalık belgesi (gerekiyorsa)']],
  'altyapi-koordinasyon': ['Kazı izinleri ve kurumlar arası altyapı programı bu merkezden yönetilir.', ['Kazı izin dilekçesi', 'Güzergâh krokisi', 'Trafik düzeni planı', 'Teminat dekontu']]
};

const KENT = {
  tarih: ['sehir', 2, ['Harputova, dağ geçitleri ile ovanın buluştuğu noktada kurulmuş kurgusal bir şehirdir. İlk yerleşimin Yukarı Kale çevresinde başladığı anlatılır.', 'Ticaret yolları geliştikçe şehir ovaya doğru büyümüş, bugünkü meydan ve çarşı bu dönemde şekillenmiştir. İstasyonun açılmasıyla birlikte yeni mahalleler kurulmuştur.']],
  kultur: ['muze', 4, ['Şehrin kültür hayatı kış aylarında halk müziği geceleri, yaz aylarında göl kıyısı konserleriyle sürer.', 'Bakır işçiliği, dokuma ve ahşap oymacılığı Kapalı Çarşı’daki atölyelerde yaşatılır.']],
  turizm: ['kaplica', 2, ['Göl, kale, kayak merkezi ve kaplıcalar aynı gün içinde gezilebilecek mesafededir.', 'Ziyaretçiler meydandaki danışma noktasından ücretsiz harita alabilir.']],
  'cografi-yapi': ['gol', 4, ['Şehir merkezi 1.050 metre yükseklikte geniş bir ovada yer alır. Kuzeyinde Kar Tepesi, güneyinde Gümüş Gölü bulunur.', 'Yazlar sıcak ve kuru, kışlar soğuk ve kar yağışlıdır.']],
  ekonomi: ['carsi', 4, ['Ekonomi tarım, gıda işleme, enerji ve turizme dayanır.', 'Organize sanayi bölgesinde 180 işletme faaliyet göstermektedir.']]
};
const MUZELER = [['Şehir Müzesi', ['muze', 1], 'Şehrin gündelik hayatını anlatan 1.200 parçalık koleksiyon.'], ['Taş Eserler Müzesi', ['muze', 2], 'Kale kazılarından çıkan taş ve seramik eserler.'], ['Basın ve Ses Müzesi', ['muze', 4], 'Eski matbaa makineleri, plaklar ve radyo kayıtları.'], ['Göl ve Doğa Müzesi', ['muze', 3], 'Göl ekosistemi, kuş türleri ve jeoloji salonu.']];
const ILCELER = [['Merkez', 214300], ['Gümüşgöl', 48200], ['Yukarıkale', 26750], ['Karatepe', 19400], ['Çınarlı', 15900], ['Akpınar', 12350]];
const KARDES = [['Mavikent', 'Deniz ve balıkçılık', 2014], ['Taşköprülü', 'Tarihi yapı koruma', 2016], ['Yeşilova Nehri', 'Çevre ve tarım', 2019], ['Kuzey Liman', 'Kültür ve gençlik', 2023]];
const MAHALLELER = ['Merkez', 'Çınar', 'Bahçelievler', 'Göl', 'İstasyon', 'Yukarı Kale', 'Çarşı', 'Üniversite', 'Kaplıca', 'Yeni Mahalle', 'Sanayi', 'Tepebaşı'];

/* Kurgusal isim üreteci */
const ISIM = ['Aylin', 'Barış', 'Ceren', 'Doruk', 'Elif', 'Ferit', 'Gizem', 'Hakan', 'Irmak', 'Kaan', 'Lale', 'Mert', 'Nihan', 'Onur', 'Pelin', 'Rıza', 'Selin', 'Tuna', 'Umut', 'Yasemin'];
const SOY = ['ÖRNEKER', 'KURGUSOY', 'DENEMECİ', 'TASLAKOĞLU', 'ÖRNEKSOY', 'MİSALCİ', 'SANALOĞLU', 'KURMACA', 'TEMSİLCİ', 'NUMUNE', 'ÖRNEKTAŞ', 'KURGUÇ', 'DEMOĞLU'];
const kisi = n => ISIM[(n * 7 + 3) % ISIM.length] + ' ' + SOY[(n * 5 + 1) % SOY.length];

const MUDURLUKLER = {
  '': ['Özel Kalem', 'Hukuk İşleri', 'Rehberlik ve Teftiş Kurulu', 'İnsan Kaynakları ve Eğitim', 'Zabıta'],
  1: ['Basın Yayın ve Halkla İlişkiler', 'Afet İşleri ve Risk Yönetimi', 'Kültür Sanat ve Sosyal İşler', 'Kütüphane', 'Gençlik ve Spor'],
  2: ['İklim Değişikliği ve Sıfır Atık', 'Etüd Proje', 'Kentsel Dönüşüm', 'Fen İşleri', 'İmar ve Şehircilik', 'İtfaiye', 'Su ve Kanalizasyon', 'Yapı Kontrol'],
  3: ['Mali Hizmetler', 'Emlak ve İstimlak', 'Bilgi İşlem', 'Ruhsat ve Denetim', 'Ulaşım Hizmetleri', 'Park ve Bahçeler', 'Veteriner İşleri', 'Mezarlıklar']
};
const KOMISYONLAR = ['Plan ve Bütçe Komisyonu', 'İmar Komisyonu', 'Çevre ve Sağlık Komisyonu', 'Eğitim, Kültür, Gençlik ve Spor Komisyonu', 'Ulaşım Komisyonu', 'Engelliler Komisyonu'];

const ECZANELER = [['Çınar Eczanesi', 'Merkez Mah. Çınar Cad. No: 14 (Meydan karşısı)'], ['Göl Eczanesi', 'Göl Mah. Sahil Cad. No: 82'], ['İstasyon Eczanesi', 'İstasyon Mah. Gar Sok. No: 5'], ['Şifa Pınarı Eczanesi', 'Kaplıca Mah. Hastane Cad. No: 31']].map(e => [...e, '0000 000 00 0' + (e[0].length % 9)]);
const HAVA = [['Bugün', 9, 0, 'weather', 'Parçalı az bulutlu'], ['Pazartesi', 7, -1, 'cloud', 'Çok bulutlu'], ['Salı', 5, -2, 'rain', 'Yağmurlu'], ['Çarşamba', 1, -5, 'snow', 'Kar yağışlı'], ['Perşembe', 3, -6, 'sun', 'Açık']];
const HAL = [['Domates', 'Sebze', 32, 45], ['Salatalık', 'Sebze', 28, 38], ['Patates', 'Sebze', 14, 19], ['Kuru Soğan', 'Sebze', 11, 16], ['Biber (Sivri)', 'Sebze', 48, 65], ['Patlıcan', 'Sebze', 40, 55], ['Ispanak', 'Sebze', 22, 30], ['Havuç', 'Sebze', 15, 22], ['Elma', 'Meyve', 24, 40], ['Portakal', 'Meyve', 18, 28], ['Mandalina', 'Meyve', 20, 32], ['Muz', 'Meyve', 55, 72], ['Nar', 'Meyve', 26, 38], ['Limon', 'Meyve', 22, 34]];
const VEFAT = [...Array(12)].map((_, i) => ({ ad: kisi(i + 40), t: (26 - (i / 5 | 0)) + ' Aralık 2026', yakin: kisi(i + 71) + ' (' + ['Oğlu', 'Kızı', 'Eşi', 'Yeğeni'][i % 4] + ')', yer: ['Merkez Mezarlığı', 'Yukarı Kale Mezarlığı', 'Göl Mezarlığı'][i % 3], taziye: MAHALLELER[(i * 5) % 12] + ' Mahallesi Taziye Evi' }));
const HAYVANLAR = [['Karamel', 'Köpek', 'Dişi, 2 yaş', ['kopek', 1]], ['Duman', 'Kedi', 'Erkek, 1 yaş', ['kedi', 1]], ['Zeytin', 'Kedi', 'Dişi, 8 ay', ['kedi', 2]], ['Paşa', 'Kedi', 'Erkek, 4 yaş', ['kedi', 3]], ['Limon', 'Kedi', 'Erkek, 3 yaş', ['kedi', 4]], ['Fındık', 'Kedi', 'Dişi, 1 yaş', ['kedi', 5]]];
const IHALELER = [['Asfalt Malzemesi Alımı', 'Açık İhale', '12 Ocak 2027', 'Açık'], ['Park Oyun Grupları Yapımı', 'Açık İhale', '18 Ocak 2027', 'Açık'], ['Kırtasiye Malzemesi Alımı', 'Doğrudan Temin', '5 Ocak 2027', 'Açık'], ['Hizmet Binası Çatı Onarımı', 'Açık İhale', '15 Aralık 2026', 'Sonuçlandı'], ['Araç Lastiği Alımı', 'Doğrudan Temin', '8 Aralık 2026', 'Sonuçlandı'], ['Fidan ve Çim Tohumu Alımı', 'Açık İhale', '1 Aralık 2026', 'Sonuçlandı']];
const AYLAR = ['Aralık', 'Kasım', 'Ekim', 'Eylül', 'Ağustos', 'Temmuz', 'Haziran', 'Mayıs'];
const YAYINLAR = [['2025 Yılı Faaliyet Raporu', 'faaliyet', '#0f766e'], ['2024 Yılı Faaliyet Raporu', 'faaliyet', '#8a1538'], ['2025-2029 Stratejik Planı', 'plan', '#1d3f78'], ['Ücret Tarifesi Yönetmeliği', 'yonetmelik', '#64748b'], ['Yenilenebilir Enerji Kitapçığı', 'dergi', '#c2761b'], ['İç Kontrol Değerlendirme Raporu', 'faaliyet', '#16243f'], ['Zabıta Yönetmeliği', 'yonetmelik', '#475569'], ['Ova Dergisi, Kış Sayısı', 'dergi', '#6b3fa0']];
const YONETMELIK = ['Zabıta Müdürlüğü Yönetmeliği', 'Tahsilat Yönetmeliği', 'Kurum Arşiv Yönetmeliği', 'Otopark Yönetmeliği', 'Mezarlıklar Hizmet Yönetmeliği', 'Kent Konseyi Çalışma Yönergesi', 'Pazar Yerleri Yönetmeliği', 'Reklam ve Tabela Yönetmeliği'];
const HATLAR = [['1', 'Üniversite', 'Üniversite - Meydan - Hastane', '#ff7a59'], ['2', 'Göl Sahili', 'Meydan - Göl Bulvarı - Sahil', '#35c4e8'], ['3', 'Çevre Yolu', 'İstasyon - Çevre Yolu - Sanayi', '#8ddc4a'], ['4', 'Bahçelievler', 'Bahçelievler - Çarşı - Meydan', '#ffd23f'], ['5', 'Yukarı Kale', 'Meydan - Tepebaşı - Yukarı Kale', '#c77dff'], ['6', 'Kaplıca', 'Hastane - Kaplıca - Akpınar', '#ff5fa2'], ['7', 'Gece Hattı', 'İstasyon - Meydan - Üniversite', '#7c9cff']];
let ANKET = { soru: 'Şehrimizde önce hangi alana yatırım yapılmalı?', sik: [['Toplu taşıma', 412], ['Park ve yeşil alan', 358], ['Kültür ve sanat', 171], ['Altyapı ve yollar', 509]] };

/* Aşağıdakiler de panelden yönetilir */
const MEDYA = {
  canli: [['Yukarı Kale Seyir Kamerası', ['kale', 2]], ['Meydan Kamerası', ['gece', 1]], ['Göl Sahili Kamerası', ['gol', 1]], ['Kar Tepesi Kamerası', ['kayak', 1]]],
  video: [['Şehrimizden Kareler', ['sehir', 2]], ['Yeni Otobüsler Yola Çıktı', ['otobus', 1]], ['Güneş Santrali Tanıtımı', ['gunes', 1]], ['Halk Müziği Gecesi', ['sahne', 2]]],
  foto: [['Kış Manzaraları', ['kayak', 3]], ['Parklarımız', ['park', 1]], ['Kapalı Çarşı', ['carsi', 1]], ['Bahar Çiçekleri', ['cicek', 2]], ['Göl Kıyısı', ['gol', 2]], ['Gece Işıkları', ['gece', 1]], ['Kış Sporları', ['kayak', 1]], ['Lale Zamanı', ['cicek', 1]]],
  baskan: [['Park açılışı', ['cocuk', 1]], ['Kültür merkezi', ['bina', 3]], ['Şantiye ziyareti', ['santiye', 1]], ['Kütüphane ziyareti', ['sinif', 1]], ['Yeni otobüsler', ['otobus', 1]], ['Çarşı buluşması', ['carsi', 1]]]
};
/* [ad, görev, foto] */
const KADRO = {
  yardimci: [1, 2, 3].map(g => [kisi(100 + g), 'Başkan Yardımcısı']),
  meclis: [...Array(18)].map((_, i) => [kisi(i + 120), 'Meclis Üyesi']),
  encumen: [...Array(5)].map((_, i) => [kisi(i + 120), 'Encümen Üyesi']),
  eski: ['2014 - 2024', '2004 - 2014', '1994 - 2004', '1984 - 1994', '1973 - 1984'].map((d, i) => [kisi(i + 200), d])
};
const KOMISYON = KOMISYONLAR.map((k, i) => [k, [0, 1, 2, 3, 4].map(n => kisi(120 + (i * 5 + n) % 18) + (n ? '' : ' (Başkan)'))]);
/* bagli: 0 başkana, 1-3 başkan yardımcılarına bağlı */
const MUDURLUK = Object.entries(MUDURLUKLER).flatMap(([g, l]) => l.map(m => ({ b: m + ' Müdürlüğü', bagli: +g }))).map((m, i) => ({ ...m, mudur: kisi(i + 1), dahili: String(100 + i), eposta: `birim${i + 1}@harputova.example`, m: `${m.b}, ilgili mevzuat ve stratejik plan doğrultusunda kendi görev alanındaki hizmetleri planlar, yürütür ve denetler. Vatandaş başvurularını Beyaz Masa üzerinden takip eder.` }));
/* [mahalle, muhtar, telefon, afet toplanma alanı] */
const MUHTARLAR = MAHALLELER.map((m, i) => [m, kisi(i + 160), '0000 000 01 ' + (i + 10), i < 8 ? m + [' Parkı', ' İlkokulu Bahçesi', ' Spor Sahası'][i % 3] : '']);
const TAHSILAT = [['Merkez Vezne', 'Hizmet Binası, Giriş Katı', '08.00 - 20.00'], ['Göl Tahsilat', 'Göl Mah. Sahil Cad. No: 12', '08.00 - 17.00'], ['Üniversite Tahsilat', 'Kampüs Kapısı Yanı', '09.00 - 17.00'], ['İstasyon Tahsilat', 'Gar Meydanı No: 3', '08.00 - 17.00']];
/* [ad, dosya] */
const BELGELER = {
  yonetmelik: YONETMELIK.map(x => [x, '']),
  form: ['Emlak Vergisi Bildirimi (Bina)', 'Emlak Vergisi Bildirimi (Arsa)', 'Çevre Temizlik Vergisi Bildirimi', 'İlan ve Reklam Vergisi Beyannamesi', 'Su Aboneliği Başvuru Formu'].map(x => [x, '']),
  plan: ['İstasyon Mahallesi 1/1000 Uygulama Planı', 'Göl Bulvarı Revizyon Planı', 'Kaplıca Turizm Alanı Planı'].map(x => [x, ''])
};
/* [ad, gündem dosyası, karar dosyası] */
const MECLIS = AYLAR.map(a => [`${a} 2026 Meclis Toplantısı`, '', '']);
/* Metin sayfaları: adres => { img, m: paragraflar, l: maddeler } */
const SAYFA = {
  ...Object.fromEntries(Object.entries(KENT).map(([k, x]) => [k, { img: x.slice(0, 2), m: x[2], l: [] }])),
  ...Object.fromEntries(Object.entries(REHBER).map(([k, x]) => [k, { m: [x[0]], l: x[1] }])),
  kalite: { m: ['Hizmet kalitesini ölçmek ve sürekli iyileştirmek için vatandaş memnuniyeti, işlem süresi ve şikâyet çözüm oranı düzenli olarak izlenir.'], l: ['Açık, anlaşılır ve erişilebilir hizmet', 'Başvurulara en geç 15 gün içinde yanıt', 'Çevreye duyarlı çalışma', 'Sürekli eğitim ve gelişim'] },
  kvkk: { m: ['Bu sayfa örnek bir aydınlatma metnidir.', 'Siteyi gerçek bir kurum için kullanacaksanız bu metnin bir hukukçu tarafından hazırlanması gerekir.'], l: [] },
  ozgecmis: { img: ['img/baskan.webp'], m: ['Kurgusal bir karakterdir. Bu şehirde doğdu, ilk ve orta öğrenimini burada tamamladı. Şehir planlama eğitimi aldı.', 'Uzun yıllar yerel yönetimlerde proje yöneticisi olarak çalıştı. 2024 yılında belediye başkanlığına seçildi.', 'Evli ve iki çocuk sahibidir.'], l: [] },
  mesaj: { m: ['Değerli hemşehrilerim,', 'Göreve geldiğimiz ilk günden bu yana tek bir ölçümüz var: Yaptığımız iş günlük hayatınızı kolaylaştırıyor mu? Yolları, parkları, kütüphaneleri ve dijital hizmetleri bu soruyla planlıyoruz.', 'Öneri ve eleştirileriniz bize yol gösteriyor. Beyaz Masa’dan ve bu siteden bize her zaman ulaşabilirsiniz.', 'Sevgi ve saygılarımla,'], l: [] },
  'e-devlet': { m: ['Kurumsal entegrasyon tamamlandığında aşağıdaki hizmetler e-Devlet Kapısı üzerinden sunulabilir.'], l: ['Arsa rayiç değeri sorgulama', 'Sicil bilgileri sorgulama', 'Tahakkuk ve tahsilat bilgileri', 'Beyan bilgileri', 'İmar durumu başvurusu'] },
  'afet-yonetimi': { m: ['Acil durumda 112 Acil Çağrı Merkezi’ni arayın. Afet çantanızda bulunması gerekenler:'], l: ['Kişi başı günlük 4 litre su', 'Dayanıklı yiyecek', 'İlk yardım malzemesi ve düzenli ilaçlar', 'El feneri, pilli radyo ve yedek pil', 'Önemli evrakların kopyası', 'Düdük, battaniye ve yedek kıyafet'] },
  'dijital-kutuphane': { img: ['sinif', 2], m: ['Şehir Kütüphanesi’nde 85 bin basılı, 12 bin dijital eser bulunur. Üyelik ücretsizdir.'], l: [] }
};
