package com.example.backend.service;

import com.example.backend.dto.WaterQualityReadingRequest;
import com.example.backend.dto.WaterQualityReadingResponse;
import com.example.backend.entity.User;
import com.example.backend.entity.WaterQualityReading;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.WaterQualityReadingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class WaterQualityReadingService {
    private final WaterQualityReadingRepository readings;
    private final UserRepository users;

    public WaterQualityReadingService(WaterQualityReadingRepository readings, UserRepository users) {
        this.readings = readings;
        this.users = users;
    }

    @Transactional(readOnly = true)
    public List<WaterQualityReadingResponse> list() {
        return readings.findAllByOrderByMeasuredAtDesc().stream().map(this::response).toList();
    }

    public WaterQualityReadingResponse create(WaterQualityReadingRequest request, String username) {
        User user = users.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        WaterQualityReading reading = new WaterQualityReading();
        reading.setLocation(request.location().trim());
        reading.setPh(request.ph());
        reading.setTotalDissolvedSolids(request.totalDissolvedSolids());
        reading.setTurbidity(request.turbidity());
        reading.setTemperature(request.temperature());
        reading.setRecordedBy(user);
        return response(readings.save(reading));
    }

    private WaterQualityReadingResponse response(WaterQualityReading reading) {
        return new WaterQualityReadingResponse(
                reading.getId(),
                reading.getLocation(),
                reading.getPh(),
                reading.getTotalDissolvedSolids(),
                reading.getTurbidity(),
                reading.getTemperature(),
                reading.getMeasuredAt());
    }
}
