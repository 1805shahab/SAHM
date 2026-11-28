<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('POST', 'DELETE'));
$id = require_user();
$other = positive_id('id');
if ($id === $other || !public_user($other)) {
    respond(0, 'Choose another existing investor.', array(), 400);
}
if ($method === 'DELETE') {
    sql("DELETE FROM follows WHERE follower_id = $id AND following_id = $other");
    respond(1, 'Unfollowed investor.');
}
sql("INSERT IGNORE INTO follows (follower_id, following_id) VALUES ($id, $other)");
if (mysqli_affected_rows($con) > 0) {
    $user = public_user($id);
    send_notification($other, $user['full_name'] . ' started following you.', 'investor', $id);
}
respond(1, 'Following investor.');
