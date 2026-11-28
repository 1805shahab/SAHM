<?php
require_once __DIR__ . '/common/session.php';
require_once __DIR__ . '/common/thesis.php';
allow_methods(array('POST', 'DELETE'));
$id = require_user();
$thesisId = positive_id('thesis_id');
$thesis = visible_thesis($thesisId, $id);
if ($method === 'DELETE') {
    sql("DELETE FROM likes WHERE user_id = $id AND thesis_id = $thesisId");
    respond(1, 'Like removed.');
}
sql("INSERT IGNORE INTO likes (user_id, thesis_id) VALUES ($id, $thesisId)");
if (mysqli_affected_rows($con) > 0 && (int) $thesis['user_id'] !== $id) {
    send_notification($thesis['user_id'], public_user($id)['full_name'] . ' liked your thesis.', 'thesis', $thesisId);
}
respond(1, 'Thesis liked.');
