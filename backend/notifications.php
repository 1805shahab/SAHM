<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('GET', 'PUT'));
$id = require_user();
if ($method === 'PUT') {
    sql("UPDATE notifications SET is_read = 1 WHERE user_id = $id");
    respond(1, 'Notifications marked read.');
}
respond(1, 'In-app notifications loaded.', array('notifications' => rows(
    "SELECT * FROM notifications WHERE user_id = $id ORDER BY id DESC LIMIT 100"
)));
