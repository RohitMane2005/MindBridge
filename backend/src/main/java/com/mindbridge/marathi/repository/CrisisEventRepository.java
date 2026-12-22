package com.mindbridge.marathi.repository;

import com.mindbridge.marathi.entity.CrisisEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface CrisisEventRepository extends JpaRepository<CrisisEvent, UUID> {

    List<CrisisEvent> findByUserIdOrderByCreatedAtDesc(UUID userId);

    boolean existsByUserIdAndEscalatedFalse(UUID userId);

    long countByUserId(UUID userId);
}
