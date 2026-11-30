package com.fraudshield.repository;

import com.fraudshield.entity.FraudAlertEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FraudAlertRepository extends JpaRepository<FraudAlertEntity, String> {
    Page<FraudAlertEntity> findByStatusOrderByRiskScoreDesc(String status, Pageable pageable);
    Page<FraudAlertEntity> findAllByOrderByCreatedAtDesc(Pageable pageable);
    long countByStatus(String status);
}
