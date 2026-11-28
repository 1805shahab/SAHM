<?php
require_once __DIR__ . '/../common/session.php';
allow_methods(array('PUT'));
$id = require_user();
$old = password_value('old_password');
$new = password_value('new_password');
$user = first_row("SELECT password_hash FROM users WHERE id = $id");
if (!password_verify($old, $user['password_hash'])) {
    respond(0, 'Current password is incorrect.', array(), 400);
}
if (strlen($new) < 8) {
    respond(0, 'New password must have at least 8 characters.', array(), 400);
}
sql('UPDATE users SET password_hash = ' . quoted(password_hash($new, PASSWORD_DEFAULT)) . " WHERE id = $id");
respond(1, 'Password changed.');
