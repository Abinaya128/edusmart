package com.edusmart.dtos.requestdto;

import com.edusmart.enums.AssessmentType;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class AssessmentRequestDto {
    private Long assessmentId;
    private Long courseId;
    private String title;
    private AssessmentType type;
    private Integer durationInMinutes;
    private BigDecimal maxScore;
    private BigDecimal passingScore;
    private Integer allowedAttempts;
    private Boolean negativeMarking;
    private Boolean shuffleQuestions;
    private BigDecimal score;
}
