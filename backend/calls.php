<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('GET', 'POST'));
$id = require_user();
if ($method === 'GET') {
    $items = rows("SELECT c.*, u.full_name FROM calls c INNER JOIN users u ON u.id = c.user_id
        WHERE c.visibility = 'public' OR c.user_id = $id ORDER BY c.id DESC LIMIT 100");
    respond(1, 'Recorded calls loaded.', array('calls' => $items));
}
$symbol = stock_symbol();
$entry = round(number_value('entry_price', 0.01, 10000000), 2);
$target = round(number_value('target_price', 0.01, 10000000), 2);
$stop = round(number_value('stop_price', 0.01, 10000000), 2);
$visibility = choice_value('visibility', array('public', 'private'));
if ($target <= $entry || $stop >= $entry) {
    respond(0, 'Long-only calls need target > entry and stop < entry.', array(), 400);
}
sql('INSERT INTO calls (user_id, symbol, entry_price, target_price, stop_price, visibility) VALUES ('
    . $id . ', ' . quoted($symbol) . ", $entry, $target, $stop, " . quoted($visibility) . ')');
respond(1, 'Call recorded. No real trade was placed.', array('id' => mysqli_insert_id($con)), 201);
