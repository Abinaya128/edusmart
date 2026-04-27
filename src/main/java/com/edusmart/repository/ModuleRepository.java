package com.edusmart.repository;

import com.edusmart.entity.Module;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ModuleRepository extends JpaRepository<Module, Long> {
    List<Module> findByCourseCourseIdOrderBySequenceOrder(Long courseId);
    boolean existsByCourseCourseId(Long courseId);
}
