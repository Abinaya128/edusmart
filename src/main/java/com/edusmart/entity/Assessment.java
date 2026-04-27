package com.edusmart.entity;

import com.edusmart.enums.AssessmentStatus;
import com.edusmart.enums.AssessmentType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "assessments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Assessment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long assessmentId;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private String title;

    @Enumerated(EnumType.STRING)
    private AssessmentType type;

    private Integer durationInMinutes;
    private BigDecimal maxScore;
    private BigDecimal passingScore;
    private Integer allowedAttempts;
    private Boolean negativeMarking;
    private Boolean shuffleQuestions;

    @Enumerated(EnumType.STRING)
    private AssessmentStatus status;

    private LocalDateTime publishedAt;
}
