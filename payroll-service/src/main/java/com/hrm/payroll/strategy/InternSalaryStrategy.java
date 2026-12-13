package com.hrm.payroll.strategy;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Thực tập sinh: trợ cấp theo ngày có mặt, không đóng bảo hiểm, không phụ cấp. */
@Component
public class InternSalaryStrategy implements SalaryCalculationStrategy {

    @Override
    public String contractType() {
        return "INTERN";
    }

    @Override
    public SalaryResult calculate(SalaryContext c) {
        double worked = Math.min(c.standardDays(), c.presentDays());
        BigDecimal stipend = Money.nz(c.baseSalary()).multiply(Money.of(worked))
                .divide(BigDecimal.valueOf(c.standardDays()), 2, RoundingMode.HALF_UP);
        return new SalaryResult(worked, Money.round(stipend), BigDecimal.ZERO, BigDecimal.ZERO,
                Money.round(stipend), false);
    }
}
