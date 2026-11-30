package com.fraudshield.repository;

import com.fraudshield.entity.FraudRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FraudRuleRepository extends JpaRepository<FraudRuleEntity, String> {
}
