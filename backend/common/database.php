<?php
require_once __DIR__ . '/response.php';
require_once __DIR__ . '/../config.php';

// Procedural mysqli connection and queries, as used in Lecture 16/17.
mysqli_report(MYSQLI_REPORT_OFF);
$con = @mysqli_connect($dbHost, $dbUser, $dbPassword, $dbName, $dbPort);
if (!$con) {
    respond(0, 'Database unavailable. Start MySQL and import schema.sql.', array(), 503);
}
mysqli_set_charset($con, 'utf8mb4');

function sql($query)
{
    global $con;
    $result = mysqli_query($con, $query);
    if ($result === false) {
        error_log('SAHM database error: ' . mysqli_error($con));
        respond(0, 'The database could not complete this request.', array(), 500);
    }
    return $result;
}

function quoted($value)
{
    global $con;
    // Escaping keeps user-entered text out of the SQL syntax.
    return "'" . mysqli_real_escape_string($con, (string) $value) . "'";
}

function rows($query)
{
    $result = sql($query);
    $items = array();
    while ($row = mysqli_fetch_assoc($result)) {
        $items[] = $row;
    }
    mysqli_free_result($result);
    return $items;
}

function first_row($query)
{
    $items = rows($query);
    return count($items) > 0 ? $items[0] : null;
}
