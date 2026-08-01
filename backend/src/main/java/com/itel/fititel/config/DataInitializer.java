package com.itel.fititel.config;

import com.itel.fititel.domain.entity.Role;
import com.itel.fititel.domain.entity.User;
import com.itel.fititel.domain.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.time.LocalDate;

@Component
@ConditionalOnProperty(prefix = "app.bootstrap.admin", name = "enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final String adminEmail;
    private final String adminPassword;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder,
                           @org.springframework.beans.factory.annotation.Value("${app.bootstrap.admin.email}") String adminEmail,
                           @org.springframework.beans.factory.annotation.Value("${app.bootstrap.admin.password}") String adminPassword) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.adminEmail = adminEmail;
        this.adminPassword = adminPassword;
        Assert.hasText(adminEmail, "BOOTSTRAP_ADMIN_EMAIL is required when bootstrap is enabled");
        Assert.hasText(adminPassword, "BOOTSTRAP_ADMIN_PASSWORD is required when bootstrap is enabled");
    }

    @Override
    @Transactional
    public void run(String... args) {
        userRepository.findByEmailAndDeletedAtIsNull(adminEmail)
                .ifPresentOrElse(user -> {
                    if (user.getRole() != Role.ADMIN) {
                        user.setRole(Role.ADMIN);
                        userRepository.save(user);
                        log.info("Bootstrap administrator role updated");
                    }
                }, () -> {
                    User admin = User.builder()
                            .firstName("Admin")
                            .lastName("FITITEL")
                            .dateOfBirth(LocalDate.of(1990, 1, 1))
                            .email(adminEmail)
                            .passwordHash(passwordEncoder.encode(adminPassword))
                            .role(Role.ADMIN)
                            .build();
                    userRepository.save(admin);
                    log.info("Bootstrap administrator created");
                });
    }
}
