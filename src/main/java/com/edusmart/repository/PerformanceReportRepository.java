package com.edusmart.repository;

import com.edusmart.entity.PerformanceReport;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PerformanceReportRepository extends JpaRepository<PerformanceReport, Long> {
    List<PerformanceReport> findByStudentStudentId(Long studentId);
    List<PerformanceReport> findByCourseCourseId(Long courseId);
}
