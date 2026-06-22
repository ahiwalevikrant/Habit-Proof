package com.habitproof.streak;

import com.habitproof.habit.HabitEntity;
import com.habitproof.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitStreakRepository extends JpaRepository<HabitStreakEntity, Long> {
    Optional<HabitStreakEntity> findByHabit(HabitEntity habit);
    Optional<HabitStreakEntity> findByHabitId(Long habitId);
    List<HabitStreakEntity> findAllByUser(UserEntity user);
    
    @Query("SELECT COALESCE(MAX(s.longestStreak), 0) FROM HabitStreakEntity s WHERE s.user = :user")
    int findBestStreakByUser(@Param("user") UserEntity user);
}
