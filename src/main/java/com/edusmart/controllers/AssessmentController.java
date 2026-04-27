package com.edusmart.controllers;

import com.edusmart.dtos.requestdto.AssessmentRequestDto;
import com.edusmart.dtos.responsedto.AssessmentResponseDto;
import com.edusmart.security.UserDetailsImpl;
import com.edusmart.service.AssessmentService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/assessments")
@RequiredArgsConstructor
public class AssessmentController {
    private final AssessmentService assessmentService;

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public AssessmentResponseDto createAssessment(@RequestBody AssessmentRequestDto request,
                                                  @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return assessmentService.createAssessment(request, loggedInUser.getUser().getUserId());
    }

    @PatchMapping("/{assessmentId}/publish")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public AssessmentResponseDto publish(@PathVariable Long assessmentId,
                                         @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return assessmentService.publishAssessment(assessmentId, loggedInUser.getUser().getUserId());
    }

    @PostMapping("/attempt")
    @PreAuthorize("hasRole('STUDENT')")
    public AssessmentResponseDto attempt(@RequestBody AssessmentRequestDto request,
                                         @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return assessmentService.attemptAssessment(request, loggedInUser.getUser().getUserId());
    }

    @GetMapping
    public List<AssessmentResponseDto> viewAssessments(@RequestParam Long courseId) {
        return assessmentService.viewAssessments(courseId);
    }
}
