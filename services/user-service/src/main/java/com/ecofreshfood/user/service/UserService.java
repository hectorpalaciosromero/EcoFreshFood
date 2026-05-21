package com.ecofreshfood.user.service;

import com.ecofreshfood.user.messaging.UserEventPublisher;
import com.ecofreshfood.user.model.dto.UserDtos;
import com.ecofreshfood.user.model.entity.User;
import com.ecofreshfood.user.repository.UserRepository;
import com.ecofreshfood.user.security.JwtUtil;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Core business logic for user management and authentication.
 * Integrates BCrypt password hashing, JWT token generation, and RabbitMQ event publishing.
 */
@Service
@Slf4j
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserEventPublisher eventPublisher;

    public UserDtos.AuthResponse register(UserDtos.RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered: " + request.getEmail());
        }

        User user = User.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .phone(request.getPhone())
                .address(request.getAddress())
                .role(request.getRole() != null ? request.getRole() : User.UserRole.CUSTOMER)
                .active(true)
                .build();

        User saved = userRepository.save(user);
        log.info("New user registered: {} | role: {}", saved.getEmail(), saved.getRole());

        // Publish registration event to RabbitMQ
        eventPublisher.publishUserRegistered(saved.getId(), saved.getEmail(), saved.getRole().name());

        String token = jwtUtil.generateToken(saved.getId(), saved.getEmail(), saved.getRole().name());
        return buildAuthResponse(token, saved);
    }

    @Transactional(readOnly = true)
    public UserDtos.AuthResponse login(UserDtos.LoginRequest request) {
        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));

        if (!user.isActive()) {
            throw new BadCredentialsException("Account is disabled");
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Failed login attempt for: {}", request.getEmail());
            throw new BadCredentialsException("Invalid credentials");
        }

        log.info("Successful login: {} | role: {}", user.getEmail(), user.getRole());
        String token = jwtUtil.generateToken(user.getId(), user.getEmail(), user.getRole().name());
        return buildAuthResponse(token, user);
    }

    @Transactional(readOnly = true)
    public List<UserDtos.UserResponse> findAllUsers() {
        return userRepository.findAll().stream()
                .map(this::toUserResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserDtos.UserResponse findById(Long id) {
        return userRepository.findById(id)
                .map(this::toUserResponse)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
    }

    public UserDtos.UserResponse updateUser(Long id, UserDtos.UpdateUserRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));

        if (request.getFirstName() != null) user.setFirstName(request.getFirstName());
        if (request.getLastName() != null) user.setLastName(request.getLastName());
        if (request.getPhone() != null) user.setPhone(request.getPhone());
        if (request.getAddress() != null) user.setAddress(request.getAddress());

        return toUserResponse(userRepository.save(user));
    }

    public void deactivateUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User not found: " + id));
        user.setActive(false);
        userRepository.save(user);
        log.info("User deactivated: {}", user.getEmail());
    }

    private UserDtos.AuthResponse buildAuthResponse(String token, User user) {
        UserDtos.AuthResponse response = new UserDtos.AuthResponse();
        response.setToken(token);
        response.setExpiresIn(jwtUtil.getExpirationMs());
        response.setUser(toUserResponse(user));
        return response;
    }

    private UserDtos.UserResponse toUserResponse(User user) {
        UserDtos.UserResponse r = new UserDtos.UserResponse();
        r.setId(user.getId());
        r.setFirstName(user.getFirstName());
        r.setLastName(user.getLastName());
        r.setEmail(user.getEmail());
        r.setPhone(user.getPhone());
        r.setAddress(user.getAddress());
        r.setRole(user.getRole().name());
        r.setActive(user.isActive());
        r.setCreatedAt(user.getCreatedAt() != null ? user.getCreatedAt().toString() : null);
        return r;
    }
}

