package com.fraudshield.repository;

import com.fraudshield.entity.FraudRuleVersionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudRuleVersionRepository extends JpaRepository<FraudRuleVersionEntity, Long> {
}
