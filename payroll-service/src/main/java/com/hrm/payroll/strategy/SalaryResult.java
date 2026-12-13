package com.hrm.payroll.strategy;

import java.math.BigDecimal;

public record SalaryResult(double workedDays, BigDecimal salaryByDays, BigDecimal allowance,
                           BigDecimal overtimePay, BigDecimal gross, boolean insured) {
}
