package com.edusmart.service;

import com.edusmart.dtos.requestdto.EnrollmentRequestDto;
import com.edusmart.dtos.responsedto.EnrollmentResponseDto;
import java.util.List;

public interface EnrollmentService {
    EnrollmentResponseDto enroll(EnrollmentRequestDto request, Long userId);
    List<EnrollmentResponseDto> myEnrollments(Long userId);
    EnrollmentResponseDto updateAttendance(EnrollmentRequestDto request);
}
