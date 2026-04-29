package bank.application.mvp.userauth.service;

import bank.application.mvp.shared.JwtUtils;
import bank.application.mvp.userauth.dto.LoginRequest;
import bank.application.mvp.userauth.dto.LoginResponse;
import bank.application.mvp.userauth.dto.RegisterRequest;
import bank.application.mvp.userauth.dto.RegisterResponse;
import bank.application.mvp.userauth.entity.User;
import bank.application.mvp.userauth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @Value("${application.jwt.expiration:3600}")
    private Integer jwtExpiration;

    @Transactional
    public RegisterResponse register(RegisterRequest request) {
        log.info("Registering new user with email: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            log.warn("Registration failed: Email already exists - {}", request.getEmail());
            throw new IllegalArgumentException("Email already exists");
        }

        // Hash password
        String passwordHash = passwordEncoder.encode(request.getPassword());

        // Create user entity
        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .passwordHash(passwordHash)
                .build();

        // Save user
        User savedUser = userRepository.save(user);
        log.info("User registered successfully with ID: {}", savedUser.getId());

        return RegisterResponse.builder()
                .userId(savedUser.getId())
                .email(savedUser.getEmail())
                .createdAt(savedUser.getCreatedAt())
                .build();
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());

        // Find user by email
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> {
                    log.warn("Login failed: Invalid credentials for email - {}", request.getEmail());
                    return new IllegalArgumentException("Invalid credentials");
                });

        // Verify password
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            log.warn("Login failed: Invalid password for email - {}", request.getEmail());
            throw new IllegalArgumentException("Invalid credentials");
        }

        // Generate JWT token
        String token = jwtUtils.generateToken(user.getId().toString());
        log.info("Login successful for user ID: {}", user.getId());

        return LoginResponse.builder()
                .token(token)
                .expiresIn(jwtExpiration)
                .build();
    }
}
