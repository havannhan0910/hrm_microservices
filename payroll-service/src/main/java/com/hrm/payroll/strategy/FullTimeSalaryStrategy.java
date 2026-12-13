package com.hrm.payroll.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Toàn thời gian: lương = lương cơ bản × (ngày công + nghỉ phép có lương) / ngày công chuẩn
 *                 + phụ cấp + tăng ca (150% đơn giá giờ).
 */
@Component
public class FullTimeSalaryStrategy implements SalaryCalculationStrategy {

    static final BigDecimal OVERTIME_RATE = new BigDecimal("1.5");

    @Override
    public String contractType() {
        return "FULL_TIME";
    }

    @Override
    public SalaryResult calculate(SalaryContext c) {
        double worked = Math.min(c.standardDays(), c.presentDays() + c.paidLeaveDays());
        BigDecimal base = Money.nz(c.baseSalary());
        BigDecimal byDays = base.multiply(Money.of(worked))
                .divide(BigDecimal.valueOf(c.standardDays()), 2, RoundingMode.HALF_UP);
        BigDecimal hourly = base.divide(BigDecimal.valueOf(c.standardDays() * 8L), 2, RoundingMode.HALF_UP);
        BigDecimal overtime = hourly.multiply(OVERTIME_RATE).multiply(Money.of(c.overtimeHours()));
        BigDecimal allowance = Money.nz(c.allowance());
        BigDecimal gross = byDays.add(allowance).add(overtime);
        return new SalaryResult(worked, Money.round(byDays), Money.round(allowance),
                Money.round(overtime), Money.round(gross), true);
    }
}
