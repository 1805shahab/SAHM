<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/market.php';
require_once __DIR__ . '/common/portfolio.php';
allow_methods(array('GET'));
$viewer = require_user();
$owner = isset($input['id']) ? positive_id('id') : $viewer;
if (!can_view_positions($viewer, $owner)) {
    respond(0, 'This investor has restricted access to their positions.', array(), 403);
}
refresh_market_prices();
$data = portfolio_data($owner);
$symbols = array();
foreach ($data['positions'] as $position) {
    $symbols[] = quoted($position['symbol']);
}
$heldStocks = count($symbols) > 0
    ? rows('SELECT * FROM stocks WHERE symbol IN (' . implode(',', $symbols) . ')') : array();
$data['market'] = market_info($heldStocks);
respond(1, 'Portfolio calculated from recorded trades and available stock prices.', $data);
