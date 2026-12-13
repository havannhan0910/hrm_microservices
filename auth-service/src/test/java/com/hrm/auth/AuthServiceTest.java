package com.hrm.auth;

import com.hrm.auth.dto.AuthResponse;
import com.hrm.auth.dto.LoginRequest;
import com.hrm.auth.dto.RegisterRequest;
import com.hrm.auth.exception.ApiException;
import com.hrm.auth.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class AuthServiceTest {

    @Autowired
    AuthService authService;

    @Test
    void loginWithSeededAdminReturnsToken() {
        AuthResponse res = authService.login(new LoginRequest("admin", "admin123"));
        assertThat(res.token()).isNotBlank();
        assertThat(res.role()).isEqualTo("ADMIN");
    }

    @Test
    void loginWithWrongPasswordFails() {
        assertThatThrownBy(() -> authService.login(new LoginRequest("admin", "sai-mat-khau")))
                .isInstanceOf(ApiException.class);
    }

    @Test
    void registerDuplicateUsernameFails() {
        authService.register(new RegisterRequest("user01", "123456", "User 01", null, null));
        assertThatThrownBy(() -> authService.register(new RegisterRequest("user01", "123456", "x", null, null)))
                .isInstanceOf(ApiException.class);
    }
}
