package com.edusmart.controllers;

import com.edusmart.dtos.responsedto.ReportResponseDto;
import com.edusmart.security.UserDetailsImpl;
import com.edusmart.service.ReportingService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
public class ReportingController {
    private final ReportingService reportingService;

    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ReportResponseDto generate(@RequestParam Long studentId, @RequestParam Long courseId) {
        return reportingService.generateReport(studentId, courseId);
    }

    @GetMapping("/admin")
    @PreAuthorize("hasRole('ADMIN')")
    public List<ReportResponseDto> adminAnalytics() {
        return reportingService.adminAnalytics();
    }

    @GetMapping("/instructor")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public List<ReportResponseDto> instructorPerformance(@RequestParam Long courseId,
                                                         @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return reportingService.instructorPerformance(courseId, loggedInUser.getUser().getUserId());
    }

    @GetMapping("/student")
    @PreAuthorize("hasRole('STUDENT')")
    public List<ReportResponseDto> studentProgress(@AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return reportingService.studentProgress(loggedInUser.getUser().getUserId());
    }
}
