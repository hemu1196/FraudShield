package com.fraudshield.repository;

import com.fraudshield.entity.FraudRuleHitEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface FraudRuleHitRepository extends JpaRepository<FraudRuleHitEntity, Long> {
    List<FraudRuleHitEntity> findByTransactionId(String transactionId);
}
