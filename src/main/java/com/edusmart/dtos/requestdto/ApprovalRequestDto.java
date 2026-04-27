package com.edusmart.dtos.requestdto;

import com.edusmart.enums.UserStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ApprovalRequestDto {
    @NotNull
    private UserStatus status;
}
