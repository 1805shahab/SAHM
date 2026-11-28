<?php
require_once __DIR__ . '/../fcm_config.php';

function fcm_http($url, $body, $headers)
{
    $curl = curl_init($url);
    curl_setopt_array($curl, array(CURLOPT_POST => true, CURLOPT_POSTFIELDS => $body,
        CURLOPT_HTTPHEADER => $headers, CURLOPT_RETURNTRANSFER => true, CURLOPT_CONNECTTIMEOUT => 5,
        CURLOPT_TIMEOUT => 15, CURLOPT_SSL_VERIFYPEER => true, CURLOPT_SSL_VERIFYHOST => 2));
    $raw = curl_exec($curl);
    $status = curl_getinfo($curl, CURLINFO_HTTP_CODE);
    curl_close($curl);
    return array($status, is_string($raw) ? json_decode($raw, true) : null);
}

function fcm_access()
{
    global $fcmCredentialsFile;
    static $cached = null;
    if ($cached && $cached['expires'] > time() + 60) {
        return $cached;
    }
    if (!is_file($fcmCredentialsFile)) {
        throw new RuntimeException('Firebase credentials are not configured.');
    }
    $key = json_decode(file_get_contents($fcmCredentialsFile), true);
    if (!isset($key['project_id'], $key['client_email'], $key['private_key'])) {
        throw new RuntimeException('Invalid Firebase service-account file.');
    }
    $encode = function ($value) {
        return rtrim(strtr(base64_encode($value), '+/', '-_'), '=');
    };
    $now = time();
    $claims = array('iss' => $key['client_email'], 'scope' => 'https://www.googleapis.com/auth/firebase.messaging',
        'aud' => 'https://oauth2.googleapis.com/token', 'iat' => $now, 'exp' => $now + 3600);
    $unsigned = $encode(json_encode(array('alg' => 'RS256', 'typ' => 'JWT'))) . '.' . $encode(json_encode($claims));
    if (!openssl_sign($unsigned, $signature, $key['private_key'], OPENSSL_ALGO_SHA256)) {
        throw new RuntimeException('Firebase credential signing failed.');
    }
    list($status, $data) = fcm_http('https://oauth2.googleapis.com/token', http_build_query(array(
        'grant_type' => 'urn:ietf:params:oauth:grant-type:jwt-bearer', 'assertion' => $unsigned . '.' . $encode($signature))),
        array('Content-Type: application/x-www-form-urlencoded'));
    if ($status !== 200 || !isset($data['access_token'])) {
        throw new RuntimeException('Firebase authorization failed (HTTP ' . $status . ').');
    }
    $cached = array('token' => $data['access_token'], 'project' => $key['project_id'], 'expires' => $now + 3500);
    return $cached;
}

function fcm_send($token, $job, $validateOnly = false)
{
    $access = fcm_access();
    $message = array('message' => array('token' => $token, 'data' => array(
        'title' => 'SAHM', 'body' => $job['message'], 'screen' => $job['screen'],
        'item_id' => (string) $job['item_id'], 'user_id' => (string) $job['user_id'],
        'notification_id' => (string) $job['notification_id']),
        'android' => array('priority' => 'high', 'ttl' => '3600s')));
    if ($validateOnly) {
        $message['validate_only'] = true;
    }
    return fcm_http('https://fcm.googleapis.com/v1/projects/' . rawurlencode($access['project']) . '/messages:send',
        json_encode($message), array('Authorization: Bearer ' . $access['token'], 'Content-Type: application/json'));
}
