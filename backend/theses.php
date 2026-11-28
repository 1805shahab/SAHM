<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/thesis.php';
allow_methods(array('GET', 'POST', 'PUT', 'DELETE'));
$id = require_user();
if ($method === 'GET') {
    if (isset($input['id'])) {
        respond(1, 'Thesis loaded.', array('thesis' => visible_thesis(positive_id('id'), $id)));
    }
    $where = "(t.visibility = 'public' OR t.user_id = $id)";
    if (isset($input['mine']) && $input['mine'] === '1') {
        $where .= " AND t.user_id = $id";
    }
    if (!empty($input['q'])) {
        $q = quoted('%' . text_value('q', 80) . '%');
        $where .= " AND (t.title LIKE $q OR t.symbol LIKE $q)";
    }
    $items = rows("SELECT t.*, u.full_name, u.handle FROM theses t INNER JOIN users u ON u.id = t.user_id
        WHERE $where ORDER BY t.id DESC LIMIT 100");
    respond(1, 'Theses loaded.', array('theses' => $items));
}
if ($method === 'DELETE') {
    $thesisId = positive_id('id');
    $item = visible_thesis($thesisId, $id);
    if ((int) $item['user_id'] !== $id) {
        respond(0, 'You can only delete your own thesis.', array(), 403);
    }
    sql("DELETE FROM theses WHERE id = $thesisId AND user_id = $id");
    respond(1, 'Thesis deleted.');
}
$symbol = stock_symbol();
$title = text_value('title', 180);
$body = text_value('body', 10000);
$sentiment = choice_value('sentiment', array('bullish', 'bearish'));
$visibility = choice_value('visibility', array('public', 'private'));
$values = 'symbol = ' . quoted($symbol) . ', title = ' . quoted($title)
    . ', body = ' . quoted($body) . ', sentiment = ' . quoted($sentiment)
    . ', visibility = ' . quoted($visibility);
if ($method === 'PUT') {
    $thesisId = positive_id('id');
    $item = visible_thesis($thesisId, $id);
    if ((int) $item['user_id'] !== $id) {
        respond(0, 'You can only edit your own thesis.', array(), 403);
    }
    sql("UPDATE theses SET $values WHERE id = $thesisId AND user_id = $id");
    respond(1, 'Thesis updated.', array('id' => $thesisId));
}
sql("INSERT INTO theses SET user_id = $id, $values");
$thesisId = mysqli_insert_id($con);
if ($visibility === 'public') {
    $followers = rows("SELECT follower_id FROM follows WHERE following_id = $id");
    $user = public_user($id);
    foreach ($followers as $follower) {
        send_notification($follower['follower_id'], $user['full_name'] . ' published: ' . $title, 'thesis', $thesisId);
    }
}
respond(1, 'Thesis published.', array('id' => $thesisId), 201);
