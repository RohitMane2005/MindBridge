package com.mindbridge.marathi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "crisis_events")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class CrisisEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "trigger_message_id")
    private UUID triggerMessageId;

    @Column(nullable = false, length = 20)
    private String severity; // low, medium, high

    @Column(name = "matched_patterns", columnDefinition = "TEXT[]")
    private String[] matchedPatterns;

    @Column(name = "response_sent", nullable = false, columnDefinition = "TEXT")
    private String responseSent;

    @Column(nullable = false)
    @Builder.Default
    private Boolean escalated = false;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
