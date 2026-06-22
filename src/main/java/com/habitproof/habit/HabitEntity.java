package com.habitproof.habit;

import com.habitproof.common.BaseEntity;
import com.habitproof.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "habits")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HabitEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 50)
    private HabitCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "frequency_type", nullable = false, length = 30)
    private FrequencyType frequencyType = FrequencyType.DAILY;

    @Column(name = "requires_selfie", nullable = false)
    private boolean requiresSelfie = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private HabitStatus status = HabitStatus.ACTIVE;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
}
