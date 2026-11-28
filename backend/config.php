<?php
// XAMPP defaults. Environment variables are also accepted by the test server.
$dbHost = getenv('SAHM_DB_HOST') ?: '127.0.0.1';
$dbPort = (int) (getenv('SAHM_DB_PORT') ?: 3306);
$dbName = getenv('SAHM_DB_NAME') ?: 'sahm';
$dbUser = getenv('SAHM_DB_USER') ?: 'root';
$dbPassword = getenv('SAHM_DB_PASSWORD') ?: '';
