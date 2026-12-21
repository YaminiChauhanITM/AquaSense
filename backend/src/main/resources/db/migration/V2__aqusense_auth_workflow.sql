CREATE TABLE IF NOT EXISTS refresh_tokens (
 id BIGINT NOT NULL AUTO_INCREMENT,
 user_id BIGINT NOT NULL,
 token_hash VARCHAR(64) NOT NULL,
 expires_at DATETIME NOT NULL,
 revoked BOOLEAN NOT NULL DEFAULT FALSE,
 replaced_by_hash VARCHAR(64) NULL,
 PRIMARY KEY(id),
 CONSTRAINT uq_refresh_token_hash UNIQUE(token_hash),
 CONSTRAINT fk_refresh_user FOREIGN KEY(user_id) REFERENCES users(id)
);
CREATE INDEX idx_refresh_user ON refresh_tokens(user_id);

CREATE TABLE IF NOT EXISTS password_reset_tokens (
 id BIGINT NOT NULL AUTO_INCREMENT,
 user_id BIGINT NOT NULL,
 token_hash VARCHAR(64) NOT NULL,
 expires_at DATETIME NOT NULL,
 used BOOLEAN NOT NULL DEFAULT FALSE,
 PRIMARY KEY(id),
 CONSTRAINT uq_reset_token_hash UNIQUE(token_hash),
 CONSTRAINT fk_reset_user FOREIGN KEY(user_id) REFERENCES users(id)
);

ALTER TABLE complaints
 ADD COLUMN IF NOT EXISTS investigation_notes TEXT NULL,
 ADD COLUMN IF NOT EXISTS resolution_details TEXT NULL,
 ADD COLUMN IF NOT EXISTS resolution_evidence VARCHAR(500) NULL;
