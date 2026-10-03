CREATE USER IF NOT EXISTS 'bankease_app'@'localhost'
    IDENTIFIED BY 'BankEase@2026';

GRANT ALL PRIVILEGES ON bankease.* TO 'bankease_app'@'localhost';

FLUSH PRIVILEGES;