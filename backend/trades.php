<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/portfolio.php';
allow_methods(array('GET', 'POST'));
$id = require_user();
if ($method === 'GET') {
    respond(1, 'Trades loaded.', array('trades' => rows("SELECT * FROM trades WHERE user_id = $id ORDER BY trade_date DESC, id DESC")));
}
$clientId = text_value('client_id', 80);
$symbol = stock_symbol();
$side = choice_value('side', array('buy', 'sell'));
$quantity = number_value('quantity', 1, 1000000);
if (floor($quantity) != $quantity) {
    respond(0, 'Quantity must be a whole number.', array(), 400);
}
$quantity = (int) $quantity;
$price = round(number_value('price', 0.01, 10000000), 2);
$fees = round(number_value('fees', 0, 10000000), 2);
$date = text_value('trade_date', 10);
$dateObject = DateTime::createFromFormat('!Y-m-d', $date);
if (!$dateObject || $dateObject->format('Y-m-d') !== $date || $date > date('Y-m-d')) {
    respond(0, 'Use a valid trade date (YYYY-MM-DD), no later than today.', array(), 400);
}

mysqli_begin_transaction($con);
// One user's writes are serialized so two sells cannot spend the same shares.
sql("SELECT id FROM users WHERE id = $id FOR UPDATE");
$existing = first_row("SELECT * FROM trades WHERE user_id = $id AND client_id = " . quoted($clientId));
if ($existing) {
    $same = $existing['symbol'] === $symbol && $existing['side'] === $side
        && (int) $existing['quantity'] === $quantity && (float) $existing['price'] === $price
        && (float) $existing['fees'] === $fees && $existing['trade_date'] === $date;
    if (!$same) {
        mysqli_rollback($con);
        respond(0, 'This request ID already belongs to a different trade.', array(), 409);
    }
    mysqli_commit($con);
    respond(1, 'This trade was already saved.', array('id' => (int) $existing['id']));
}
// Validate the entire dated history, including backdated inserts.
$history = rows("SELECT side, quantity, trade_date, id FROM trades WHERE user_id = $id AND symbol = "
    . quoted($symbol) . ' ORDER BY trade_date, id');
$history[] = array('side' => $side, 'quantity' => $quantity, 'trade_date' => $date, 'id' => PHP_INT_MAX);
usort($history, function ($left, $right) {
    return ($left['trade_date'] <=> $right['trade_date']) ?: ($left['id'] <=> $right['id']);
});
$balance = 0;
foreach ($history as $trade) {
    $balance += $trade['side'] === 'buy' ? (int) $trade['quantity'] : -(int) $trade['quantity'];
    if ($balance < 0) {
        mysqli_rollback($con);
        respond(0, 'This sell would exceed your recorded holdings on its trade date.', array(), 409);
    }
}
sql('INSERT INTO trades (user_id, client_id, symbol, side, quantity, price, fees, trade_date) VALUES ('
    . $id . ', ' . quoted($clientId) . ', ' . quoted($symbol) . ', ' . quoted($side)
    . ", $quantity, $price, $fees, " . quoted($date) . ')');
$tradeId = mysqli_insert_id($con);
mysqli_commit($con);
respond(1, 'Trade recorded.', array('id' => $tradeId), 201);
