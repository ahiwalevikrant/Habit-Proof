package com.habitproof.face;

import com.habitproof.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FaceEnrollmentRepository extends JpaRepository<FaceEnrollmentEntity, Long> {
    Optional<FaceEnrollmentEntity> findByUser(UserEntity user);
    Optional<FaceEnrollmentEntity> findByUserId(Long userId);
    boolean existsByUser(UserEntity user);
}
