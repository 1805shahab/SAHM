<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('GET', 'PUT'));
$viewer = require_user();

if ($method === 'PUT') {
    $name = text_value('full_name', 80);
    $handle = strtolower(ltrim(text_value('handle', 30), '@'));
    if (!preg_match('/^[a-z0-9_]{3,30}$/', $handle)) {
        respond(0, 'Handle must have 3-30 letters, numbers or underscores.', array(), 400);
    }
    if (first_row('SELECT id FROM users WHERE handle = ' . quoted($handle) . " AND id <> $viewer")) {
        respond(0, 'This handle is already taken.', array(), 409);
    }
    $bio = text_value('bio', 160, false);
    $city = text_value('city', 80, false);
    $style = text_value('investing_style', 100, false);
    sql('UPDATE users SET full_name = ' . quoted($name) . ', handle = ' . quoted($handle)
        . ', bio = ' . quoted($bio) . ', city = ' . quoted($city)
        . ', investing_style = ' . quoted($style) . " WHERE id = $viewer");
    respond(1, 'Profile saved.', array('user' => public_user($viewer)));
}

$id = isset($input['id']) ? positive_id('id') : $viewer;
$user = public_user($id);
if (!$user) {
    respond(0, 'Investor not found.', array(), 404);
}
if ($id === $viewer) {
    $private = first_row("SELECT email FROM users WHERE id = $id");
    $user['email'] = $private['email'];
}
$user['is_following'] = first_row("SELECT follower_id FROM follows WHERE follower_id = $viewer AND following_id = $id") ? 1 : 0;
respond(1, 'Profile loaded.', array('user' => $user));
