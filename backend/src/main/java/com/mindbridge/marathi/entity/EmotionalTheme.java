package com.mindbridge.marathi.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "emotional_themes", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "theme"})
})
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class EmotionalTheme {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(nullable = false, length = 100)
    private String theme;

    @Column(nullable = false)
    @Builder.Default
    private Integer frequency = 1;

    @Column(name = "last_seen", nullable = false)
    @Builder.Default
    private LocalDateTime lastSeen = LocalDateTime.now();
}
