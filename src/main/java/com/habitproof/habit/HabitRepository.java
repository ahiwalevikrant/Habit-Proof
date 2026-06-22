package com.habitproof.habit;

import com.habitproof.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HabitRepository extends JpaRepository<HabitEntity, Long> {
    List<HabitEntity> findAllByUserAndStatus(UserEntity user, HabitStatus status);
    List<HabitEntity> findAllByUser(UserEntity user);
    Optional<HabitEntity> findByIdAndUser(Long id, UserEntity user);
    Optional<HabitEntity> findByIdAndUserAndStatus(Long id, UserEntity user, HabitStatus status);
}
