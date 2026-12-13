package com.hrm.employee.dto;

import com.hrm.employee.entity.ContractType;
import com.hrm.employee.entity.EmployeeStatus;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record EmployeeRequest(
        @Size(max = 20) String code,
        @NotBlank @Size(max = 100) String fullName,
        @Email String email,
        @Pattern(regexp = "^$|^0\\d{9,10}$", message = "Số điện thoại không hợp lệ") String phone,
        String gender,
        @Past LocalDate dateOfBirth,
        String address,
        LocalDate hireDate,
        @NotNull @PositiveOrZero BigDecimal baseSalary,
        @NotNull ContractType contractType,
        EmployeeStatus status,
        Long departmentId,
        Long positionId) {
}
