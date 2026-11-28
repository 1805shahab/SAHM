<?php
require_once __DIR__ . '/market_provider.php';

function refresh_market_prices()
{
    global $con, $marketSyncEnabled, $marketRefreshSeconds, $marketRetrySeconds;
    if (!$marketSyncEnabled) {
        return;
    }
    $state = first_row('SELECT * FROM market_sync WHERE id = 1');
    $now = time();
    if ($state && $now - (int) $state['last_success'] < $marketRefreshSeconds) {
        return;
    }
    // Claim the refresh with an UPDATE so simultaneous app requests do not all fetch it.
    $cutoff = $now - $marketRetrySeconds;
    sql("UPDATE market_sync SET last_attempt = $now WHERE id = 1 AND last_attempt <= $cutoff");
    if (mysqli_affected_rows($con) !== 1) {
        return;
    }
    $quotes = normalize_market_summary(fetch_market_summary());
    $tracked = rows('SELECT symbol FROM stocks');
    $updates = 0;
    mysqli_begin_transaction($con);
    foreach ($tracked as $stock) {
        $symbol = $stock['symbol'];
        if (!isset($quotes[$symbol])) {
            continue;
        }
        $quote = $quotes[$symbol];
        $price = sprintf('%.2F', $quote['price']);
        $change = sprintf('%.2F', $quote['change_percent']);
        sql("UPDATE stocks SET price = $price, change_percent = $change, price_source = 'psx_lens', "
            . 'price_as_of = ' . quoted($quote['as_of']) . ", price_fetched_at = $now, "
            . 'updated_at = CURRENT_TIMESTAMP WHERE symbol = ' . quoted($symbol)
            . " AND (price_source <> 'psx_lens' OR price_as_of <= " . quoted($quote['as_of']) . ')');
        $updates += mysqli_affected_rows($con) > 0 ? 1 : 0;
    }
    if ($updates > 0) {
        sql("UPDATE market_sync SET last_success = $now, last_error = '' WHERE id = 1");
    } else {
        sql("UPDATE market_sync SET last_error = 'Market provider unavailable or returned no usable tracked prices.' WHERE id = 1");
    }
    mysqli_commit($con);
}

function market_info($stocks)
{
    global $marketRefreshSeconds;
    $sessions = array();
    $sampleCount = 0;
    $oldQuote = false;
    foreach ($stocks as $stock) {
        if (($stock['price_source'] ?? 'sample') !== 'psx_lens') {
            $sampleCount++;
        } elseif (!empty($stock['price_as_of'])) {
            $sessions[] = $stock['price_as_of'];
            if (time() - (int) ($stock['price_fetched_at'] ?? 0) >= $marketRefreshSeconds) {
                $oldQuote = true;
            }
        }
    }
    $state = first_row('SELECT * FROM market_sync WHERE id = 1');
    $lastSuccess = $state ? (int) $state['last_success'] : 0;
    $stale = $oldQuote || $lastSuccess === 0 || time() - $lastSuccess >= $marketRefreshSeconds;
    $message = 'No stock prices in this result.';
    $status = 'empty';
    if (count($stocks) > 0 && $sampleCount === count($stocks)) {
        $status = 'sample';
        $message = 'Market data unavailable; showing clearly marked sample prices.';
    } elseif (count($sessions) > 0) {
        sort($sessions);
        $oldest = $sessions[0];
        $newest = $sessions[count($sessions) - 1];
        $period = $oldest === $newest ? $newest : $oldest . ' to ' . $newest;
        $status = $sampleCount > 0 ? 'mixed' : ($stale ? 'cached' : 'delayed');
        $message = ($stale ? 'Saved delayed prices' : 'Delayed session prices')
            . ' | Session: ' . $period . ' | Data by PSX Lens (psxlens.com)';
        if ($sampleCount > 0) {
            $message .= ' | Some stocks still have sample prices.';
        }
    }
    return array('status' => $status, 'message' => $message,
        'provider' => 'PSX Lens', 'attribution' => 'Data by PSX Lens (psxlens.com)',
        'delayed' => true, 'refresh_seconds' => $marketRefreshSeconds,
        'fetched_at' => $lastSuccess > 0 ? gmdate('Y-m-d\TH:i:s\Z', $lastSuccess) : null);
}
