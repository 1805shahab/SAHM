<?php
require_once __DIR__ . '/request.php';

// A normal PHP session remembers the signed-in user on the server.
ini_set('session.use_strict_mode', '1');
session_name('SAHMSESSID');
session_set_cookie_params(array(
    'httponly' => true,
    'samesite' => 'Strict',
    'secure' => !empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off'
));
session_start();

function require_user()
{
    if (!isset($_SESSION['user_id'])) {
        respond(0, 'Please log in.', array(), 401);
    }
    $id = (int) $_SESSION['user_id'];
    if (!first_row("SELECT id FROM users WHERE id = $id")) {
        respond(0, 'Please log in again.', array(), 401);
    }
    return $id;
}

function public_user($id)
{
    return first_row("SELECT id, full_name, handle, bio, city, investing_style,
        (SELECT COUNT(*) FROM follows WHERE following_id = users.id) AS followers,
        (SELECT COUNT(*) FROM follows WHERE follower_id = users.id) AS following,
        (SELECT COUNT(*) FROM theses WHERE user_id = users.id AND visibility = 'public') AS thesis_count
        FROM users WHERE id = $id");
}

function send_notification($userId, $message, $screen = 'feed', $itemId = 0)
{
    global $con;
    $userId = (int) $userId;
    $itemId = (int) $itemId;
    $settings = first_row("SELECT in_app_alerts FROM users WHERE id = $userId");
    if ($settings && (int) $settings['in_app_alerts'] === 1) {
        sql('INSERT INTO notifications (user_id, message, screen, item_id) VALUES ('
            . $userId . ', ' . quoted($message) . ', ' . quoted($screen) . ', ' . $itemId . ')');
        $notification = mysqli_insert_id($con);
        sql('INSERT IGNORE INTO push_outbox (notification_id, installation_id, user_id, message, screen, item_id)
            SELECT ' . $notification . ', installation_id, user_id, ' . quoted(substr($message, 0, 500))
            . ', ' . quoted($screen) . ', ' . $itemId . " FROM push_devices WHERE user_id = $userId");
    }
}
