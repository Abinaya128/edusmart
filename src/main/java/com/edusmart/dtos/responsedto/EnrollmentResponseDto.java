package com.edusmart.dtos.responsedto;

import com.edusmart.enums.CompletionStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class EnrollmentResponseDto {
    private Long enrollmentId;
    private Long studentId;
    private Long courseId;
    private String courseTitle;
    private LocalDate enrollmentDate;
    private BigDecimal attendancePercentage;
    private CompletionStatus completionStatus;
}
