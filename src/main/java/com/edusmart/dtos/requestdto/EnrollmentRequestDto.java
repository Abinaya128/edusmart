package com.edusmart.dtos.requestdto;

import com.edusmart.enums.CompletionStatus;
import com.edusmart.enums.EnrollmentType;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class EnrollmentRequestDto {
    private Long courseId;
    private Long enrollmentId;
    private EnrollmentType enrollmentType;
    private BigDecimal attendancePercentage;
    private CompletionStatus completionStatus;
}
