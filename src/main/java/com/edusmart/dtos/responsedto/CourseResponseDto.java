package com.edusmart.dtos.responsedto;

import com.edusmart.enums.CourseStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CourseResponseDto {
    private Long courseId;
    private Long moduleId;
    private Long lessonId;
    private String title;
    private String description;
    private CourseStatus status;
    private Integer sequenceOrder;
    private String contentPath;
    private Integer versionNumber;
}
