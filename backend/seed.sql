USE sahm;
-- Sample values from the UI, not a live PSX feed. Do not overwrite existing rows.
INSERT IGNORE INTO stocks (symbol, name, sector, price, change_percent, is_shariah) VALUES
    ('MEBL', 'Meezan Bank', 'Banks', 342.15, 2.41, 1),
    ('SYS', 'Systems Ltd', 'Technology', 612.80, 4.12, 1),
    ('FFC', 'Fauji Fertilizer', 'Fertilizer', 389.40, -0.62, 1),
    ('OGDC', 'Oil and Gas Development', 'Oil & Gas', 268.55, 1.86, 1),
    ('HBL', 'Habib Bank', 'Banks', 172.90, 1.12, 0),
    ('LUCK', 'Lucky Cement', 'Cement', 1087.50, 0.94, 1),
    ('HUBC', 'Hub Power', 'Energy', 146.20, -1.24, 1),
    ('PPL', 'Pakistan Petroleum', 'Oil & Gas', 189.35, -0.47, 1);
