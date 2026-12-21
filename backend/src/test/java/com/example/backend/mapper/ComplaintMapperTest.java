package com.example.backend.mapper;

import com.example.backend.dto.ComplaintCreateRequest;
import com.example.backend.enums.ComplaintCategory;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComplaintMapperTest {
    @Test
    void mapsComplaintTypeToAnAnalyticsCategory() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setComplaintType("Water Contamination");

        assertEquals(ComplaintCategory.WATER_CONTAMINATION, ComplaintMapper.toEntity(request).getCategory());
    }

    @Test
    void honorsAnExplicitCategoryOverTheComplaintType() {
        ComplaintCreateRequest request = new ComplaintCreateRequest();
        request.setComplaintType("Water Leakage");
        request.setCategory(ComplaintCategory.PIPE_DAMAGE);

        assertEquals(ComplaintCategory.PIPE_DAMAGE, ComplaintMapper.toEntity(request).getCategory());
    }
}
