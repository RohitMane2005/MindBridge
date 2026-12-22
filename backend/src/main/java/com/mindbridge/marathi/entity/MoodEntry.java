package com.mindbridge.marathi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "mood_entries")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class MoodEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "mood_score", nullable = false)
    private Short moodScore; // 1-5

    @Column(name = "stress_level", nullable = false)
    private Short stressLevel; // 1-5

    @Column(name = "sleep_quality", nullable = false, length = 10)
    private String sleepQuality; // good, okay, poor

    @Column(name = "energy_level", nullable = false, length = 10)
    private String energyLevel; // high, medium, low

    @CreationTimestamp
    @Column(name = "recorded_at", nullable = false, updatable = false)
    private LocalDateTime recordedAt;
}
