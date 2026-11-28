<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/market_config.php';
allow_methods(array('GET'));
require_user();
$symbol = stock_symbol();
$period = isset($input['period']) ? choice_value('period', array('1M', '3M', '1Y')) : '1M';
$sync = first_row('SELECT * FROM history_sync WHERE symbol = ' . quoted($symbol));
$now = time();
$failed = false;
if ($marketSyncEnabled && (!$sync || $now - (int) $sync['last_attempt'] >= 300)) {
    sql('INSERT INTO history_sync (symbol, last_attempt) VALUES (' . quoted($symbol) . ", $now)
        ON DUPLICATE KEY UPDATE last_attempt = $now");
    $headers = array('Accept: application/json');
    if ($marketApiKey !== '') {
        $headers[] = 'Authorization: Bearer ' . $marketApiKey;
    }
    $curl = curl_init(rtrim($marketBaseUrl, '/') . '/v1/prices/' . rawurlencode($symbol) . '?limit=250');
    curl_setopt_array($curl, array(CURLOPT_RETURNTRANSFER => true, CURLOPT_CONNECTTIMEOUT => 3,
        CURLOPT_TIMEOUT => 8, CURLOPT_SSL_VERIFYPEER => true, CURLOPT_SSL_VERIFYHOST => 2,
        CURLOPT_HTTPHEADER => $headers, CURLOPT_USERAGENT => 'SAHM-Educational-Project/1.0'));
    $body = curl_exec($curl);
    $status = curl_getinfo($curl, CURLINFO_HTTP_CODE);
    curl_close($curl);
    $payload = $status === 200 && is_string($body) && strlen($body) < 2000000 ? json_decode($body, true) : null;
    $valid = array();
    if (is_array($payload) && ($payload['symbol'] ?? '') === $symbol && isset($payload['data']) && is_array($payload['data'])) {
        foreach (array_slice($payload['data'], -250) as $bar) {
            $date = $bar['date'] ?? '';
            $parsed = is_string($date) ? DateTime::createFromFormat('!Y-m-d', $date) : false;
            $close = $bar['close'] ?? null;
            if (!$parsed || $parsed->format('Y-m-d') !== $date || !is_numeric($close)
                || !is_finite((float) $close) || $close <= 0 || $close >= 10000000000) {
                continue;
            }
            if (!is_numeric($bar['open'] ?? null) || $bar['open'] <= 0) {
                continue;
            }
            $open = (float) $bar['open'];
            $known = is_numeric($bar['high'] ?? null) && is_numeric($bar['low'] ?? null) ? 1 : 0;
            $high = is_numeric($bar['high'] ?? null) ? (float) $bar['high'] : max($open, $close);
            $low = is_numeric($bar['low'] ?? null) ? (float) $bar['low'] : min($open, $close);
            if (!is_finite($open) || !is_finite($high) || !is_finite($low) || $low <= 0
                || $high >= 10000000000 || $high < max($open, $close) || $low > min($open, $close)) {
                continue;
            }
            $volume = is_numeric($bar['volume'] ?? null) ? max(0, min(1000000000000, (int) $bar['volume'])) : 'NULL';
            $valid[] = array($date, $open, $high, $low, (float) $close, $volume, $known);
        }
    }
    if (count($valid) > 0) {
        foreach ($valid as $bar) {
            sql('INSERT INTO price_history (symbol, trade_date, open_price, high_price, low_price, close_price, volume, range_known) VALUES (' . quoted($symbol) . ', ' . quoted($bar[0]) . ', '
                . implode(', ', array_slice($bar, 1)) . ') ON DUPLICATE KEY UPDATE open_price = VALUES(open_price),
                high_price = VALUES(high_price), low_price = VALUES(low_price), close_price = VALUES(close_price), volume = VALUES(volume), range_known = VALUES(range_known)');
        }
        sql("UPDATE history_sync SET last_success = $now WHERE symbol = " . quoted($symbol));
    } else {
        $failed = true;
    }
}
$days = array('1M' => 31, '3M' => 93, '1Y' => 366)[$period];
$latest = first_row('SELECT MAX(trade_date) AS date FROM price_history WHERE symbol = ' . quoted($symbol));
$bars = array();
if ($latest['date']) {
    $rows = sql('SELECT trade_date AS date, open_price AS open, high_price AS high, low_price AS low,
        close_price AS close, volume, range_known FROM price_history WHERE symbol = ' . quoted($symbol)
        . ' AND trade_date >= DATE_SUB(' . quoted($latest['date']) . ", INTERVAL $days DAY) ORDER BY trade_date ASC");
    while ($row = mysqli_fetch_assoc($rows)) {
        $bars[] = $row;
    }
}
respond(1, count($bars) ? 'Price history loaded.' : 'No price history available.', array('symbol' => $symbol,
    'period' => $period, 'bars' => $bars, 'cached' => $failed,
    'note' => 'Daily prices, not live ticks. Gaps are shown without invented sessions. Prices are unadjusted.',
    'attribution' => 'Data by PSX Lens (psxlens.com)'));
