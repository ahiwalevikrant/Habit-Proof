package com.habitproof.checkin;

import com.habitproof.habit.HabitEntity;
import com.habitproof.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "habit_check_ins", uniqueConstraints = {
        @UniqueConstraint(name = "uk_verified_checkin", columnNames = {"habit_id", "user_id", "check_in_date"})
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CheckInEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "habit_id", nullable = false)
    private HabitEntity habit;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "image_url", length = 1000)
    private String imageUrl;

    @Column(name = "object_key", length = 600)
    private String objectKey;

    @Column(name = "note", length = 500)
    private String note;

    @Column(name = "check_in_date", nullable = false)
    private LocalDate checkInDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "verification_status", nullable = false, length = 50)
    private VerificationStatus verificationStatus;

    @Column(name = "face_match_score", precision = 6, scale = 4)
    private BigDecimal faceMatchScore;

    @Enumerated(EnumType.STRING)
    @Column(name = "quality_status", length = 50)
    private QualityStatus qualityStatus;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
