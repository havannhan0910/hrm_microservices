package com.hrm.payroll.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Bán thời gian: trả theo giờ thực tế. Đơn giá giờ = lương cơ bản / (ngày công chuẩn × 4 giờ).
 * Không có phụ cấp chức vụ, không tính tăng ca.
 */
@Component
public class PartTimeSalaryStrategy implements SalaryCalculationStrategy {

    static final int HOURS_PER_DAY = 4;

    @Override
    public String contractType() {
        return "PART_TIME";
    }

    @Override
    public SalaryResult calculate(SalaryContext c) {
        BigDecimal hourly = Money.nz(c.baseSalary())
                .divide(BigDecimal.valueOf((long) c.standardDays() * HOURS_PER_DAY), 2, RoundingMode.HALF_UP);
        BigDecimal byHours = hourly.multiply(Money.of(c.totalHours()));
        double workedDays = Math.round(c.totalHours() / HOURS_PER_DAY * 100) / 100.0;
        return new SalaryResult(workedDays, Money.round(byHours), BigDecimal.ZERO, BigDecimal.ZERO,
                Money.round(byHours), true);
    }
}
