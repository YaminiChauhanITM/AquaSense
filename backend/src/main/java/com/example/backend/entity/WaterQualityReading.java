package com.example.backend.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "water_quality_readings", indexes = {
        @Index(name = "idx_water_reading_measured_at", columnList = "measured_at")
})
public class WaterQualityReading {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String location;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal ph;

    @Column(name = "total_dissolved_solids", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalDissolvedSolids;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal turbidity;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal temperature;

    @Column(name = "measured_at", nullable = false)
    private LocalDateTime measuredAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recorded_by_id")
    private User recordedBy;

    @PrePersist
    void setMeasuredAtIfMissing() {
        if (measuredAt == null) measuredAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public BigDecimal getPh() { return ph; }
    public void setPh(BigDecimal ph) { this.ph = ph; }
    public BigDecimal getTotalDissolvedSolids() { return totalDissolvedSolids; }
    public void setTotalDissolvedSolids(BigDecimal totalDissolvedSolids) { this.totalDissolvedSolids = totalDissolvedSolids; }
    public BigDecimal getTurbidity() { return turbidity; }
    public void setTurbidity(BigDecimal turbidity) { this.turbidity = turbidity; }
    public BigDecimal getTemperature() { return temperature; }
    public void setTemperature(BigDecimal temperature) { this.temperature = temperature; }
    public LocalDateTime getMeasuredAt() { return measuredAt; }
    public void setMeasuredAt(LocalDateTime measuredAt) { this.measuredAt = measuredAt; }
    public User getRecordedBy() { return recordedBy; }
    public void setRecordedBy(User recordedBy) { this.recordedBy = recordedBy; }
}
