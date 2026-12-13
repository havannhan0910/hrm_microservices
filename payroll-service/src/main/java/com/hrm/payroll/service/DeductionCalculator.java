package com.hrm.payroll.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Tính bảo hiểm bắt buộc (phần người lao động) và thuế TNCN lũy tiến từng phần.
 * Các tham số được đưa ra cấu hình (application.yml) để cập nhật khi quy định thay đổi;
 * giảm trừ bản thân mặc định 15,5 triệu đồng/tháng theo Nghị quyết 110/2025/UBTVQH15.
 */
@Component
public class DeductionCalculator {

    /**
     * Biểu thuế lũy tiến từng phần 5 bậc áp dụng cho tiền lương, tiền công từ 01/01/2026
     * (Luật Thuế TNCN 2025): ngưỡng trên của bậc (VNĐ/tháng) và thuế suất (%).
     */
    private static final long[] BRACKETS = {10_000_000, 30_000_000, 60_000_000, 100_000_000, Long.MAX_VALUE};
    private static final int[] RATES = {5, 10, 20, 30, 35};

    private final BigDecimal insuranceRate;
    private final BigDecimal personalDeduction;

    public DeductionCalculator(@Value("${payroll.insurance-rate:0.105}") BigDecimal insuranceRate,
                               @Value("${payroll.personal-deduction:15500000}") BigDecimal personalDeduction) {
        this.insuranceRate = insuranceRate;
        this.personalDeduction = personalDeduction;
    }

    public BigDecimal insurance(BigDecimal insuredSalary) {
        return insuredSalary.multiply(insuranceRate).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal personalIncomeTax(BigDecimal gross, BigDecimal insurance) {
        BigDecimal taxable = gross.subtract(insurance).subtract(personalDeduction);
        if (taxable.signum() <= 0) return BigDecimal.ZERO;

        BigDecimal tax = BigDecimal.ZERO;
        long lower = 0;
        for (int i = 0; i < BRACKETS.length; i++) {
            BigDecimal upper = BigDecimal.valueOf(BRACKETS[i]);
            BigDecimal portion = taxable.min(upper).subtract(BigDecimal.valueOf(lower));
            if (portion.signum() <= 0) break;
            tax = tax.add(portion.multiply(BigDecimal.valueOf(RATES[i])).divide(BigDecimal.valueOf(100)));
            lower = BRACKETS[i];
        }
        return tax.setScale(0, RoundingMode.HALF_UP);
    }
}
