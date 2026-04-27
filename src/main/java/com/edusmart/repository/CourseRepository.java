package com.edusmart.repository;

import com.edusmart.entity.Course;
import com.edusmart.enums.CourseStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByInstructorInstructorId(Long instructorId);
    List<Course> findByStatus(CourseStatus status);
}
