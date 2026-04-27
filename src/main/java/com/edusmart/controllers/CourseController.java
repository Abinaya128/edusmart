package com.edusmart.controllers;

import com.edusmart.dtos.requestdto.CourseRequestDto;
import com.edusmart.dtos.responsedto.CourseResponseDto;
import com.edusmart.security.UserDetailsImpl;
import com.edusmart.service.CourseManagementService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {
    private final CourseManagementService courseService;

    @PostMapping
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public CourseResponseDto createCourse(@RequestBody CourseRequestDto request,
                                          @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.createCourse(request, loggedInUser.getUser().getUserId());
    }

    @PostMapping("/modules")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public CourseResponseDto addModule(@RequestBody CourseRequestDto request,
                                       @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.addModule(request, loggedInUser.getUser().getUserId());
    }

    @PostMapping("/lessons")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public CourseResponseDto addLesson(@RequestBody CourseRequestDto request,
                                       @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.addLesson(request, loggedInUser.getUser().getUserId());
    }

    @PatchMapping("/{courseId}/status")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public CourseResponseDto changeStatus(@PathVariable Long courseId,
                                          @RequestBody CourseRequestDto request,
                                          @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.changeCourseStatus(courseId, request, loggedInUser.getUser().getUserId());
    }

    @PatchMapping("/lessons/{lessonId}/content")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public CourseResponseDto uploadContent(@PathVariable Long lessonId,
                                           @RequestBody CourseRequestDto request,
                                           @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.uploadLessonContent(lessonId, request, loggedInUser.getUser().getUserId());
    }

    @PostMapping("/lessons/{lessonId}/versions")
    @PreAuthorize("hasRole('INSTRUCTOR')")
    public CourseResponseDto addLessonVersion(@PathVariable Long lessonId,
                                              @RequestBody CourseRequestDto request,
                                              @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.addLessonVersion(lessonId, request, loggedInUser.getUser().getUserId());
    }

    @GetMapping
    public List<CourseResponseDto> getCourses(@AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return courseService.getCourses(loggedInUser.getUser().getRole(), loggedInUser.getUser().getUserId());
    }

    @GetMapping("/lessons/search")
    public List<CourseResponseDto> searchLessons(@RequestParam String query) {
        return courseService.searchLessons(query);
    }
}
