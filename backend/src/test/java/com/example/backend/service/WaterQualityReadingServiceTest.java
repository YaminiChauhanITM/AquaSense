package com.example.backend.service;

import com.example.backend.dto.WaterQualityReadingRequest;
import com.example.backend.dto.WaterQualityReadingResponse;
import com.example.backend.entity.User;
import com.example.backend.entity.WaterQualityReading;
import com.example.backend.repository.UserRepository;
import com.example.backend.repository.WaterQualityReadingRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WaterQualityReadingServiceTest {
    @Mock WaterQualityReadingRepository readings;
    @Mock UserRepository users;

    @Test
    void storesManualReadingWithRecorderAndReturnsIt() {
        User officer = new User();
        officer.setUsername("field-officer");
        when(users.findByUsername("field-officer")).thenReturn(Optional.of(officer));
        when(readings.save(org.mockito.ArgumentMatchers.any(WaterQualityReading.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
        WaterQualityReadingService service = new WaterQualityReadingService(readings, users);
        WaterQualityReadingRequest request = new WaterQualityReadingRequest(
                " North station ", new BigDecimal("7.20"), new BigDecimal("420"),
                new BigDecimal("1.10"), new BigDecimal("22.50"));

        WaterQualityReadingResponse response = service.create(request, "field-officer");

        assertEquals("North station", response.location());
        assertEquals(new BigDecimal("7.20"), response.ph());
        ArgumentCaptor<WaterQualityReading> saved = ArgumentCaptor.forClass(WaterQualityReading.class);
        verify(readings).save(saved.capture());
        assertEquals(officer, saved.getValue().getRecordedBy());
    }
}
