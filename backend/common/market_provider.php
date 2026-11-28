<?php
require_once __DIR__ . '/../market_config.php';

// One ordinary HTTPS GET retrieves the latest available session for all tracked stocks.
function fetch_market_summary()
{
    global $marketBaseUrl, $marketApiKey;
    if (!function_exists('curl_init')) {
        return null;
    }
    $headers = array('Accept: application/json');
    if ($marketApiKey !== '') {
        $headers[] = 'Authorization: Bearer ' . $marketApiKey;
    }
    $curl = curl_init(rtrim($marketBaseUrl, '/') . '/v1/market/summary');
    curl_setopt_array($curl, array(
        CURLOPT_RETURNTRANSFER => true,
        CURLOPT_CONNECTTIMEOUT => 3,
        CURLOPT_TIMEOUT => 8,
        CURLOPT_FOLLOWLOCATION => false,
        CURLOPT_SSL_VERIFYPEER => true,
        CURLOPT_SSL_VERIFYHOST => 2,
        CURLOPT_HTTPHEADER => $headers,
        CURLOPT_USERAGENT => 'SAHM-Educational-Project/1.0'
    ));
    $body = curl_exec($curl);
    $status = curl_getinfo($curl, CURLINFO_HTTP_CODE);
    curl_close($curl);
    if ($body === false || $status !== 200 || strlen($body) > 2000000) {
        return null;
    }
    $payload = json_decode($body, true);
    return is_array($payload) ? $payload : null;
}

function normalize_market_summary($payload)
{
    if (!is_array($payload) || !isset($payload['session_date'], $payload['sectors'])
        || !is_string($payload['session_date']) || !is_array($payload['sectors'])) {
        return array();
    }
    $date = DateTime::createFromFormat('!Y-m-d', $payload['session_date']);
    if (!$date || $date->format('Y-m-d') !== $payload['session_date']) {
        return array();
    }
    $quotes = array();
    foreach ($payload['sectors'] as $sector) {
        if (!is_array($sector) || !isset($sector['rows']) || !is_array($sector['rows'])) {
            continue;
        }
        foreach ($sector['rows'] as $row) {
            if (!is_array($row) || !isset($row['symbol'], $row['close'], $row['change_pct'])
                || !is_string($row['symbol']) || !is_numeric($row['close']) || !is_numeric($row['change_pct'])) {
                continue;
            }
            $price = (float) $row['close'];
            $change = (float) $row['change_pct'];
            if (!is_finite($price) || $price < 0.01 || $price >= 10000000000
                || !is_finite($change) || abs($change) >= 1000000) {
                continue;
            }
            $symbol = strtoupper(trim($row['symbol']));
            $quotes[$symbol] = array(
                'price' => round($price, 2),
                'change_percent' => round($change, 2),
                'as_of' => $payload['session_date']
            );
        }
    }
    return $quotes;
}
