package com.hrm.attendance.dto;

/** Tổng hợp công tháng, cung cấp cho payroll-service. */
public record AttendanceSummary(Long employeeId, int month, int year,
                                long presentDays, long lateDays,
                                long paidLeaveDays, long unpaidLeaveDays,
                                double totalHours, double overtimeHours) {
}
