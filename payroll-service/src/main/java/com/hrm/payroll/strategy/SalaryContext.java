package com.hrm.payroll.strategy;

import java.math.BigDecimal;

/** Dữ liệu đầu vào cho các chiến lược tính lương. */
public record SalaryContext(BigDecimal baseSalary, BigDecimal allowance, int standardDays,
                            long presentDays, long paidLeaveDays, double totalHours, double overtimeHours) {
}
