package com.edusmart;

import com.edusmart.entity.User;
import com.edusmart.enums.Role;
import com.edusmart.enums.UserStatus;
import com.edusmart.repository.UserRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
@RequiredArgsConstructor
public class EduSmartMiniApplication {

    public static void main(String[] args) {
        SpringApplication.run(EduSmartMiniApplication.class, args);
    }

    @Bean
    CommandLineRunner createDefaultAdmin(UserRepository userRepository,
                                         PasswordEncoder passwordEncoder,
                                         @Value("${app.admin.email}") String email,
                                         @Value("${app.admin.password}") String password) {
        return args -> {
            if (userRepository.findByEmail(email).isEmpty()) {
                User admin = User.builder()
                        .fullName("EduSmart Admin")
                        .email(email)
                        .password(passwordEncoder.encode(password))
                        .role(Role.ADMIN)
                        .status(UserStatus.ACTIVE)
                        .createdAt(LocalDateTime.now())
                        .build();
                userRepository.save(admin);
            }
        };
    }
}
