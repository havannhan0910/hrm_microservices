package com.hrm.employee.dto;

import jakarta.validation.constraints.NotBlank;

public record DepartmentDto(Long id, @NotBlank String code, @NotBlank String name,
                            String description, Long employeeCount) {
}
