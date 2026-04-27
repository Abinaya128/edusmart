package com.edusmart.repository;

import com.edusmart.entity.Enrollment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentStudentIdAndCourseCourseId(Long studentId, Long courseId);
    List<Enrollment> findByStudentStudentId(Long studentId);
    List<Enrollment> findByCourseCourseId(Long courseId);
}
