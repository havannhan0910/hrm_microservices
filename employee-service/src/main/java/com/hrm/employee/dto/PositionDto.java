package com.hrm.employee.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record PositionDto(Long id, @NotBlank String name, BigDecimal allowance) {
}
