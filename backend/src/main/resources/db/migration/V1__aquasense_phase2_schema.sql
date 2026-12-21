-- Additive migration: existing records in users and complaints are preserved.

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS full_name VARCHAR(150) NULL,
    ADD COLUMN IF NOT EXISTS email VARCHAR(150) NULL,
    ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'CITIZEN',
    ADD COLUMN IF NOT EXISTS enabled BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE users MODIFY COLUMN username VARCHAR(100) NOT NULL;
CREATE UNIQUE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);

ALTER TABLE complaints
    ADD COLUMN IF NOT EXISTS ticket_id VARCHAR(30) NULL,
    ADD COLUMN IF NOT EXISTS description TEXT NULL,
    ADD COLUMN IF NOT EXISTS category VARCHAR(30) NULL,
    ADD COLUMN IF NOT EXISTS location VARCHAR(255) NULL,
    ADD COLUMN IF NOT EXISTS status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED',
    ADD COLUMN IF NOT EXISTS priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM',
    ADD COLUMN IF NOT EXISTS submitted_by_id BIGINT NULL,
    ADD COLUMN IF NOT EXISTS assigned_officer_id BIGINT NULL,
    ADD COLUMN IF NOT EXISTS resolved_at DATETIME NULL,
    ADD COLUMN IF NOT EXISTS created_at DATETIME NULL,
    ADD COLUMN IF NOT EXISTS updated_at DATETIME NULL;

UPDATE complaints
SET
    description = CASE WHEN description IS NULL OR description = '' THEN complaint_type ELSE description END,
    category = CASE
        WHEN LOWER(complaint_type) LIKE '%leak%' THEN 'WATER_LEAKAGE'
        WHEN LOWER(complaint_type) LIKE '%contamin%' THEN 'WATER_CONTAMINATION'
        WHEN LOWER(complaint_type) LIKE '%pressure%' THEN 'LOW_WATER_PRESSURE'
        ELSE 'OTHER'
    END,
    location = CASE WHEN location IS NULL OR location = '' THEN address ELSE location END,
    status = COALESCE(NULLIF(status, ''), 'SUBMITTED'),
    priority = COALESCE(NULLIF(priority, ''), 'MEDIUM'),
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, CURRENT_TIMESTAMP);

UPDATE complaints
SET ticket_id = CONCAT('AQ-', LPAD(id, 8, '0'))
WHERE ticket_id IS NULL OR ticket_id = '';

ALTER TABLE complaints MODIFY COLUMN ticket_id VARCHAR(30) NOT NULL;
ALTER TABLE complaints MODIFY COLUMN created_at DATETIME NOT NULL;
ALTER TABLE complaints MODIFY COLUMN updated_at DATETIME NOT NULL;

CREATE UNIQUE INDEX idx_complaint_ticket_id ON complaints(ticket_id);
CREATE INDEX idx_complaint_status ON complaints(status);
CREATE INDEX idx_complaint_priority ON complaints(priority);
CREATE INDEX idx_complaint_created_at ON complaints(created_at);

ALTER TABLE complaints
    ADD CONSTRAINT fk_complaint_submitted_by
    FOREIGN KEY (submitted_by_id) REFERENCES users(id),
    ADD CONSTRAINT fk_complaint_assigned_officer
    FOREIGN KEY (assigned_officer_id) REFERENCES users(id);

CREATE TABLE IF NOT EXISTS complaint_status_history (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    previous_status VARCHAR(30) NULL,
    new_status VARCHAR(30) NOT NULL,
    updated_by_id BIGINT NULL,
    remarks TEXT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_status_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id),
    CONSTRAINT fk_status_updated_by FOREIGN KEY (updated_by_id) REFERENCES users(id)
);
CREATE INDEX idx_status_history_complaint ON complaint_status_history(complaint_id);
CREATE INDEX idx_status_history_created ON complaint_status_history(created_at);

CREATE TABLE IF NOT EXISTS complaint_attachments (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    file_name VARCHAR(255) NOT NULL,
    stored_path VARCHAR(500) NOT NULL,
    content_type VARCHAR(100) NULL,
    file_size BIGINT NULL,
    attachment_type VARCHAR(30) NOT NULL DEFAULT 'COMPLAINT',
    uploaded_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_attachment_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id)
);

CREATE TABLE IF NOT EXISTS complaint_feedback (
    id BIGINT NOT NULL AUTO_INCREMENT,
    complaint_id BIGINT NOT NULL,
    rating INT NOT NULL,
    comments TEXT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_feedback_complaint UNIQUE (complaint_id),
    CONSTRAINT fk_feedback_complaint FOREIGN KEY (complaint_id) REFERENCES complaints(id),
    CONSTRAINT chk_feedback_rating CHECK (rating BETWEEN 1 AND 5)
);

CREATE TABLE IF NOT EXISTS notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipient_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_id) REFERENCES users(id)
);
CREATE INDEX idx_notification_recipient ON notifications(recipient_id);
CREATE INDEX idx_notification_read ON notifications(is_read);

CREATE TABLE IF NOT EXISTS audit_logs (
    id BIGINT NOT NULL AUTO_INCREMENT,
    actor_id BIGINT NULL,
    action VARCHAR(100) NOT NULL,
    entity_type VARCHAR(100) NOT NULL,
    entity_id BIGINT NULL,
    details TEXT NULL,
    created_at DATETIME NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_audit_actor FOREIGN KEY (actor_id) REFERENCES users(id)
);
CREATE INDEX idx_audit_actor ON audit_logs(actor_id);
CREATE INDEX idx_audit_created ON audit_logs(created_at);
