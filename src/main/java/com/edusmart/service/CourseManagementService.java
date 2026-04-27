package com.edusmart.service;

import com.edusmart.dtos.requestdto.CourseRequestDto;
import com.edusmart.dtos.responsedto.CourseResponseDto;
import com.edusmart.enums.Role;
import java.util.List;

public interface CourseManagementService {
    CourseResponseDto createCourse(CourseRequestDto request, Long userId);
    CourseResponseDto addModule(CourseRequestDto request, Long userId);
    CourseResponseDto addLesson(CourseRequestDto request, Long userId);
    CourseResponseDto changeCourseStatus(Long courseId, CourseRequestDto request, Long userId);
    CourseResponseDto uploadLessonContent(Long lessonId, CourseRequestDto request, Long userId);
    CourseResponseDto addLessonVersion(Long lessonId, CourseRequestDto request, Long userId);
    List<CourseResponseDto> getCourses(Role role, Long userId);
    List<CourseResponseDto> searchLessons(String query);
}
