package com.example.backend.service;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.dto.PriorityResult;
import com.example.backend.enums.ComplaintCategory;
import com.example.backend.enums.ComplaintPriority;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PriorityEngineTest {
    @Test
    void criticalPriorityForContaminationAndRepeatArea() {
        ComplaintCreateRequest request=new ComplaintCreateRequest();
        request.setCategory(ComplaintCategory.WATER_CONTAMINATION);
        request.setSeverity("CRITICAL");
        request.setAffectedHouseholds(100);
        request.setIssueDurationHours(48);
        PriorityResult result=new PriorityEngine().calculate(request,3L);
        assertEquals(ComplaintPriority.CRITICAL,result.getPriority());
        assertFalse(result.getReasons().isEmpty());
    }

    @Test
    void lowPriorityWithNoRiskFactors() {
        PriorityResult result=new PriorityEngine().calculate(new ComplaintCreateRequest(),0L);
        assertEquals(ComplaintPriority.LOW,result.getPriority());
        assertTrue(result.getReasons().contains("No high-risk indicators detected"));
    }
}
