package com.hrm.auth.dto;

import com.hrm.auth.entity.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50) String username,
        @NotBlank @Size(min = 6) String password,
        String fullName,
        Role role,
        Long employeeId) {
}
