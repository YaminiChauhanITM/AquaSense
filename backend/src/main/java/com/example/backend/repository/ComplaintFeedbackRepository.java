package com.example.backend.repository;

import com.example.backend.entity.ComplaintFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ComplaintFeedbackRepository extends JpaRepository<ComplaintFeedback, Long> {
}
