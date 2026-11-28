<?php
if (PHP_SAPI !== 'cli') {
    http_response_code(403);
    exit('Use PHP CLI.');
}
require_once __DIR__ . '/common/database.php';
if (!first_row("SHOW COLUMNS FROM users LIKE 'push_enabled'")) {
    sql('ALTER TABLE users ADD COLUMN push_enabled TINYINT NOT NULL DEFAULT 0');
}
$tables = file_get_contents(__DIR__ . '/modern_tables.sql');
foreach (explode(';', $tables) as $query) {
    if (trim($query) !== '') {
        sql($query);
    }
}
if (!first_row("SHOW COLUMNS FROM price_history LIKE 'range_known'")) {
    sql('ALTER TABLE price_history ADD COLUMN range_known TINYINT NOT NULL DEFAULT 0');
}
$volumeColumn = first_row("SHOW COLUMNS FROM price_history LIKE 'volume'");
if ($volumeColumn && $volumeColumn['Null'] !== 'YES') {
    sql('ALTER TABLE price_history MODIFY COLUMN volume BIGINT UNSIGNED NULL DEFAULT NULL');
}
echo "History cache and push tables ready. Existing data preserved.\n";
