CREATE TABLE IF NOT EXISTS water_quality_readings (
    id BIGINT NOT NULL AUTO_INCREMENT,
    location VARCHAR(150) NOT NULL,
    ph DECIMAL(5,2) NOT NULL,
    total_dissolved_solids DECIMAL(10,2) NOT NULL,
    turbidity DECIMAL(10,2) NOT NULL,
    temperature DECIMAL(6,2) NOT NULL,
    measured_at DATETIME NOT NULL,
    recorded_by_id BIGINT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_water_reading_recorder FOREIGN KEY (recorded_by_id) REFERENCES users(id)
);

CREATE INDEX idx_water_reading_measured_at ON water_quality_readings(measured_at);
