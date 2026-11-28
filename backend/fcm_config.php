<?php
// Keep the service-account JSON outside htdocs and outside the Android project.
$fcmCredentialsFile = getenv('SAHM_FIREBASE_CREDENTIALS') ?: '';
if ($fcmCredentialsFile === '' && is_file(__DIR__ . '/fcm.local.php')) {
    $fcmCredentialsFile = require __DIR__ . '/fcm.local.php';
}
