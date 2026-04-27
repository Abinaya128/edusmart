package com.edusmart.service;

import com.edusmart.dtos.requestdto.AssessmentRequestDto;
import com.edusmart.dtos.responsedto.AssessmentResponseDto;
import java.util.List;

public interface AssessmentService {
    AssessmentResponseDto createAssessment(AssessmentRequestDto request, Long userId);
    AssessmentResponseDto publishAssessment(Long assessmentId, Long userId);
    AssessmentResponseDto attemptAssessment(AssessmentRequestDto request, Long userId);
    List<AssessmentResponseDto> viewAssessments(Long courseId);
}
