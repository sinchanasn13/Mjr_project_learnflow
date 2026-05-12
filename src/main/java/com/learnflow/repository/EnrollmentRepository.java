package com.learnflow.repository;

import com.learnflow.model.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    List<Enrollment> findBySessionUserId(String sessionUserId);

    Optional<Enrollment> findBySessionUserIdAndCourseId(String sessionUserId, Long courseId);

    boolean existsBySessionUserIdAndCourseId(String sessionUserId, Long courseId);

    long countBySessionUserId(String sessionUserId);
}
