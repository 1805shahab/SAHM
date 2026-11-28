<?php
require_once __DIR__ . '/../common/session.php';
allow_methods(array('POST'));
$email = strtolower(text_value('email', 120));
$password = password_value('password');
$user = first_row('SELECT id, password_hash FROM users WHERE email = ' . quoted($email));
if (!$user || !password_verify($password, $user['password_hash'])) {
    respond(0, 'Email or password is incorrect.', array(), 401);
}
session_regenerate_id(true);
$_SESSION['user_id'] = (int) $user['id'];
respond(1, 'Logged in.', array('user' => public_user((int) $user['id']), 'session_id' => session_id()));
