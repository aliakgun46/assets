# Görsel üretimi

Oyun görselleri Blender 5.3 (Python modülü `bpy`, Cycles) ile bu klasördeki betiklerden üretilir. Yapay zekâ görseli ya da hazır fotoğraf değildir.

1. `pip install bpy numpy pillow` (bpy 5.3, Python 3.13)
2. Veri paketlerini `veri/` içine aç: npm `ara3d-data` 1.4.0 (insan modeli, cilt, saç, kıyafet; MakeHuman, CC0) ve `aframe-enviropacks` 0.10.0 (zemin dokuları; MIT). Işık ortamları bpy ile gelir.
3. `python vaka3d.py ari_sokmasi` · `CIKTI=cikti_s/ python santiye3d.py kazi_gocmesi` · yol sahneleri: `python yol3d.py`, `CIKTI=cikti_s/ python santiye3d.py yol`. İkinci bölüm şantiye vakaları: `CIKTI=cikti_s/ python santiye3d2.py iskele_cokmesi`. Hızlı taslak için sona `-h` ekle.
4. `python isle.py cikti ../../ambulans/src/main/assets/gorsel` kareleri ve malzeme katmanlarını küçültür, dokunma bölgelerini `sahneler.json` dosyasına yazar.

`insan.py` kişi, `parca.py` eşya ve zemin, `ekler.py` tıbbi malzeme, `vaka3d.py`, `santiye3d.py` ve `santiye3d2.py` sahnelerdir.
