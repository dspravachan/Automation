package com.placement.config;

import com.placement.entity.Role;
import com.placement.entity.User;
import com.placement.repository.UserRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Configuration
@ConditionalOnProperty(
        name = "app.admin.bootstrap-enabled",
        havingValue = "true"
)
public class AdminBootstrapConfig {

    @Bean
    public CommandLineRunner bootstrapAdmin(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            @Value("${ADMIN_EMAIL:}") String adminEmail,
            @Value("${ADMIN_PASSWORD:}") String adminPassword) {

        return args -> {

            if (adminEmail == null || adminEmail.isBlank()) {
                throw new IllegalStateException(
                        "ADMIN_EMAIL environment variable is required."
                );
            }

            if (adminPassword == null
                    || adminPassword.length() < 12
                    || adminPassword.getBytes(StandardCharsets.UTF_8).length > 72) {
                throw new IllegalStateException(
                        "Admin password must be at least 12 characters and no more than 72 UTF-8 bytes."
                );
            }

            String email = adminEmail.trim().toLowerCase(Locale.ROOT);

            var existing = userRepository.findByEmailIgnoreCase(email);

            if (existing.isPresent()) {

                if (existing.get().getRole() != Role.ADMIN) {
                    throw new IllegalStateException(
                            "This email already belongs to a non-admin account. Use a different admin email."
                    );
                }

                System.out.println("Admin account already exists: " + email);
                return;
            }

            User admin = new User();
            admin.setFullName("System Administrator");
            admin.setEmail(email);
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);

            userRepository.save(admin);

            System.out.println("Admin account created successfully: " + email);
        };
    }
}