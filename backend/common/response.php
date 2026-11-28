<?php
header('Content-Type: application/json; charset=utf-8');
header('Cache-Control: no-store');

function respond($success, $message, $data = array(), $status = 200)
{
    http_response_code($status);
    echo json_encode(array(
        'success' => $success,
        'msg' => $message,
        'data' => $data
    ), JSON_UNESCAPED_UNICODE | JSON_INVALID_UTF8_SUBSTITUTE);
    exit;
}
