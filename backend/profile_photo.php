<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/photo.php';
allow_methods(array('GET', 'POST', 'DELETE'));
$viewer = require_user();

if ($method === 'POST') {
    $encoded = validated_photo($input['image_base64'] ?? '');
    sql('INSERT INTO profile_photos (user_id, image_base64) VALUES (' . $viewer . ', '
        . quoted($encoded) . ') ON DUPLICATE KEY UPDATE image_base64 = VALUES(image_base64)');
    respond(1, 'Profile photo saved.');
}
if ($method === 'DELETE') {
    sql("DELETE FROM profile_photos WHERE user_id = $viewer");
    respond(1, 'Profile photo removed.');
}
$id = isset($input['id']) ? positive_id('id') : $viewer;
if (!first_row("SELECT id FROM users WHERE id = $id")) {
    respond(0, 'Investor not found.', array(), 404);
}
$photo = first_row("SELECT image_base64 FROM profile_photos WHERE user_id = $id");
respond(1, 'Profile photo loaded.', array('image_base64' => $photo ? $photo['image_base64'] : ''));
