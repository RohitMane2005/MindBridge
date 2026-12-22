package com.mindbridge.marathi.repository;

import com.mindbridge.marathi.entity.MoodEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface MoodEntryRepository extends JpaRepository<MoodEntry, UUID> {

    List<MoodEntry> findByUserIdAndRecordedAtAfterOrderByRecordedAtDesc(
            UUID userId, LocalDateTime after);

    List<MoodEntry> findByUserIdOrderByRecordedAtDesc(UUID userId);
}
