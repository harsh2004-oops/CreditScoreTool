package com.creditscore.user;

import com.creditscore.common.exception.DuplicateUserException;
import com.creditscore.common.security.AuthUser;
import com.creditscore.common.security.JwtService;
import com.creditscore.user.dto.LoginRequest;
import com.creditscore.user.dto.LoginResponse;
import com.creditscore.user.dto.RegisterRequest;
import com.creditscore.user.dto.UserDTO;
import com.creditscore.user.entity.User;
import com.creditscore.user.repository.UserRepository;
import com.creditscore.user.service.EmailService;
import com.creditscore.user.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock private UserRepository repository;
    @Mock private EmailService emailService;

    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    private final JwtService jwtService = new JwtService("unit-test-secret-unit-test-secret-1234", 5);
    private UserService service;

    @BeforeEach
    void setUp() { service = new UserService(repository, encoder, jwtService, emailService); }

    private RegisterRequest request() {
        RegisterRequest r = new RegisterRequest();
        r.setUsername("alice"); r.setPassword("Password1!"); r.setEmail("alice@example.com");
        return r;
    }

    @Test
    void registerCreatesCustomerAndSendsWelcomeEmail() {
        when(repository.save(any(User.class))).thenAnswer(inv -> { User u = inv.getArgument(0); u.setId(1L); return u; });
        UserDTO dto = service.register(request());
        assertEquals(AuthUser.CUSTOMER, dto.getRole());
        verify(emailService).send(eq("alice@example.com"), anyString(), anyString());
    }

    @Test
    void registerRejectsDuplicateUsername() {
        when(repository.existsByUsername("alice")).thenReturn(true);
        assertThrows(DuplicateUserException.class, () -> service.register(request()));
        verify(repository, never()).save(any());
    }

    @Test
    void loginReturnsTokenForValidCredentials() {
        User u = new User();
        u.setId(5L); u.setUsername("alice"); u.setEmail("alice@example.com"); u.setRole(AuthUser.CUSTOMER);
        u.setPassword(encoder.encode("Password1!"));
        when(repository.findByUsername("alice")).thenReturn(Optional.of(u));

        LoginRequest login = new LoginRequest();
        login.setUsername("alice"); login.setPassword("Password1!");
        LoginResponse response = service.login(login);

        assertEquals(5L, jwtService.parse(response.getToken()).getUserId());
    }

    @Test
    void loginFailsWithWrongPassword() {
        User u = new User();
        u.setUsername("alice"); u.setPassword(encoder.encode("Password1!"));
        when(repository.findByUsername("alice")).thenReturn(Optional.of(u));

        LoginRequest login = new LoginRequest();
        login.setUsername("alice"); login.setPassword("wrong");
        assertThrows(BadCredentialsException.class, () -> service.login(login));
    }
}
