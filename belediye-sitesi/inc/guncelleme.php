<?php
declare(strict_types=1);

/** SQL dosyasını cümle cümle çalıştırır. */
function sqlCalistir(string $dosya): void
{
    foreach (preg_split('/;\s*(\n|$)/', (string) file_get_contents($dosya)) ?: [] as $s) {
        if (trim($s) !== '') {
            db()->exec($s);
        }
    }
}

/** Örnek içeriği yükler. $turler boşsa hepsi; $tam false ise yalnızca sitenin boş görünmemesi için şart olanlar. */
function ornekYukle(string $sehir, array $turler = [], bool $tam = true): void
{
    $ornek = json_decode((string) file_get_contents(KOK . '/sql/ornek-icerik.json'), true, 16, JSON_THROW_ON_ERROR);
    array_walk_recursive($ornek, function (&$x) use ($sehir): void {
        $x = is_string($x) ? str_replace('Harputova', $sehir, $x) : $x;
    });
    foreach ($ornek as $tur => $liste) {
        if (($turler && !in_array($tur, $turler, true)) || (!$tam && !in_array($tur, ['slider', 'sayfa', 'kesfet'], true))) {
            continue;
        }
        $sirali = !empty(TURLER[$tur]['sirali']);
        // Tarihi aynı olanlar listedeki sırayla görünsün diye tarihli türler sondan başa eklenir
        foreach ($sirali ? $liste : array_reverse($liste) as $i => $x) {
            $slug = $x['slug'] ?? null;
            unset($x['slug']);
            icerikEkle($tur, $x, 1, $sirali ? $i : 0, $slug);
        }
    }
}

/** Eski sürüm veritabanını günceller; tekrar çalıştırmak zararsızdır. */
function veritabaniGuncelle(): void
{
    if (dbSurum() < 3) {
        // CREATE TABLE IF NOT EXISTS: var olan tablolara dokunmaz, yenileri ekler
        sqlCalistir(KOK . '/sql/kurulum-3.sql');
        $kolon = sorgu("SELECT COUNT(*) FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='kullanici' AND column_name='eposta'")->fetchColumn();
        if (!$kolon) {
            db()->exec("ALTER TABLE kullanici ADD COLUMN eposta VARCHAR(100) NOT NULL DEFAULT '', ADD COLUMN sifirlama CHAR(64) NULL, ADD COLUMN sifirlama_son DATETIME NULL");
        }
        db()->beginTransaction();
        try {
            $var = sorgu('SELECT DISTINCT tur FROM icerik')->fetchAll(PDO::FETCH_COLUMN);
            $yeni = array_values(array_diff(array_keys(TURLER), $var, ['haber', 'duyuru', 'etkinlik', 'proje', 'slider', 'ihale', 'hal', 'eczane', 'vefat', 'hayvan']));
            if ($yeni) {
                ornekYukle(ayarlar()['ad'], $yeni);
            }
            sorgu('INSERT INTO surum (no) VALUES (3)');
            db()->commit();
        } catch (Throwable $h) {
            db()->rollBack();
            throw $h;
        }
    }
}
