package com.fraudshield.repository;

import com.fraudshield.entity.InvestigationNoteEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InvestigationNoteRepository extends JpaRepository<InvestigationNoteEntity, Long> {
    List<InvestigationNoteEntity> findByCaseIdOrderByCreatedAtAsc(String caseId);
}
