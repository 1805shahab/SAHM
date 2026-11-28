<?php
// Run once with PHP CLI. This only adds market-data fields and a refresh-state table.
if (PHP_SAPI !== 'cli') {
    http_response_code(403);
    exit('Run this migration using PHP CLI.');
}
require_once __DIR__ . '/common/database.php';
$columns = array(
    'price_source' => "VARCHAR(20) NOT NULL DEFAULT 'sample'",
    'price_as_of' => "VARCHAR(40) NOT NULL DEFAULT ''",
    'price_fetched_at' => 'BIGINT UNSIGNED NOT NULL DEFAULT 0'
);
foreach ($columns as $name => $definition) {
    if (!first_row('SHOW COLUMNS FROM stocks LIKE ' . quoted($name))) {
        sql("ALTER TABLE stocks ADD COLUMN $name $definition");
    }
}
sql("CREATE TABLE IF NOT EXISTS market_sync (id TINYINT PRIMARY KEY,
    last_attempt BIGINT UNSIGNED NOT NULL DEFAULT 0,
    last_success BIGINT UNSIGNED NOT NULL DEFAULT 0,
    last_error VARCHAR(255) NOT NULL DEFAULT '') ENGINE=InnoDB");
sql('INSERT IGNORE INTO market_sync (id) VALUES (1)');
echo "Market migration complete. Existing accounts and trades are preserved.\n";
