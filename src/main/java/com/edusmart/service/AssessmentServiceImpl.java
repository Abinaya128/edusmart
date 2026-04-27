package com.edusmart.service;

import com.edusmart.dtos.requestdto.AssessmentRequestDto;
import com.edusmart.dtos.responsedto.AssessmentResponseDto;
import com.edusmart.entity.Assessment;
import com.edusmart.entity.Course;
import com.edusmart.entity.Grade;
import com.edusmart.entity.Student;
import com.edusmart.enums.AssessmentStatus;
import com.edusmart.enums.ResultStatus;
import com.edusmart.exceptions.ApiException;
import com.edusmart.repository.AssessmentRepository;
import com.edusmart.repository.CourseRepository;
import com.edusmart.repository.EnrollmentRepository;
import com.edusmart.repository.GradeRepository;
import com.edusmart.repository.StudentRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AssessmentServiceImpl implements AssessmentService {
    private final AssessmentRepository assessmentRepository;
    private final CourseRepository courseRepository;
    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final GradeRepository gradeRepository;

    @Override
    public AssessmentResponseDto createAssessment(AssessmentRequestDto request, Long userId) {
        Course course = getInstructorCourse(request.getCourseId(), userId);
        Assessment assessment = assessmentRepository.save(Assessment.builder()
                .course(course)
                .title(request.getTitle())
                .type(request.getType())
                .durationInMinutes(request.getDurationInMinutes())
                .maxScore(request.getMaxScore())
                .passingScore(request.getPassingScore())
                .allowedAttempts(request.getAllowedAttempts())
                .negativeMarking(Boolean.TRUE.equals(request.getNegativeMarking()))
                .shuffleQuestions(Boolean.TRUE.equals(request.getShuffleQuestions()))
                .status(AssessmentStatus.DRAFT)
                .build());
        return mapAssessment(assessment);
    }

    @Override
    public AssessmentResponseDto publishAssessment(Long assessmentId, Long userId) {
        Assessment assessment = getAssessment(assessmentId);
        getInstructorCourse(assessment.getCourse().getCourseId(), userId);
        assessment.setStatus(AssessmentStatus.PUBLISHED);
        assessment.setPublishedAt(LocalDateTime.now());
        return mapAssessment(assessment);
    }

    @Override
    public AssessmentResponseDto attemptAssessment(AssessmentRequestDto request, Long userId) {
        Student student = studentRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Student profile not found"));
        Assessment assessment = getAssessment(request.getAssessmentId());
        if (assessment.getStatus() != AssessmentStatus.PUBLISHED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Assessment is not published");
        }
        enrollmentRepository.findByStudentStudentIdAndCourseCourseId(student.getStudentId(), assessment.getCourse().getCourseId())
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Student is not enrolled"));
        ResultStatus result = request.getScore().compareTo(assessment.getPassingScore()) >= 0 ? ResultStatus.PASS : ResultStatus.FAIL;
        Grade grade = gradeRepository.save(Grade.builder()
                .assessment(assessment)
                .student(student)
                .score(request.getScore())
                .resultStatus(result)
                .build());
        return AssessmentResponseDto.builder()
                .assessmentId(assessment.getAssessmentId())
                .gradeId(grade.getGradeId())
                .title(assessment.getTitle())
                .maxScore(assessment.getMaxScore())
                .score(grade.getScore())
                .status(assessment.getStatus())
                .resultStatus(grade.getResultStatus())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AssessmentResponseDto> viewAssessments(Long courseId) {
        return assessmentRepository.findByCourseCourseId(courseId).stream().map(this::mapAssessment).toList();
    }

    private Course getInstructorCourse(Long courseId, Long userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found"));
        if (!course.getInstructor().getUser().getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Course belongs to another instructor");
        }
        return course;
    }

    private Assessment getAssessment(Long assessmentId) {
        return assessmentRepository.findById(assessmentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Assessment not found"));
    }

    private AssessmentResponseDto mapAssessment(Assessment assessment) {
        return AssessmentResponseDto.builder()
                .assessmentId(assessment.getAssessmentId())
                .title(assessment.getTitle())
                .maxScore(assessment.getMaxScore())
                .status(assessment.getStatus())
                .build();
    }
}
