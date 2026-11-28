<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/market.php';
allow_methods(array('GET', 'POST', 'DELETE'));
$id = require_user();
if ($method === 'GET') {
    refresh_market_prices();
    $items = rows("SELECT s.* FROM stocks s INNER JOIN watchlist w ON w.symbol = s.symbol
        WHERE w.user_id = $id ORDER BY s.symbol");
    respond(1, 'Watchlist loaded.', array('stocks' => $items, 'market' => market_info($items)));
}
$symbol = stock_symbol();
if ($method === 'POST') {
    sql('INSERT IGNORE INTO watchlist (user_id, symbol) VALUES (' . $id . ', ' . quoted($symbol) . ')');
    respond(1, 'Added to watchlist.');
}
sql("DELETE FROM watchlist WHERE user_id = $id AND symbol = " . quoted($symbol));
respond(1, 'Removed from watchlist.');
