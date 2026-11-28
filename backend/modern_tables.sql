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
