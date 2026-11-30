package com.fraudshield.repository;

import com.fraudshield.entity.BlacklistedEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface BlacklistedEntityRepository extends JpaRepository<BlacklistedEntity, Long> {
    Optional<BlacklistedEntity> findByEntityTypeAndEntityValue(String entityType, String entityValue);
    boolean existsByEntityTypeAndEntityValue(String entityType, String entityValue);
}
