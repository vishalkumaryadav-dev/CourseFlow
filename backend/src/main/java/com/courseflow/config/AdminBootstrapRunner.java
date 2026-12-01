package com.courseflow.config;

import com.courseflow.entity.Role;
import com.courseflow.entity.User;
import com.courseflow.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Bootstraps an initial ADMIN user in production when ADMIN_EMAIL and ADMIN_PASSWORD are provided.
 * Idempotent: skips if the email already exists. Never logs or stores plaintext passwords.
 */
@Component
public class AdminBootstrapRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(AdminBootstrapRunner.class);

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.admin.bootstrap-email:}")
    private String adminEmail;

    @Value("${app.admin.bootstrap-password:}")
    private String adminPassword;

    @Value("${app.admin.bootstrap-name:Platform Admin}")
    private String adminName;

    public AdminBootstrapRunner(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (adminEmail == null || adminEmail.isBlank() || adminPassword == null || adminPassword.isBlank()) {
            return;
        }
        String normalized = adminEmail.trim().toLowerCase();
        if (!userRepository.existsByEmailIgnoreCase(normalized)) {
            User admin = new User(
                    (adminName == null || adminName.isBlank()) ? "Platform Admin" : adminName.trim(),
                    normalized,
                    passwordEncoder.encode(adminPassword),
                    Role.ADMIN
            );
            userRepository.save(admin);
            log.info("Bootstrapped initial ADMIN account for {}", normalized);
        }
    }
}
