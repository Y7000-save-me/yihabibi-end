CREATE DATABASE IF NOT EXISTS yahabibi
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'yahabibi'@'localhost' IDENTIFIED BY 'yahabibi123';
CREATE USER IF NOT EXISTS 'yahabibi'@'127.0.0.1' IDENTIFIED BY 'yahabibi123';

GRANT ALL PRIVILEGES ON yahabibi.* TO 'yahabibi'@'localhost';
GRANT ALL PRIVILEGES ON yahabibi.* TO 'yahabibi'@'127.0.0.1';

FLUSH PRIVILEGES;
