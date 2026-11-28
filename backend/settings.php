<?php
require_once __DIR__ . '/common/session.php';
allow_methods(array('GET', 'PUT'));
$id = require_user();
if ($method === 'PUT') {
    $visibility = choice_value('positions_visibility', array('public', 'followers', 'private'));
    $alerts = choice_value('in_app_alerts', array('0', '1'));
    $push = isset($input['push_enabled']) ? choice_value('push_enabled', array('0', '1')) : null;
    if ($push !== null) {
        sql("UPDATE users SET push_enabled = $push WHERE id = $id");
    }
    sql('UPDATE users SET positions_visibility = ' . quoted($visibility) . ", in_app_alerts = $alerts WHERE id = $id");
}
respond(1, 'Settings loaded.', first_row("SELECT positions_visibility, in_app_alerts, push_enabled FROM users WHERE id = $id"));
