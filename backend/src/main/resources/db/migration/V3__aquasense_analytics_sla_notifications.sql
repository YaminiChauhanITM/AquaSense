ALTER TABLE complaints
    ADD COLUMN IF NOT EXISTS severity VARCHAR(20) NULL,
    ADD COLUMN IF NOT EXISTS affected_households INT NULL,
    ADD COLUMN IF NOT EXISTS issue_duration_hours INT NULL,
    ADD COLUMN IF NOT EXISTS priority_reasons TEXT NULL,
    ADD COLUMN IF NOT EXISTS sla_deadline DATETIME NULL;

CREATE INDEX IF NOT EXISTS idx_complaint_zone ON complaints(zone);
CREATE INDEX IF NOT EXISTS idx_complaint_sla ON complaints(sla_deadline,status);
CREATE INDEX IF NOT EXISTS idx_complaint_category ON complaints(category);
CREATE INDEX IF NOT EXISTS idx_complaint_assigned_officer ON complaints(assigned_officer_id);

CREATE TABLE IF NOT EXISTS sla_policies (
    id BIGINT NOT NULL AUTO_INCREMENT,
    priority VARCHAR(20) NOT NULL,
    resolution_hours INT NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    PRIMARY KEY(id),
    CONSTRAINT uq_sla_priority UNIQUE(priority)
);

INSERT IGNORE INTO sla_policies(priority,resolution_hours,active) VALUES
('LOW',168,TRUE),('MEDIUM',72,TRUE),('HIGH',24,TRUE),('CRITICAL',6,TRUE);

UPDATE complaints c
JOIN sla_policies p ON p.priority=c.priority
SET c.sla_deadline=COALESCE(c.sla_deadline,TIMESTAMPADD(HOUR,p.resolution_hours,c.created_at))
WHERE c.status NOT IN ('RESOLVED','CLOSED','REJECTED');
