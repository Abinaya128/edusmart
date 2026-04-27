package com.edusmart.controllers;

import com.edusmart.dtos.requestdto.ApprovalRequestDto;
import com.edusmart.dtos.responsedto.UserResponseDto;
import com.edusmart.enums.Role;
import com.edusmart.enums.UserStatus;
import com.edusmart.security.UserDetailsImpl;
import com.edusmart.service.UserService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PatchMapping("/{userId}/approval")
    @PreAuthorize("hasRole('ADMIN')")
    public UserResponseDto approveOrReject(@PathVariable Long userId,
                                           @Valid @RequestBody ApprovalRequestDto request,
                                           @AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return userService.approveOrRejectUser(userId, request, loggedInUser.getUser().getUserId());
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<UserResponseDto> viewUsers(@RequestParam(required = false) Role role,
                                           @RequestParam(required = false) UserStatus status) {
        return userService.viewUsers(role, status);
    }

    @GetMapping("/profile")
    public UserResponseDto profile(@AuthenticationPrincipal UserDetailsImpl loggedInUser) {
        return userService.getProfile(loggedInUser.getUser().getUserId());
    }
}
