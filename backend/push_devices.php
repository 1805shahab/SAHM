<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('POST', 'DELETE'));
$user = require_user();
$installation = text_value('installation_id', 80);
if (!preg_match('/^[a-zA-Z0-9-]{20,80}$/', $installation)) {
    respond(0, 'Invalid installation ID.', array(), 400);
}
if ($method === 'DELETE') {
    sql('DELETE FROM push_devices WHERE installation_id = ' . quoted($installation) . " AND user_id = $user");
    respond(1, 'This device is disconnected from push alerts.');
}
$token = text_value('token', 4096);
if (strlen($token) < 40 || preg_match('/\s/', $token)) {
    respond(0, 'Invalid notification token.', array(), 400);
}
$hash = hash('sha256', $token);
sql('DELETE FROM push_devices WHERE token_hash = ' . quoted($hash));
sql('INSERT INTO push_devices (installation_id, user_id, token_hash, token) VALUES ('
    . quoted($installation) . ", $user, " . quoted($hash) . ', ' . quoted($token)
    . ') ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), token_hash = VALUES(token_hash), token = VALUES(token)');
respond(1, 'Device connected for push alerts.');
