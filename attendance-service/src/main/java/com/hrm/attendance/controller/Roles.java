package com.hrm.attendance.controller;

import com.hrm.attendance.exception.ApiException;
import org.springframework.http.HttpStatus;

final class Roles {
    private Roles() {
    }

    static boolean isManager(String role) {
        return "ADMIN".equals(role) || "HR".equals(role);
    }

    static void requireManager(String role) {
        if (!isManager(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Chỉ HR/ADMIN được thực hiện thao tác này");
        }
    }
}
