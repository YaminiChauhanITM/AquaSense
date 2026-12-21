package com.example.backend.repository;

import com.example.backend.entity.SlaPolicy;
import com.example.backend.enums.ComplaintPriority;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface SlaPolicyRepository extends JpaRepository<SlaPolicy, Long> {
    Optional<SlaPolicy> findByPriority(ComplaintPriority priority);
}
