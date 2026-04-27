package com.edusmart.entity;

import com.edusmart.enums.RiskLevel;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "performance_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PerformanceReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reportId;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private BigDecimal completionRate;
    private BigDecimal averageScore;
    private String attendanceSummary;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    private LocalDateTime generatedDate;
}
