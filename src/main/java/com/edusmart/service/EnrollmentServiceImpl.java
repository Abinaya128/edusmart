package com.edusmart.service;

import com.edusmart.dtos.requestdto.EnrollmentRequestDto;
import com.edusmart.dtos.responsedto.EnrollmentResponseDto;
import com.edusmart.entity.Course;
import com.edusmart.entity.Enrollment;
import com.edusmart.entity.Student;
import com.edusmart.enums.CompletionStatus;
import com.edusmart.enums.CourseStatus;
import com.edusmart.enums.EnrollmentType;
import com.edusmart.exceptions.ApiException;
import com.edusmart.repository.CourseRepository;
import com.edusmart.repository.EnrollmentRepository;
import com.edusmart.repository.StudentRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public EnrollmentResponseDto enroll(EnrollmentRequestDto request, Long userId) {
        Student student = getStudent(userId);
        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found"));
        if (course.getStatus() != CourseStatus.ACTIVE) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only active courses can be enrolled");
        }
        if (enrollmentRepository.findByStudentStudentIdAndCourseCourseId(student.getStudentId(), course.getCourseId()).isPresent()) {
            throw new ApiException(HttpStatus.CONFLICT, "Already enrolled");
        }
        Enrollment enrollment = enrollmentRepository.save(Enrollment.builder()
                .student(student)
                .course(course)
                .enrollmentDate(LocalDate.now())
                .enrollmentType(request.getEnrollmentType() == null ? EnrollmentType.AUTO : request.getEnrollmentType())
                .attendancePercentage(BigDecimal.ZERO)
                .completionStatus(CompletionStatus.NOT_STARTED)
                .lastAccessedDate(LocalDateTime.now())
                .build());
        return map(enrollment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<EnrollmentResponseDto> myEnrollments(Long userId) {
        Student student = getStudent(userId);
        return enrollmentRepository.findByStudentStudentId(student.getStudentId()).stream().map(this::map).toList();
    }

    @Override
    public EnrollmentResponseDto updateAttendance(EnrollmentRequestDto request) {
        Enrollment enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Enrollment not found"));
        enrollment.setAttendancePercentage(request.getAttendancePercentage());
        enrollment.setCompletionStatus(request.getCompletionStatus());
        enrollment.setLastAccessedDate(LocalDateTime.now());
        return map(enrollment);
    }

    private Student getStudent(Long userId) {
        return studentRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Student profile not found"));
    }

    private EnrollmentResponseDto map(Enrollment enrollment) {
        return EnrollmentResponseDto.builder()
                .enrollmentId(enrollment.getEnrollmentId())
                .studentId(enrollment.getStudent().getStudentId())
                .courseId(enrollment.getCourse().getCourseId())
                .courseTitle(enrollment.getCourse().getTitle())
                .enrollmentDate(enrollment.getEnrollmentDate())
                .attendancePercentage(enrollment.getAttendancePercentage())
                .completionStatus(enrollment.getCompletionStatus())
                .build();
    }
}
