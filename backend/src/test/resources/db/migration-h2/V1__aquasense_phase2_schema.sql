ALTER TABLE users ADD COLUMN IF NOT EXISTS full_name VARCHAR(150);
ALTER TABLE users ADD COLUMN IF NOT EXISTS email VARCHAR(150);
ALTER TABLE users ADD COLUMN IF NOT EXISTS role VARCHAR(20) NOT NULL DEFAULT 'CITIZEN';
ALTER TABLE users ADD COLUMN IF NOT EXISTS enabled BOOLEAN NOT NULL DEFAULT TRUE;

ALTER TABLE complaints ADD COLUMN IF NOT EXISTS ticket_id VARCHAR(30);
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS description VARCHAR(5000);
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS category VARCHAR(30);
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS location VARCHAR(255);
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS status VARCHAR(30) NOT NULL DEFAULT 'SUBMITTED';
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS priority VARCHAR(20) NOT NULL DEFAULT 'MEDIUM';
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS submitted_by_id BIGINT;
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS assigned_officer_id BIGINT;
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS resolved_at TIMESTAMP;
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;
ALTER TABLE complaints ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;

UPDATE complaints
SET description = CASE WHEN description IS NULL OR description = '' THEN complaint_type ELSE description END,
    category = CASE
        WHEN LOWER(complaint_type) LIKE '%leak%' THEN 'WATER_LEAKAGE'
        WHEN LOWER(complaint_type) LIKE '%contamin%' THEN 'WATER_CONTAMINATION'
        WHEN LOWER(complaint_type) LIKE '%pressure%' THEN 'LOW_WATER_PRESSURE'
        ELSE 'OTHER'
    END,
    location = CASE WHEN location IS NULL OR location = '' THEN address ELSE location END,
    status = 'SUBMITTED',
    priority = 'MEDIUM',
    created_at = COALESCE(created_at, CURRENT_TIMESTAMP),
    updated_at = COALESCE(updated_at, CURRENT_TIMESTAMP);

UPDATE complaints SET ticket_id = CONCAT('AQ-', RIGHT(CONCAT('00000000', id), 8))
WHERE ticket_id IS NULL OR ticket_id = '';
