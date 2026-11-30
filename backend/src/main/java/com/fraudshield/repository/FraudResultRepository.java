package com.fraudshield.repository;

import com.fraudshield.entity.FraudResultEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;

@Repository
public interface FraudResultRepository extends JpaRepository<FraudResultEntity, String> {
    Page<FraudResultEntity> findAllByOrderByRiskScoreDesc(Pageable pageable);
    long countByRiskScoreGreaterThanEqual(int threshold);
    long countByRiskClassification(String classification);
    @Query("SELECT AVG(f.detectionLatencyMs) FROM FraudResultEntity f")
    Double findAverageLatency();
}
