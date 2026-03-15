package com.reffersync.config;

import com.reffersync.model.User;
import com.reffersync.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Autowired private UserRepository userRepository;
    @Autowired private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedEmployee();
    }

    private void seedAdmin() {
        if (userRepository.existsByEmail("admin@reffersync.com")) return;
        User admin = User.builder()
                .name("HR Admin")
                .email("admin@reffersync.com")
                .password(passwordEncoder.encode("admin123"))
                .role(User.Role.ADMIN)
                .department("Human Resources")
                .employeeId("EMP-ADMIN-001")
                .build();
        userRepository.save(admin);
        log.info("✅ Seeded admin user  → email: admin@reffersync.com  password: admin123");
    }

    private void seedEmployee() {
        if (userRepository.existsByEmail("alex@reffersync.com")) return;
        User emp = User.builder()
                .name("Alex Johnson")
                .email("alex@reffersync.com")
                .password(passwordEncoder.encode("employee123"))
                .role(User.Role.EMPLOYEE)
                .department("Engineering")
                .employeeId("EMP-001")
                .build();
        userRepository.save(emp);
        log.info("✅ Seeded employee    → email: alex@reffersync.com   password: employee123");
    }
}
