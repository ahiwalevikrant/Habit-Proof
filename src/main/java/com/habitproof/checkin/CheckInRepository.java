package com.habitproof.checkin;

import com.habitproof.habit.HabitEntity;
import com.habitproof.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CheckInRepository extends JpaRepository<CheckInEntity, Long> {
    boolean existsByHabitAndUserAndCheckInDate(HabitEntity habit, UserEntity user, LocalDate checkInDate);
    boolean existsByHabitAndUserAndCheckInDateAndVerificationStatus(HabitEntity habit, UserEntity user, LocalDate checkInDate, VerificationStatus verificationStatus);
    
    List<CheckInEntity> findAllByHabitOrderByCheckInDateDesc(HabitEntity habit);
    List<CheckInEntity> findAllByUserAndCheckInDate(UserEntity user, LocalDate checkInDate);
    
    Optional<CheckInEntity> findByHabitAndUserAndCheckInDate(HabitEntity habit, UserEntity user, LocalDate checkInDate);

    long countByUserAndCheckInDateAndVerificationStatus(UserEntity user, LocalDate checkInDate, VerificationStatus verificationStatus);
}
