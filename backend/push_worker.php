<?php
if (PHP_SAPI !== 'cli') {
    http_response_code(403);
    exit('This worker is CLI only.');
}
require_once __DIR__ . '/common/database.php';
require_once __DIR__ . '/common/fcm.php';
$loop = in_array('--loop', $argv, true);
$lock = first_row("SELECT GET_LOCK('sahm_push_worker', 0) AS acquired");
if (!$lock || (int) $lock['acquired'] !== 1) {
    exit("Another push worker is running.\n");
}
try {
    fcm_access();
    echo "Firebase authorized. Push worker ready.\n";
    do {
        $now = time();
        $result = sql("SELECT * FROM push_outbox WHERE state = 'pending' AND next_attempt <= $now ORDER BY id LIMIT 20");
        while ($job = mysqli_fetch_assoc($result)) {
            $id = (int) $job['id'];
            $user = (int) $job['user_id'];
            $device = first_row('SELECT d.token FROM push_devices d JOIN users u ON u.id = d.user_id
                WHERE d.installation_id = ' . quoted($job['installation_id']) . " AND d.user_id = $user
                AND u.push_enabled = 1 AND u.in_app_alerts = 1");
            if (!$device) {
                sql("UPDATE push_outbox SET state = 'cancelled' WHERE id = $id");
                continue;
            }
            list($status, $reply) = fcm_send($device['token'], $job);
            if ($status === 200) {
                sql("UPDATE push_outbox SET state = 'sent', last_error = '' WHERE id = $id");
            } else {
                $error = $reply['error']['status'] ?? 'NETWORK_ERROR';
                $details = $reply['error']['details'] ?? array();
                foreach ($details as $detail) {
                    if (($detail['errorCode'] ?? '') === 'UNREGISTERED') {
                        sql('DELETE FROM push_devices WHERE installation_id = ' . quoted($job['installation_id'])
                            . ' AND token_hash = ' . quoted(hash('sha256', $device['token'])));
                        $error = 'UNREGISTERED';
                    }
                }
                $attempts = (int) $job['attempts'] + 1;
                $state = $attempts >= 5 || in_array($error, array('UNREGISTERED', 'INVALID_ARGUMENT')) ? 'failed' : 'pending';
                $next = time() + 60 * (2 ** min($attempts, 6));
                sql("UPDATE push_outbox SET attempts = $attempts, next_attempt = $next, state = " . quoted($state)
                    . ', last_error = ' . quoted(substr($error, 0, 120)) . " WHERE id = $id");
            }
        }
        if ($loop) {
            sleep(5);
        }
    } while ($loop);
} catch (Throwable $error) {
    fwrite(STDERR, $error->getMessage() . "\n");
    exit(1);
}
