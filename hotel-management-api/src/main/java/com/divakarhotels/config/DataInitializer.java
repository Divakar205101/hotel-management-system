package com.divakarhotels.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.divakarhotels.domain.Role;
import com.divakarhotels.domain.RoleName;
import com.divakarhotels.domain.User;
import com.divakarhotels.repo.RoleRepository;
import com.divakarhotels.repo.UserRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        Role adminRole = roleRepository.findByRoleName(RoleName.ADMIN)
                .orElseGet(() -> roleRepository.save(Role.builder()
                        .roleName(RoleName.ADMIN)
                        .description("System administrator")
                        .build()));

        if (!userRepository.existsByEmail("admin@gmail.com")) {
            User adminUser = User.builder()
                    .firstName("System")
                    .lastName("Admin")
                    .email("admin@gmail.com")
                    .phoneNumber("+15551234567")
                    .password(passwordEncoder.encode("Admin@123"))
                    .enabled(Boolean.TRUE)
                    .accountLocked(Boolean.FALSE)
                    .role(adminRole)
                    .build();

            userRepository.save(adminUser);
        }
    }
}
