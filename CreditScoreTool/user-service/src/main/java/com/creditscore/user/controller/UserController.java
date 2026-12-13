package com.creditscore.user.controller;

import com.creditscore.common.security.AccessGuard;
import com.creditscore.user.dto.*;
import com.creditscore.user.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) { this.userService = userService; }

    @PostMapping("/register")
    public ResponseEntity<UserDTO> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return userService.login(request);
    }

    @GetMapping("/me")
    public UserDTO me() {
        return userService.getById(AccessGuard.current().getUserId());
    }

    @GetMapping("/{id}")
    public UserDTO byId(@PathVariable Long id) {
        AccessGuard.requireSelfOrOfficer(id);
        return userService.getById(id);
    }
}
