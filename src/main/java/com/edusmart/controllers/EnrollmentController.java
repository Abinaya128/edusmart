package com.edusmart.controllers;

import com.edusmart.dtos.requestdto.EnrollmentRequestDto;
import com.edusmart.dtos.responsedto.EnrollmentResponseDto;
import com.edusmart.security.UserDetailsImpl;
import com.edusmart.service.EnrollmentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @PostMapping
    @PreAuthorize("hasRole('STUDENT')")
    public EnrollmentResponseDto enroll(@RequestBody EnrollmentRequestDto request,
                                        @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return enrollmentService.enroll(request, loggedInUser.getUser().getUserId());
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('STUDENT')")
    public List<EnrollmentResponseDto> myEnrollments(@AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return enrollmentService.myEnrollments(loggedInUser.getUser().getUserId());
    }

    @PatchMapping("/attendance")
    @PreAuthorize("hasAnyRole('ADMIN','INSTRUCTOR')")
    public EnrollmentResponseDto updateAttendance(@RequestBody EnrollmentRequestDto request) {
        return enrollmentService.updateAttendance(request);
    }
}
