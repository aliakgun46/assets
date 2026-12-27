<?php
declare(strict_types=1);

/* Hava durumu: konum girildiyse Open-Meteo'dan (saatte en çok bir kez), yoksa panelden elle. */
const HAVA_KODLARI = [ // WMO kodunun üst sınırı => [simge, açıklama]
    0 => ['sun', 'Açık'], 1 => ['sun', 'Az bulutlu'], 2 => ['weather', 'Parçalı bulutlu'], 3 => ['cloud', 'Çok bulutlu'], 48 => ['cloud', 'Sisli'],
    57 => ['rain', 'Çisenti'], 67 => ['rain', 'Yağmurlu'], 77 => ['snow', 'Kar yağışlı'], 82 => ['rain', 'Sağanak yağışlı'], 86 => ['snow', 'Kar sağanağı'], 99 => ['rain', 'Gök gürültülü'],
];
const GUNLER = ['Pazar', 'Pazartesi', 'Salı', 'Çarşamba', 'Perşembe', 'Cuma', 'Cumartesi'];

function gunAdi(string $t): string
{
    return $t === date('Y-m-d') ? 'Bugün' : GUNLER[(int) date('w', (int) strtotime($t))];
}

/** Servisin yanıtını [[tarih, en yüksek, en düşük, simge, açıklama], ...] yapar; bozuksa boş. */
function havaCoz(string $json): array
{
    $g = json_decode($json, true)['daily'] ?? null;
    $r = [];
    foreach (is_array($g['time'] ?? null) ? $g['time'] : [] as $i => $t) {
        $k = $g['weather_code'][$i] ?? null;
        $y = $g['temperature_2m_max'][$i] ?? null;
        $d = $g['temperature_2m_min'][$i] ?? null;
        if (!is_string($t) || !tarihGecerli($t) || !is_numeric($k) || !is_numeric($y) || !is_numeric($d)) {
            continue;
        }
        foreach (HAVA_KODLARI as $sinir => $s) {
            if ($k <= $sinir) {
                $r[] = [$t, (int) round((float) $y), (int) round((float) $d), $s[0], $s[1]];
                break;
            }
        }
    }
    return $r;
}

function havaGetir(array $ayar): array
{
    $en = $ayar['enlem'] ?? '';
    $boy = $ayar['boylam'] ?? '';
    if ($en === '' || $boy === '') {
        return [];
    }
    $c = json_decode($ayar['hava_onbellek'] ?? '', true) ?: [];
    if (($c['yer'] ?? '') !== "$en,$boy") {
        $c = ['yer' => "$en,$boy", 'zaman' => 0, 'gun' => []];
    }
    if (time() - $c['zaman'] > 3600) {
        // Önce zaman yazılır: servis yanıt vermezse her ziyaretçi ayrı ayrı beklemesin, 10 dakika sonra yeniden denensin
        $c['zaman'] = time() - 3000;
        ayarYaz(['hava_onbellek' => json_encode($c, JSON_UNESCAPED_UNICODE)]);
        $u = 'https://api.open-meteo.com/v1/forecast?' . http_build_query(['latitude' => $en, 'longitude' => $boy, 'daily' => 'weather_code,temperature_2m_max,temperature_2m_min', 'timezone' => 'Europe/Istanbul', 'forecast_days' => 6]);
        if (function_exists('curl_init')) { // birçok hostingde allow_url_fopen kapalı
            $ch = curl_init($u);
            curl_setopt_array($ch, [CURLOPT_RETURNTRANSFER => true, CURLOPT_TIMEOUT => 3, CURLOPT_PROTOCOLS => CURLPROTO_HTTPS]);
            $b = curl_exec($ch);
        } else {
            $b = @file_get_contents($u, false, stream_context_create(['http' => ['timeout' => 3, 'follow_location' => 0]]));
        }
        $g = is_string($b) ? havaCoz($b) : [];
        if ($g) {
            $c = ['yer' => "$en,$boy", 'zaman' => time(), 'gun' => $g];
            ayarYaz(['hava_onbellek' => json_encode($c, JSON_UNESCAPED_UNICODE)]);
        }
    }
    return $c['gun'];
}

/** Sitenin beklediği biçim; bugünden önceki günler atlanır. */
function havaSite(array $gunler): array
{
    $g = array_filter($gunler, fn ($x) => $x[0] >= date('Y-m-d'));
    return array_map(fn ($x) => [gunAdi($x[0]), $x[1], $x[2], $x[3], $x[4]], array_slice(array_values($g), 0, 5));
}
