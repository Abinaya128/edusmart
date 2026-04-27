package com.edusmart.service;

import com.edusmart.dtos.requestdto.CourseRequestDto;
import com.edusmart.dtos.responsedto.CourseResponseDto;
import com.edusmart.entity.Course;
import com.edusmart.entity.Instructor;
import com.edusmart.entity.Lesson;
import com.edusmart.entity.Module;
import com.edusmart.enums.ContentType;
import com.edusmart.enums.CourseStatus;
import com.edusmart.enums.Role;
import com.edusmart.exceptions.ApiException;
import com.edusmart.repository.CourseRepository;
import com.edusmart.repository.InstructorRepository;
import com.edusmart.repository.LessonRepository;
import com.edusmart.repository.ModuleRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class CourseManagementServiceImpl implements CourseManagementService {
    private final CourseRepository courseRepository;
    private final InstructorRepository instructorRepository;
    private final ModuleRepository moduleRepository;
    private final LessonRepository lessonRepository;

    @Override
    public CourseResponseDto createCourse(CourseRequestDto request, Long userId) {
        Instructor instructor = getInstructor(userId);
        Course course = courseRepository.save(Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .instructor(instructor)
                .status(CourseStatus.DRAFT)
                .build());
        return mapCourse(course);
    }

    @Override
    public CourseResponseDto addModule(CourseRequestDto request, Long userId) {
        Course course = instructorCourse(request.getCourseId(), userId);
        Module module = moduleRepository.save(Module.builder()
                .course(course)
                .title(request.getTitle())
                .sequenceOrder(request.getSequenceOrder())
                .build());
        return mapModule(module);
    }

    @Override
    public CourseResponseDto addLesson(CourseRequestDto request, Long userId) {
        Module module = getModule(request.getModuleId());
        checkCourseOwner(module.getCourse(), userId);
        lessonRepository.findByModuleModuleIdAndIsLatestVersionTrue(module.getModuleId())
                .forEach(lesson -> lesson.setIsLatestVersion(false));
        Lesson lesson = lessonRepository.save(Lesson.builder()
                .module(module)
                .title(request.getTitle())
                .contentType(request.getContentType())
                .contentPath(request.getContentPath())
                .sequenceOrder(request.getSequenceOrder())
                .versionNumber(1)
                .isLatestVersion(true)
                .tags(request.getTags())
                .category(request.getCategory())
                .prerequisites(request.getPrerequisites())
                .build());
        return mapLesson(lesson);
    }

    @Override
    public CourseResponseDto changeCourseStatus(Long courseId, CourseRequestDto request, Long userId) {
        Course course = instructorCourse(courseId, userId);
        CourseStatus next = request.getStatus();
        if (course.getStatus() == CourseStatus.ARCHIVED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Archived course cannot be changed");
        }
        if (course.getStatus() == CourseStatus.DRAFT && next == CourseStatus.ACTIVE) {
            if (!moduleRepository.existsByCourseCourseId(courseId) || !lessonRepository.existsByModuleCourseCourseId(courseId)) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Add at least one module and one lesson before publishing");
            }
        } else if (!(course.getStatus() == CourseStatus.ACTIVE && next == CourseStatus.ARCHIVED)) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Invalid course status change");
        }
        course.setStatus(next);
        return mapCourse(course);
    }

    @Override
    public CourseResponseDto uploadLessonContent(Long lessonId, CourseRequestDto request, Long userId) {
        Lesson lesson = getLesson(lessonId);
        checkCourseOwner(lesson.getModule().getCourse(), userId);
        validateFile(request.getContentType(), request.getFileName());
        lesson.setContentType(request.getContentType());
        lesson.setContentPath(request.getContentPath());
        return mapLesson(lesson);
    }

    @Override
    public CourseResponseDto addLessonVersion(Long lessonId, CourseRequestDto request, Long userId) {
        Lesson oldLesson = getLesson(lessonId);
        checkCourseOwner(oldLesson.getModule().getCourse(), userId);
        oldLesson.setIsLatestVersion(false);
        Lesson newLesson = lessonRepository.save(Lesson.builder()
                .module(oldLesson.getModule())
                .title(oldLesson.getTitle())
                .contentType(request.getContentType())
                .contentPath(request.getContentPath())
                .sequenceOrder(oldLesson.getSequenceOrder())
                .versionNumber(oldLesson.getVersionNumber() + 1)
                .isLatestVersion(true)
                .tags(request.getTags())
                .category(request.getCategory())
                .prerequisites(request.getPrerequisites())
                .build());
        return mapLesson(newLesson);
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> getCourses(Role role, Long userId) {
        if (role == Role.STUDENT) {
            return courseRepository.findByStatus(CourseStatus.ACTIVE).stream().map(this::mapCourse).toList();
        }
        if (role == Role.INSTRUCTOR) {
            Instructor instructor = getInstructor(userId);
            return courseRepository.findByInstructorInstructorId(instructor.getInstructorId()).stream().map(this::mapCourse).toList();
        }
        return courseRepository.findAll().stream().map(this::mapCourse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CourseResponseDto> searchLessons(String query) {
        return lessonRepository.findByTagsContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrPrerequisitesContainingIgnoreCase(query, query, query)
                .stream().map(this::mapLesson).toList();
    }

    private void validateFile(ContentType type, String fileName) {
        if (type == ContentType.PDF && (fileName == null || !fileName.toLowerCase().endsWith(".pdf"))) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "PDF lesson must use .pdf file");
        }
        if (type == ContentType.VIDEO && fileName != null && !fileName.toLowerCase().matches(".*\\.(mp4|mov|mkv)$")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Video lesson must use mp4, mov, or mkv");
        }
    }

    private Instructor getInstructor(Long userId) {
        return instructorRepository.findByUserUserId(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.FORBIDDEN, "Instructor profile not found"));
    }

    private Course instructorCourse(Long courseId, Long userId) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Course not found"));
        checkCourseOwner(course, userId);
        return course;
    }

    private void checkCourseOwner(Course course, Long userId) {
        if (!course.getInstructor().getUser().getUserId().equals(userId)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "This course belongs to another instructor");
        }
    }

    private Module getModule(Long moduleId) {
        return moduleRepository.findById(moduleId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Module not found"));
    }

    private Lesson getLesson(Long lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Lesson not found"));
    }

    private CourseResponseDto mapCourse(Course course) {
        return CourseResponseDto.builder().courseId(course.getCourseId()).title(course.getTitle())
                .description(course.getDescription()).status(course.getStatus()).build();
    }

    private CourseResponseDto mapModule(Module module) {
        return CourseResponseDto.builder().courseId(module.getCourse().getCourseId()).moduleId(module.getModuleId())
                .title(module.getTitle()).sequenceOrder(module.getSequenceOrder()).build();
    }

    private CourseResponseDto mapLesson(Lesson lesson) {
        return CourseResponseDto.builder().courseId(lesson.getModule().getCourse().getCourseId()).moduleId(lesson.getModule().getModuleId())
                .lessonId(lesson.getLessonId()).title(lesson.getTitle()).sequenceOrder(lesson.getSequenceOrder())
                .contentPath(lesson.getContentPath()).versionNumber(lesson.getVersionNumber()).build();
    }
}
