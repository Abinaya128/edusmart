package com.edusmart.dtos.requestdto;

import com.edusmart.enums.ContentType;
import com.edusmart.enums.CourseStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CourseRequestDto {
    private Long courseId;
    private Long moduleId;
    private Long lessonId;
    private String title;
    private String description;
    private Integer sequenceOrder;
    private ContentType contentType;
    private String contentPath;
    private String fileName;
    private String tags;
    private String category;
    private String prerequisites;
    private CourseStatus status;
}
