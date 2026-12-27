-- Finova v1 Baseline Schema (MySQL 8.4 LTS / InnoDB)
-- Monetary amounts: DECIMAL(19,4) | FX & Tax rates: DECIMAL(19,6)

CREATE TABLE tenants (
    id                      CHAR(36)     NOT NULL,
    name                    VARCHAR(160) NOT NULL,
    legal_name              VARCHAR(200) NOT NULL,
    tin                     VARCHAR(32)  NULL,
    vat_no                  VARCHAR(32)  NULL,
    sscl_registered         BOOLEAN      NOT NULL DEFAULT FALSE,
    svat_registered         BOOLEAN      NOT NULL DEFAULT FALSE,
    base_currency           CHAR(3)      NOT NULL DEFAULT 'LKR',
    fiscal_year_start_month TINYINT      NOT NULL DEFAULT 4,
    status                  VARCHAR(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at              TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at              TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    version                 BIGINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT chk_tenants_fy_month CHECK (fiscal_year_start_month BETWEEN 1 AND 12)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE users (
    id               CHAR(36)     NOT NULL,
    keycloak_subject VARCHAR(128) NOT NULL,
    email            VARCHAR(254) NOT NULL,
    full_name        VARCHAR(160) NOT NULL,
    status           VARCHAR(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at       TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at       TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_users_keycloak_subject (keycloak_subject),
    UNIQUE KEY uk_users_email (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE tenant_memberships (
    id         CHAR(36)     NOT NULL,
    tenant_id  CHAR(36)     NOT NULL,
    user_id    CHAR(36)     NOT NULL,
    role       VARCHAR(24)  NOT NULL,
    status     VARCHAR(24)  NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6) ON UPDATE CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    UNIQUE KEY uk_membership_tenant_user (tenant_id, user_id),
    KEY idx_membership_user (user_id),
    CONSTRAINT fk_membership_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id),
    CONSTRAINT fk_membership_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT chk_membership_role CHECK (role IN ('OWNER', 'ADMIN', 'ACCOUNTANT', 'STAFF', 'READ_ONLY'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE currencies (
    code        CHAR(3)     NOT NULL,
    name        VARCHAR(64) NOT NULL,
    symbol      VARCHAR(8)  NOT NULL,
    minor_units TINYINT     NOT NULL DEFAULT 2,
    active      BOOLEAN     NOT NULL DEFAULT TRUE,
    PRIMARY KEY (code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO currencies (code, name, symbol, minor_units, active) VALUES
    ('LKR', 'Sri Lankan Rupee', 'Rs', 2, TRUE),
    ('USD', 'US Dollar',        '$',  2, TRUE),
    ('EUR', 'Euro',             '€',  2, TRUE),
    ('GBP', 'British Pound',    '£',  2, TRUE),
    ('SGD', 'Singapore Dollar', 'S$', 2, TRUE),
    ('AUD', 'Australian Dollar','A$', 2, TRUE);

CREATE TABLE document_sequences (
    tenant_id   CHAR(36)    NOT NULL,
    doc_type    VARCHAR(32) NOT NULL,
    fiscal_year SMALLINT    NOT NULL,
    prefix      VARCHAR(24) NOT NULL,
    next_number BIGINT      NOT NULL DEFAULT 1,
    padding     TINYINT     NOT NULL DEFAULT 5,
    PRIMARY KEY (tenant_id, doc_type, fiscal_year),
    CONSTRAINT fk_docseq_tenant FOREIGN KEY (tenant_id) REFERENCES tenants (id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE audit_logs (
    id            BIGINT AUTO_INCREMENT NOT NULL,
    tenant_id     CHAR(36)              NULL,
    actor_user_id CHAR(36)              NULL,
    action        VARCHAR(64)           NOT NULL,
    entity_type   VARCHAR(64)           NOT NULL,
    entity_id     VARCHAR(64)           NULL,
    details       JSON                  NULL,
    ip_address    VARCHAR(45)           NULL,
    created_at    TIMESTAMP(6)          NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    KEY idx_audit_tenant_created (tenant_id, created_at),
    KEY idx_audit_entity (tenant_id, entity_type, entity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;