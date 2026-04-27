package com.edusmart.dtos.responsedto;

import com.edusmart.enums.Role;
import com.edusmart.enums.UserStatus;
import java.time.LocalDateTime;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserResponseDto {
    private Long userId;
    private Long studentId;
    private Long instructorId;
    private String fullName;
    private String email;
    private Role role;
    private UserStatus status;
    private String qualification;
    private String specialization;
    private Integer yearsOfExperience;
    private String instructorBio;
    private LocalDateTime createdAt;
}
