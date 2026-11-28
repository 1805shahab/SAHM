<?php
require_once __DIR__ . '/../common/session.php';
allow_methods(array('POST'));
if (isset($_SESSION['user_id'], $input['installation_id']) && is_string($input['installation_id'])) {
    $user = (int) $_SESSION['user_id'];
    sql('DELETE FROM push_devices WHERE installation_id = ' . quoted($input['installation_id']) . " AND user_id = $user");
}
$_SESSION = array();
session_destroy();
respond(1, 'Logged out.');
