package com.fraudshield.repository;

import com.fraudshield.entity.TransactionEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.time.Instant;
import java.util.List;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, String> {
    Page<TransactionEntity> findAllByOrderByTimestampDesc(Pageable pageable);
    List<TransactionEntity> findBySenderAccountIdOrReceiverAccountIdOrderByTimestampDesc(String sender, String receiver);
    List<TransactionEntity> findByTimestampBetweenOrderByTimestampAsc(Instant start, Instant end);
    long countByTimestampAfter(Instant since);
}
