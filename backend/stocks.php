<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/market.php';
allow_methods(array('GET'));
require_user();
refresh_market_prices();
$where = '1 = 1';
if (!empty($input['symbol'])) {
    $where = 'symbol = ' . quoted(strtoupper(text_value('symbol', 12)));
} elseif (!empty($input['q'])) {
    $q = quoted('%' . text_value('q', 80) . '%');
    $where = "(symbol LIKE $q OR name LIKE $q)";
}
if (!empty($input['sector']) && $input['sector'] !== 'All') {
    $where .= ' AND sector = ' . quoted(text_value('sector', 40));
}
$order = 'change_percent DESC';
if (isset($input['sort']) && $input['sort'] === 'losers') {
    $order = 'change_percent ASC';
}
$items = rows("SELECT * FROM stocks WHERE $where ORDER BY $order, symbol LIMIT 100");
respond(1, 'Stock prices loaded.', array('stocks' => $items, 'market' => market_info($items)));
