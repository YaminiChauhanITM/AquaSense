package com.example.backend.repository;

import com.example.backend.entity.WaterQualityReading;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WaterQualityReadingRepository extends JpaRepository<WaterQualityReading, Long> {
    List<WaterQualityReading> findAllByOrderByMeasuredAtDesc();
}
