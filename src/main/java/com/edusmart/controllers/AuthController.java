package com.edusmart.controllers;

import com.edusmart.dtos.requestdto.LoginRequestDto;
import com.edusmart.dtos.requestdto.RegisterRequestDto;
import com.edusmart.dtos.responsedto.AuthResponseDto;
import com.edusmart.dtos.responsedto.UserResponseDto;
import com.edusmart.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/register/student")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto registerStudent(@Valid @RequestBody RegisterRequestDto request) {
        return userService.registerStudent(request);
    }

    @PostMapping("/register/instructor")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponseDto registerInstructor(@Valid @RequestBody RegisterRequestDto request) {
        return userService.registerInstructor(request);
    }

    @PostMapping("/login")
    public AuthResponseDto login(@Valid @RequestBody LoginRequestDto request) {
        return userService.login(request);
    }
}
