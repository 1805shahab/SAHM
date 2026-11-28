<?php
require_once __DIR__ . '/../common/session.php';
allow_methods(array('POST'));

$name = text_value('full_name', 80);
$email = strtolower(text_value('email', 120));
$password = password_value('password');
if (!filter_var($email, FILTER_VALIDATE_EMAIL)) {
    respond(0, 'Enter a valid email address.', array(), 400);
}
if (strlen($password) < 8) {
    respond(0, 'Password must have at least 8 characters.', array(), 400);
}
if (first_row('SELECT id FROM users WHERE email = ' . quoted($email))) {
    respond(0, 'This email is already registered.', array(), 409);
}
// password_hash/password_verify avoid storing readable passwords.
$hash = password_hash($password, PASSWORD_DEFAULT);
sql('INSERT INTO users (full_name, email, password_hash) VALUES ('
    . quoted($name) . ', ' . quoted($email) . ', ' . quoted($hash) . ')');
$id = mysqli_insert_id($con);
sql("UPDATE users SET handle = 'investor_$id' WHERE id = $id");
session_regenerate_id(true);
$_SESSION['user_id'] = $id;
respond(1, 'Account created.', array('user' => public_user($id), 'session_id' => session_id()), 201);
