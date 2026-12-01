package com.techm.cprp.config;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.UserRepository;

@Component
@ConditionalOnProperty(
    name = "app.seed.enabled",
    havingValue = "true"
)
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin.email}")
    private String adminEmail;

    @Value("${app.seed.admin.password}")
    private String adminPassword;

    @Value("${app.seed.head.email}")
    private String headEmail;

    @Value("${app.seed.head.password}")
    private String headPassword;

    public DataInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {

        createUserIfNotExists(
                "Administrator",
                adminEmail,
                adminPassword,
                Role.ADMIN
        );

        createUserIfNotExists(
                "Department Head",
                headEmail,
                headPassword,
                Role.HEAD
        );
    }

    private void createUserIfNotExists(
            String username,
            String email,
            String password,
            Role role) {

        if (userRepository.existsByEmail(email)) {
            return;
        }

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Initial account password is missing"
            );
        }

        User user = new User();

        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(role);
        user.setEnabled(true);
        user.setApproved(true);

        userRepository.save(user);

        System.out.println(
                "Initial account created: " + role
        );
    }
}
