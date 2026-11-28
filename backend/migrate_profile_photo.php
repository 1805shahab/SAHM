<?php
if (PHP_SAPI !== 'cli') {
    http_response_code(403);
    exit('Run this migration using PHP CLI.');
}
require_once __DIR__ . '/common/database.php';
sql("CREATE TABLE IF NOT EXISTS profile_photos (
    user_id INT NOT NULL PRIMARY KEY,
    image_base64 MEDIUMTEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB");
echo "Profile-photo table ready. Existing accounts and trades are preserved.\n";
