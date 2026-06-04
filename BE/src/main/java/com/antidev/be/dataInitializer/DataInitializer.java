package com.antidev.be.dataInitializer;

import com.antidev.be.entity.Role;
import com.antidev.be.entity.User;
import com.antidev.be.repository.RoleRepository;
import com.antidev.be.repository.UserRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class DataInitializer implements CommandLineRunner {

    PasswordEncoder passwordEncoder;
    UserRepository userRepository;
    RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        seedUsers();
    }

    private void seedUsers() {
        Role adminRole = createRoleIfNotExist("ADMIN", "System Administrator");
        Role mentorRole = createRoleIfNotExist("MENTOR", "Skill Mentor");
        Role learnerRole = createRoleIfNotExist("LEARNER", "Skill Learner");

        if (userRepository.count() == 0) {
            User admin = User.builder()
                    .userName("Admin")
                    .gender("Other")
                    .email("admin@gmail.com")
                    .passwordHash(passwordEncoder.encode("12345678"))
                    .phone("1234567890")
                    .dateOfBirth(LocalDate.of(1995, 1, 1))
                    .role(adminRole)
                    .active(true)
                    .build();

            User mentor = User.builder()
                    .userName("Mentor")
                    .gender("Female")
                    .email("mentor@gmail.com")
                    .passwordHash(passwordEncoder.encode("12345678"))
                    .phone("0123456789")
                    .dateOfBirth(LocalDate.of(1990, 1, 2))
                    .role(mentorRole)
                    .active(true)
                    .build();

            User learner = User.builder()
                    .userName("Learner")
                    .gender("Male")
                    .email("learner@gmail.com")
                    .passwordHash(passwordEncoder.encode("12345678"))
                    .phone("0987654321")
                    .dateOfBirth(LocalDate.of(2000, 1, 2))
                    .role(learnerRole)
                    .active(true)
                    .build();

            userRepository.saveAll(List.of(admin, mentor, learner));
        }
    }

    private Role createRoleIfNotExist(String roleName, String description) {
        return roleRepository.findByRoleName(roleName)
                .orElseGet(() -> roleRepository.save(
                        Role.builder()
                                .roleName(roleName)
                                .description(description)
                                .active(true)
                                .build()
                ));
    }
}
