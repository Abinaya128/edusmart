package com.edusmart.entity;

import com.edusmart.enums.ContentType;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.*;

@Entity
@Table(name = "lessons")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Lesson {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long lessonId;

    @ManyToOne
    @JoinColumn(name = "module_id", nullable = false)
    private Module module;

    private String title;

    @Enumerated(EnumType.STRING)
    private ContentType contentType;

    private String contentPath;
    private Integer sequenceOrder;
    private Integer versionNumber;
    private Boolean isLatestVersion;
    private String tags;
    private String category;
    private String prerequisites;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    public void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
