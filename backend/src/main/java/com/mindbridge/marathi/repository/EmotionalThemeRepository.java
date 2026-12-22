package com.mindbridge.marathi.repository;

import com.mindbridge.marathi.entity.EmotionalTheme;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface EmotionalThemeRepository extends JpaRepository<EmotionalTheme, UUID> {

    List<EmotionalTheme> findByUserIdOrderByFrequencyDesc(UUID userId);

    Optional<EmotionalTheme> findByUserIdAndTheme(UUID userId, String theme);

    List<EmotionalTheme> findTop5ByUserIdOrderByFrequencyDesc(UUID userId);
}
