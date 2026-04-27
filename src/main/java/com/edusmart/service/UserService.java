package com.edusmart.service;

import com.edusmart.dtos.requestdto.ApprovalRequestDto;
import com.edusmart.dtos.requestdto.LoginRequestDto;
import com.edusmart.dtos.requestdto.RegisterRequestDto;
import com.edusmart.dtos.responsedto.AuthResponseDto;
import com.edusmart.dtos.responsedto.UserResponseDto;
import com.edusmart.enums.Role;
import com.edusmart.enums.UserStatus;
import java.util.List;

public interface UserService {
    UserResponseDto registerStudent(RegisterRequestDto request);
    UserResponseDto registerInstructor(RegisterRequestDto request);
    AuthResponseDto login(LoginRequestDto request);
    UserResponseDto approveOrRejectUser(Long userId, ApprovalRequestDto request, Long adminId);
    List<UserResponseDto> viewUsers(Role role, UserStatus status);
    UserResponseDto getProfile(Long userId);
}
