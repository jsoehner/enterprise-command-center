package com.camel.aggregator.config;

import com.camel.aggregator.model.User;
import com.camel.aggregator.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.HexFormat;

@Configuration
public class DatabaseInitializer {

    private static final Logger log = LoggerFactory.getLogger(DatabaseInitializer.class);

    /** SHA-256 digest of the retired legacy default credential, rejected on startup. */
    private static final String RETIRED_DEFAULT_SHA256 =
            "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private org.springframework.core.env.Environment environment;

    @Value("${app.admin.username:admin}")
    private String adminUsername;

    // No hard-coded fallback secret (CWE-798): an unset password is handled explicitly below.
    @Value("${app.admin.password:}")
    private String adminPassword;

    @Bean
    public CommandLineRunner initDatabase() {
        return args -> {
            boolean isProd = Arrays.asList(environment.getActiveProfiles()).contains("prod");
            boolean weakPassword = adminPassword == null || adminPassword.isBlank()
                    || isRetiredDefault(adminPassword);

            if (isProd && (weakPassword || "admin".equalsIgnoreCase(adminUsername))) {
                throw new IllegalStateException("CRITICAL SECURITY VIOLATION: Default admin credentials detected in production profile ('prod'). ADMIN_PASSWORD and ADMIN_USERNAME must be set securely.");
            }

            String effectivePassword = adminPassword;
            if (weakPassword) {
                // Non-production fallback: never ship a guessable static password. Generate a
                // strong one-time password per start-up (same approach as Spring Boot's
                // generated security password) and surface it only in the local log.
                effectivePassword = generatePassword();
                log.warn("ADMIN_PASSWORD is unset or uses the insecure legacy default. "
                        + "Using generated admin password for user '{}': {}  "
                        + "(set ADMIN_PASSWORD to choose your own; this fallback is disabled in the 'prod' profile)",
                        adminUsername, effectivePassword);
            }

            if (userRepository.findByUsername(adminUsername).isEmpty()) {
                User admin = new User(adminUsername, passwordEncoder.encode(effectivePassword), "ROLE_ADMIN");
                userRepository.save(admin);
                log.info("Admin user '{}' created.", adminUsername);
            }
        };
    }

    static String generatePassword() {
        byte[] bytes = new byte[18];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static boolean isRetiredDefault(String candidate) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(candidate.getBytes(StandardCharsets.UTF_8));
            return RETIRED_DEFAULT_SHA256.equals(HexFormat.of().formatHex(digest));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 unavailable", e);
        }
    }
}
