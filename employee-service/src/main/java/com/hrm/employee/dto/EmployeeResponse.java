package com.hrm.employee.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeResponse(
        Long id, String code, String fullName, String email, String phone, String gender,
        LocalDate dateOfBirth, String address, LocalDate hireDate, BigDecimal baseSalary,
        String contractType, String status,
        Long departmentId, String departmentName,
        Long positionId, String positionName, BigDecimal allowance) {
}
