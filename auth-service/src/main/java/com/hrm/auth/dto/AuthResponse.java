package com.hrm.auth.dto;

public record AuthResponse(String token, String tokenType, Long userId, String username,
                           String fullName, String role, Long employeeId) {
}
