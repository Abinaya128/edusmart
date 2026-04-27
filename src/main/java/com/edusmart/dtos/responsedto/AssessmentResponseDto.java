package com.edusmart.dtos.responsedto;

import com.edusmart.enums.AssessmentStatus;
import com.edusmart.enums.ResultStatus;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AssessmentResponseDto {
    private Long assessmentId;
    private Long gradeId;
    private String title;
    private BigDecimal maxScore;
    private BigDecimal score;
    private AssessmentStatus status;
    private ResultStatus resultStatus;
}
