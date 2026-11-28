-- Import this file once in phpMyAdmin. Existing data is not dropped.
CREATE DATABASE IF NOT EXISTS sahm CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE sahm;

CREATE TABLE IF NOT EXISTS users (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(80) NOT NULL,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    handle VARCHAR(30) UNIQUE,
    bio VARCHAR(160) NOT NULL DEFAULT '',
    city VARCHAR(80) NOT NULL DEFAULT '',
    investing_style VARCHAR(100) NOT NULL DEFAULT '',
    positions_visibility VARCHAR(20) NOT NULL DEFAULT 'private',
    in_app_alerts TINYINT NOT NULL DEFAULT 1,
    push_enabled TINYINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS stocks (
    symbol VARCHAR(12) NOT NULL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    sector VARCHAR(40) NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    change_percent DECIMAL(8,2) NOT NULL,
    is_shariah TINYINT NOT NULL DEFAULT 0,
    price_source VARCHAR(20) NOT NULL DEFAULT 'sample',
    price_as_of VARCHAR(40) NOT NULL DEFAULT '',
    price_fetched_at BIGINT UNSIGNED NOT NULL DEFAULT 0,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS watchlist (
    user_id INT NOT NULL,
    symbol VARCHAR(12) NOT NULL,
    PRIMARY KEY (user_id, symbol),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS trades (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    client_id VARCHAR(80) NOT NULL,
    symbol VARCHAR(12) NOT NULL,
    side VARCHAR(4) NOT NULL,
    quantity INT NOT NULL,
    price DECIMAL(12,2) NOT NULL,
    fees DECIMAL(12,2) NOT NULL,
    trade_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (user_id, client_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS theses (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    symbol VARCHAR(12) NOT NULL,
    title VARCHAR(180) NOT NULL,
    body TEXT NOT NULL,
    sentiment VARCHAR(7) NOT NULL,
    visibility VARCHAR(7) NOT NULL DEFAULT 'public',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS follows (
    follower_id INT NOT NULL,
    following_id INT NOT NULL,
    PRIMARY KEY (follower_id, following_id),
    FOREIGN KEY (follower_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (following_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS likes (
    user_id INT NOT NULL,
    thesis_id INT NOT NULL,
    PRIMARY KEY (user_id, thesis_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (thesis_id) REFERENCES theses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS comments (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    thesis_id INT NOT NULL,
    body VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (thesis_id) REFERENCES theses(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS calls (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    symbol VARCHAR(12) NOT NULL,
    entry_price DECIMAL(12,2) NOT NULL,
    target_price DECIMAL(12,2) NOT NULL,
    stop_price DECIMAL(12,2) NOT NULL,
    visibility VARCHAR(7) NOT NULL DEFAULT 'public',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS notifications (
    id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    message VARCHAR(500) NOT NULL,
    screen VARCHAR(30) NOT NULL DEFAULT 'feed',
    item_id INT NOT NULL DEFAULT 0,
    is_read TINYINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS market_sync (
    id TINYINT NOT NULL PRIMARY KEY,
    last_attempt BIGINT UNSIGNED NOT NULL DEFAULT 0,
    last_success BIGINT UNSIGNED NOT NULL DEFAULT 0,
    last_error VARCHAR(255) NOT NULL DEFAULT ''
) ENGINE=InnoDB;
INSERT IGNORE INTO market_sync (id) VALUES (1);

CREATE TABLE IF NOT EXISTS profile_photos (
    user_id INT NOT NULL PRIMARY KEY,
    image_base64 MEDIUMTEXT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;


CREATE TABLE IF NOT EXISTS price_history (
    symbol VARCHAR(12) NOT NULL,
    trade_date DATE NOT NULL,
    open_price DECIMAL(14,4) NOT NULL,
    high_price DECIMAL(14,4) NOT NULL,
    low_price DECIMAL(14,4) NOT NULL,
    close_price DECIMAL(14,4) NOT NULL,
    volume BIGINT UNSIGNED NULL DEFAULT NULL,
    range_known TINYINT NOT NULL DEFAULT 0,
    PRIMARY KEY (symbol, trade_date),
    FOREIGN KEY (symbol) REFERENCES stocks(symbol)
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS history_sync (
    symbol VARCHAR(12) PRIMARY KEY,
    last_attempt BIGINT UNSIGNED NOT NULL DEFAULT 0,
    last_success BIGINT UNSIGNED NOT NULL DEFAULT 0
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS push_devices (
    installation_id VARCHAR(80) PRIMARY KEY,
    user_id INT NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    token TEXT NOT NULL,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
CREATE TABLE IF NOT EXISTS push_outbox (
    id INT AUTO_INCREMENT PRIMARY KEY,
    notification_id INT NOT NULL,
    installation_id VARCHAR(80) NOT NULL,
    user_id INT NOT NULL,
    message VARCHAR(500) NOT NULL,
    screen VARCHAR(30) NOT NULL,
    item_id INT NOT NULL DEFAULT 0,
    attempts INT NOT NULL DEFAULT 0,
    next_attempt BIGINT NOT NULL DEFAULT 0,
    state VARCHAR(20) NOT NULL DEFAULT 'pending',
    last_error VARCHAR(120) NOT NULL DEFAULT '',
    UNIQUE KEY notification_device (notification_id, installation_id),
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;
