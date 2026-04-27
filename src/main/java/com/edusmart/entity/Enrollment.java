package com.edusmart.entity;

import com.edusmart.enums.CompletionStatus;
import com.edusmart.enums.EnrollmentType;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "enrollments")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Enrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long enrollmentId;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    private LocalDate enrollmentDate;

    @Enumerated(EnumType.STRING)
    private EnrollmentType enrollmentType;

    private BigDecimal attendancePercentage;

    @Enumerated(EnumType.STRING)
    private CompletionStatus completionStatus;

    private LocalDateTime lastAccessedDate;
}
