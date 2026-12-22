package com.mindbridge.marathi.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "users")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "whatsapp_number", nullable = false, unique = true, length = 20)
    private String whatsappNumber;

    @Column(length = 100)
    private String name;

    @Column(name = "language_pref", nullable = false, length = 10)
    @Builder.Default
    private String languagePref = "marathi";

    @Column(name = "onboarding_state", nullable = false, length = 20)
    @Builder.Default
    private String onboardingState = "NEW";

    @Column(name = "checkin_time")
    private LocalTime checkinTime;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
