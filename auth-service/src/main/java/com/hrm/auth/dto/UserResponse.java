package com.hrm.auth.dto;

import com.hrm.auth.entity.User;

public record UserResponse(Long id, String username, String fullName, String role,
                           Long employeeId, boolean enabled) {
    public static UserResponse from(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getFullName(),
                u.getRole().name(), u.getEmployeeId(), u.isEnabled());
    }
}
