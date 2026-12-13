package com.hrm.auth.controller;

import com.hrm.auth.dto.*;
import com.hrm.auth.exception.ApiException;
import com.hrm.auth.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/api/auth/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest req) {
        return authService.login(req);
    }

    @PostMapping("/api/auth/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse register(@Valid @RequestBody RegisterRequest req,
                                 @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireAdmin(role); // chỉ ADMIN được cấp tài khoản mới
        return authService.register(req);
    }

    @GetMapping("/api/users")
    public List<UserResponse> users(@RequestHeader(value = "X-User-Role", required = false) String role) {
        requireAdmin(role);
        return authService.findAll();
    }

    @PatchMapping("/api/users/{id}/toggle")
    public UserResponse toggle(@PathVariable Long id,
                               @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireAdmin(role);
        return authService.toggle(id);
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Chỉ ADMIN được thực hiện thao tác này");
        }
    }
}
