<?php
// A running weighted-average cost is used, including recorded fees.
// This is a classroom portfolio recorder, not a brokerage account.
function portfolio_data($userId)
{
    $trades = rows("SELECT t.*, s.name, s.price AS current_price FROM trades t
        INNER JOIN stocks s ON s.symbol = t.symbol WHERE t.user_id = $userId
        ORDER BY t.trade_date, t.id");
    $positions = array();
    $realized = 0.0;
    foreach ($trades as $trade) {
        $symbol = $trade['symbol'];
        if (!isset($positions[$symbol])) {
            $positions[$symbol] = array('symbol' => $symbol, 'name' => $trade['name'],
                'quantity' => 0, 'cost' => 0.0, 'price' => (float) $trade['current_price']);
        }
        $quantity = (int) $trade['quantity'];
        $amount = $quantity * (float) $trade['price'];
        if ($trade['side'] === 'buy') {
            $positions[$symbol]['quantity'] += $quantity;
            $positions[$symbol]['cost'] += $amount + (float) $trade['fees'];
        } else {
            $average = $positions[$symbol]['quantity'] > 0
                ? $positions[$symbol]['cost'] / $positions[$symbol]['quantity'] : 0;
            $realized += $amount - (float) $trade['fees'] - $average * $quantity;
            $positions[$symbol]['quantity'] -= $quantity;
            $positions[$symbol]['cost'] -= $average * $quantity;
        }
    }
    $items = array();
    $total = 0.0;
    $cost = 0.0;
    foreach ($positions as $position) {
        if ($position['quantity'] <= 0) {
            continue;
        }
        $position['value'] = round($position['quantity'] * $position['price'], 2);
        $position['average_price'] = round($position['cost'] / $position['quantity'], 2);
        $position['profit'] = round($position['value'] - $position['cost'], 2);
        $position['return_percent'] = $position['cost'] > 0
            ? round(100 * $position['profit'] / $position['cost'], 2) : 0;
        $total += $position['value'];
        $cost += $position['cost'];
        $items[] = $position;
    }
    return array('positions' => $items, 'value' => round($total, 2),
        'cost' => round($cost, 2), 'profit' => round($total - $cost, 2),
        'realized_profit' => round($realized, 2),
        'return_percent' => $cost > 0 ? round(100 * ($total - $cost) / $cost, 2) : 0);
}

function can_view_positions($viewer, $owner)
{
    if ($viewer === $owner) {
        return true;
    }
    $row = first_row("SELECT positions_visibility FROM users WHERE id = $owner");
    if (!$row) {
        return false;
    }
    if ($row['positions_visibility'] === 'public') {
        return true;
    }
    return $row['positions_visibility'] === 'followers'
        && first_row("SELECT follower_id FROM follows WHERE follower_id = $viewer AND following_id = $owner");
}
