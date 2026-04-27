package com.edusmart.service;

import com.edusmart.dtos.requestdto.ApprovalRequestDto;
import com.edusmart.dtos.requestdto.LoginRequestDto;
import com.edusmart.dtos.requestdto.RegisterRequestDto;
import com.edusmart.dtos.responsedto.AuthResponseDto;
import com.edusmart.dtos.responsedto.UserResponseDto;
import com.edusmart.entity.Instructor;
import com.edusmart.entity.Student;
import com.edusmart.entity.User;
import com.edusmart.enums.Role;
import com.edusmart.enums.UserStatus;
import com.edusmart.exceptions.ApiException;
import com.edusmart.repository.InstructorRepository;
import com.edusmart.repository.StudentRepository;
import com.edusmart.repository.UserRepository;
import com.edusmart.security.JwtService;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final InstructorRepository instructorRepository;
    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Override
    public UserResponseDto registerStudent(RegisterRequestDto request) {
        User user = createUser(request, Role.STUDENT);
        Student student = studentRepository.save(Student.builder().user(user).build());
        user.setStudent(student);
        return mapUser(user);
    }

    @Override
    public UserResponseDto registerInstructor(RegisterRequestDto request) {
        if (!StringUtils.hasText(request.getQualification()) || !StringUtils.hasText(request.getSpecialization())
                || request.getYearsOfExperience() == null || !StringUtils.hasText(request.getInstructorBio())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Instructor details are required");
        }
        User user = createUser(request, Role.INSTRUCTOR);
        Instructor instructor = instructorRepository.save(Instructor.builder()
                .user(user)
                .qualification(request.getQualification())
                .specialization(request.getSpecialization())
                .yearsOfExperience(request.getYearsOfExperience())
                .instructorBio(request.getInstructorBio())
                .build());
        user.setInstructor(instructor);
        return mapUser(user);
    }

    @Override
    public AuthResponseDto login(LoginRequestDto request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password"));
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new ApiException(HttpStatus.FORBIDDEN, "User is not approved by admin");
        }
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new ApiException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
        }
        user.setLastLogin(LocalDateTime.now());
        return new AuthResponseDto(jwtService.generateToken(user.getEmail()), mapUser(user));
    }

    @Override
    public UserResponseDto approveOrRejectUser(Long userId, ApprovalRequestDto request, Long adminId) {
        if (request.getStatus() != UserStatus.ACTIVE && request.getStatus() != UserStatus.REJECTED) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Use ACTIVE or REJECTED for approval");
        }
        User user = getUser(userId);
        user.setStatus(request.getStatus());
        user.setApprovedByAdminId(adminId);
        user.setApprovalDate(LocalDateTime.now());
        return mapUser(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDto> viewUsers(Role role, UserStatus status) {
        List<User> users;
        if (role != null && status != null) users = userRepository.findByRoleAndStatus(role, status);
        else if (role != null) users = userRepository.findByRole(role);
        else if (status != null) users = userRepository.findByStatus(status);
        else users = userRepository.findAll();
        return users.stream().map(this::mapUser).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getProfile(Long userId) {
        return mapUser(getUser(userId));
    }

    private User createUser(RegisterRequestDto request, Role role) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ApiException(HttpStatus.CONFLICT, "Email already exists");
        }
        User user = User.builder()
                .fullName(request.getFullName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(role)
                .status(UserStatus.PENDING_APPROVAL)
                .phoneNumber(request.getPhoneNumber())
                .dateOfBirth(request.getDateOfBirth())
                .gender(request.getGender())
                .address(request.getAddress())
                .build();
        return userRepository.save(user);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "User not found"));
    }

    private UserResponseDto mapUser(User user) {
        Instructor instructor = user.getInstructor();
        Student student = user.getStudent();
        return UserResponseDto.builder()
                .userId(user.getUserId())
                .studentId(student == null ? null : student.getStudentId())
                .instructorId(instructor == null ? null : instructor.getInstructorId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(user.getRole())
                .status(user.getStatus())
                .qualification(instructor == null ? null : instructor.getQualification())
                .specialization(instructor == null ? null : instructor.getSpecialization())
                .yearsOfExperience(instructor == null ? null : instructor.getYearsOfExperience())
                .instructorBio(instructor == null ? null : instructor.getInstructorBio())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
