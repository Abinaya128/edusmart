package com.edusmart.repository;

import com.edusmart.entity.Lesson;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LessonRepository extends JpaRepository<Lesson, Long> {
    boolean existsByModuleCourseCourseId(Long courseId);
    List<Lesson> findByModuleModuleIdAndIsLatestVersionTrue(Long moduleId);
    List<Lesson> findByModuleModuleIdAndTitleOrderByVersionNumberDesc(Long moduleId, String title);
    List<Lesson> findByTagsContainingIgnoreCaseOrCategoryContainingIgnoreCaseOrPrerequisitesContainingIgnoreCase(
            String tags, String category, String prerequisites);
}
