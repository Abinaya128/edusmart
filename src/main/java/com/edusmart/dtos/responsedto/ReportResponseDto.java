package com.edusmart.dtos.responsedto;

import com.edusmart.enums.RiskLevel;
import java.math.BigDecimal;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReportResponseDto {
    private Long reportId;
    private Long studentId;
    private Long courseId;
    private BigDecimal completionRate;
    private BigDecimal averageScore;
    private String attendanceSummary;
    private RiskLevel riskLevel;
}
