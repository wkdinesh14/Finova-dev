# Finova database isolation:
# - `finova` is managed by Spring Boot + Flyway migrations
# - `keycloak` is managed exclusively by Keycloak (Liquibase)

CREATE DATABASE IF NOT EXISTS finova CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE DATABASE IF NOT EXISTS keycloak CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE USER IF NOT EXISTS 'finova_app'@'%' IDENTIFIED BY 'finova_app_dev';
GRANT ALL PRIVILEGES ON finova.* TO 'finova_app'@'%';

CREATE USER IF NOT EXISTS 'keycloak_app'@'%' IDENTIFIED BY 'keycloak_app_dev';
GRANT ALL PRIVILEGES ON keycloak.* TO 'keycloak_app'@'%';

FLUSH PRIVILEGES;
