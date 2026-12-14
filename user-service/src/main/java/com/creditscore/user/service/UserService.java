package com.creditscore.user.service;

import com.creditscore.common.exception.DuplicateUserException;
import com.creditscore.common.exception.UserNotFoundException;
import com.creditscore.common.security.AuthUser;
import com.creditscore.common.security.JwtService;
import com.creditscore.user.dto.*;
import com.creditscore.user.entity.User;
import com.creditscore.user.repository.UserRepository;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final EmailService emailService;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, EmailService emailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.emailService = emailService;
    }

    /** Public registration always creates a CUSTOMER; the role can never be chosen by the caller. */
    public UserDTO register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new DuplicateUserException("Username already taken");
        }
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateUserException("Email already registered");
        }
        User user = new User();
        user.setUsername(request.getUsername());
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(AuthUser.CUSTOMER);
        user = userRepository.save(user);

        emailService.send(user.getEmail(), "Welcome to Credit Score Tool",
                "Hi " + user.getUsername() + ", your account has been created. You can now log in and view your credit score.");
        return toDto(user);
    }

    public LoginResponse login(LoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BadCredentialsException("Invalid username or password");
        }
        String token = jwtService.generate(new AuthUser(user.getId(), user.getUsername(), user.getEmail(), user.getRole()));
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getEmail(), user.getRole());
    }

    public UserDTO getById(Long id) {
        return userRepository.findById(id).map(this::toDto)
                .orElseThrow(() -> new UserNotFoundException("User " + id + " not found"));
    }

    private UserDTO toDto(User u) { return new UserDTO(u.getId(), u.getUsername(), u.getEmail(), u.getRole()); }
}
