<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/thesis.php';
allow_methods(array('GET', 'POST'));
$id = require_user();
$thesisId = positive_id('thesis_id');
$thesis = visible_thesis($thesisId, $id);
if ($method === 'GET') {
    $comments = rows("SELECT c.id, c.body, c.created_at, u.full_name FROM comments c
        INNER JOIN users u ON u.id = c.user_id WHERE thesis_id = $thesisId ORDER BY c.id LIMIT 200");
    respond(1, 'Comments loaded.', array('comments' => $comments));
}
$body = text_value('body', 1000);
sql('INSERT INTO comments (user_id, thesis_id, body) VALUES (' . $id . ", $thesisId, " . quoted($body) . ')');
if ((int) $thesis['user_id'] !== $id) {
    send_notification($thesis['user_id'], public_user($id)['full_name'] . ' commented on your thesis.', 'thesis', $thesisId);
}
respond(1, 'Comment added.', array(), 201);
