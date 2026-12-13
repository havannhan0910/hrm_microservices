package com.hrm.employee.controller;

import com.hrm.employee.exception.ApiException;
import org.springframework.http.HttpStatus;

final class RoleGuard {
    private RoleGuard() {
    }

    static void requireHrOrAdmin(String role) {
        if (!"ADMIN".equals(role) && !"HR".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền thực hiện thao tác này");
        }
    }
}
