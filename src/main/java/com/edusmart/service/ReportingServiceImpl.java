package com.edusmart.service;

import com.edusmart.dtos.responsedto.ReportResponseDto;
import com.edusmart.entity.Course;
import com.edusmart.entity.Enrollment;
import com.edusmart.entity.Grade;
import com.edusmart.entity.PerformanceReport;
import com.edusmart.enums.RiskLevel;
import com.edusmart.exceptions.ApiException;
import com.edusmart.repository.CourseRepository;
import com.edusmart.repository.EnrollmentRepository;
import com.edusmart.repository.GradeRepository;
import com.edusmart.repository.PerformanceReportRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class ReportingServiceImpl implements ReportingService {
    private final PerformanceReportRepository reportRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;
    private final CourseRepository courseRepository;

    @Override
    public ReportResponseDto generateReport(Long studentId, Long courseId) {
        Enrollment enrollment = enrollmentRepository.findByStudentStudentIdAndCourseCourseId(studentId, courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Enrollment not found"));
        List<Grade> grades = gradeRepository.findByStudentStudentId(studentId);
        BigDecimal average = grades.isEmpty() ? BigDecimal.ZERO : grades.stream()
                .map(Grade::getScore).reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(grades.size()), 2, RoundingMode.HALF_UP);
        RiskLevel risk = average.compareTo(BigDecimal.valueOf(40)) < 0 ? RiskLevel.HIGH : RiskLevel.LOW;
        PerformanceReport report = reportRepository.save(PerformanceReport.builder()
                .student(enrollment.getStudent())
                .course(enrollment.getCourse())
                .completionRate(BigDecimal.valueOf(50))
                .averageScore(average)
                .attendanceSummary(enrollment.getAttendancePercentage() + "%")
                .riskLevel(risk)
                .generatedDate(LocalDateTime.now())
                .build());
        return map(report);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportResponseDto> adminAnalytics() {
        return reportRepository.findAll().stream().map(this::map).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportResponseDto> instructorPerformance(Long courseId, Long userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found"));
        if (!course.getInstructor().getUser().getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Course belongs to another instructor");
        }
        return reportRepository.findByCourseCourseId(courseId).stream().map(this::map).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReportResponseDto> studentProgress(Long userId) {
        return reportRepository.findAll().stream()
                .filter(report -> report.getStudent().getUser().getUserId().equals(userId))
                .map(this::map)
                .toList();
    }

    private ReportResponseDto map(PerformanceReport report) {
        return ReportResponseDto.builder()
                .reportId(report.getReportId())
                .studentId(report.getStudent().getStudentId())
                .courseId(report.getCourse().getCourseId())
                .completionRate(report.getCompletionRate())
                .averageScore(report.getAverageScore())
                .attendanceSummary(report.getAttendanceSummary())
                .riskLevel(report.getRiskLevel())
                .build();
    }
}
