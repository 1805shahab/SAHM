<?php
require_once __DIR__ . '/database.php';

$method = $_SERVER['REQUEST_METHOD'];
$input = $_GET;
if ($method === 'POST') {
    $input = $_POST;
} elseif ($method === 'PUT' || $method === 'DELETE') {
    // PUT/DELETE form bodies are read explicitly; PHP fills $_POST only for POST.
    parse_str(file_get_contents('php://input'), $input);
}

function allow_methods($methods)
{
    global $method;
    if (!in_array($method, $methods, true)) {
        header('Allow: ' . implode(', ', $methods));
        respond(0, 'HTTP method not allowed.', array(), 405);
    }
}

function text_value($key, $maximum = 255, $required = true)
{
    global $input;
    if (!isset($input[$key]) || !is_string($input[$key])) {
        if (!$required) {
            return '';
        }
        respond(0, 'Missing field: ' . $key, array(), 400);
    }
    $value = trim($input[$key]);
    if (($required && $value === '') || mb_strlen($value) > $maximum) {
        respond(0, 'Invalid field: ' . $key, array(), 400);
    }
    return $value;
}

function positive_id($key)
{
    $value = text_value($key, 12);
    if (!ctype_digit($value) || (int) $value <= 0 || (int) $value > 2147483647) {
        respond(0, 'Invalid identifier: ' . $key, array(), 400);
    }
    return (int) $value;
}

function number_value($key, $minimum, $maximum)
{
    $value = text_value($key, 30);
    if (!is_numeric($value) || !is_finite((float) $value)) {
        respond(0, 'Enter a valid number for ' . $key, array(), 400);
    }
    $number = (float) $value;
    if ($number < $minimum || $number > $maximum) {
        respond(0, 'Value out of range: ' . $key, array(), 400);
    }
    return $number;
}

function choice_value($key, $choices)
{
    $value = text_value($key, 30);
    if (!in_array($value, $choices, true)) {
        respond(0, 'Invalid choice: ' . $key, array(), 400);
    }
    return $value;
}

function stock_symbol()
{
    $symbol = strtoupper(text_value('symbol', 12));
    if (!first_row('SELECT symbol FROM stocks WHERE symbol = ' . quoted($symbol))) {
        respond(0, 'Stock symbol was not found.', array(), 404);
    }
    return $symbol;
}

// bcrypt accepts at most 72 bytes and does not accept a NUL byte.
function password_value($key)
{
    $value = text_value($key, 72);
    if (strlen($value) > 72 || strpos($value, "\0") !== false) {
        respond(0, 'Password is too long or contains invalid characters.', array(), 400);
    }
    return $value;
}
