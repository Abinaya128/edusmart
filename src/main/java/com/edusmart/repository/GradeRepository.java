package com.edusmart.repository;

import com.edusmart.entity.Grade;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudentStudentId(Long studentId);
    List<Grade> findByAssessmentAssessmentId(Long assessmentId);
}
