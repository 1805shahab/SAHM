<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('GET'));
require_user();
$where = '1 = 1';
if (!empty($input['q'])) {
    $q = quoted('%' . text_value('q', 80) . '%');
    $where = "(full_name LIKE $q OR handle LIKE $q)";
}
$items = rows("SELECT id, full_name, handle, bio, city,
    (SELECT COUNT(*) FROM follows WHERE following_id = users.id) AS followers
    FROM users WHERE $where ORDER BY followers DESC, id DESC LIMIT 100");
respond(1, 'Investors loaded. Ranked by follower count.', array('investors' => $items));
