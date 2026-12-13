package com.hrm.attendance.dto;

import com.hrm.attendance.entity.LeaveType;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record LeaveRequestDto(Long employeeId, @NotNull LocalDate fromDate, @NotNull LocalDate toDate,
                              @NotNull LeaveType type, String reason) {
}
