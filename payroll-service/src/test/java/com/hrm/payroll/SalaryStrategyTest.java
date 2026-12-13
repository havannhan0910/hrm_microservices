package com.hrm.payroll;

import com.hrm.payroll.service.DeductionCalculator;
import com.hrm.payroll.service.PayrollService;
import com.hrm.payroll.strategy.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SalaryStrategyTest {

    private final SalaryStrategyFactory factory = new SalaryStrategyFactory(List.of(
            new FullTimeSalaryStrategy(), new PartTimeSalaryStrategy(), new InternSalaryStrategy()));

    private final DeductionCalculator deduction =
            new DeductionCalculator(new BigDecimal("0.105"), new BigDecimal("15500000"));

    @Test
    void fullTimeFullMonth() {
        SalaryContext ctx = new SalaryContext(new BigDecimal("22000000"), new BigDecimal("1000000"),
                22, 22, 0, 176, 0);
        SalaryResult r = factory.get("FULL_TIME").calculate(ctx);
        assertThat(r.gross()).isEqualByComparingTo("23000000");
        assertThat(r.insured()).isTrue();
    }

    @Test
    void fullTimeWithOvertime() {
        SalaryContext ctx = new SalaryContext(new BigDecimal("17600000"), BigDecimal.ZERO,
                22, 22, 0, 180, 4);
        // đơn giá giờ = 17.600.000 / 176 = 100.000; tăng ca 4h × 150% = 600.000
        assertThat(factory.get("FULL_TIME").calculate(ctx).overtimePay()).isEqualByComparingTo("600000");
    }

    @Test
    void internIsNotInsured() {
        SalaryContext ctx = new SalaryContext(new BigDecimal("5000000"), BigDecimal.ZERO, 20, 10, 0, 80, 0);
        SalaryResult r = factory.get("INTERN").calculate(ctx);
        assertThat(r.gross()).isEqualByComparingTo("2500000");
        assertThat(r.insured()).isFalse();
    }

    @Test
    void unknownContractTypeRejected() {
        assertThatThrownBy(() -> factory.get("FREELANCE")).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void noTaxBelowDeduction() {
        assertThat(deduction.personalIncomeTax(new BigDecimal("10000000"), new BigDecimal("1050000")))
                .isEqualByComparingTo("0");
    }

    @Test
    void progressiveTax() {
        // thu nhập tính thuế = 30.000.000 - 0 - 15.500.000 = 14.500.000
        // = 5% × 10tr + 10% × 4,5tr = 500.000 + 450.000 = 950.000
        assertThat(deduction.personalIncomeTax(new BigDecimal("30000000"), BigDecimal.ZERO))
                .isEqualByComparingTo("950000");
    }

    @Test
    void highIncomeCrossesManyBrackets() {
        // 100.000.000 - 10.500.000 (BH) - 15.500.000 = 74.000.000
        // = 500k + 2.000k + 6.000k + 30% × 14tr (4.200k) = 12.700.000
        assertThat(deduction.personalIncomeTax(new BigDecimal("100000000"), new BigDecimal("10500000")))
                .isEqualByComparingTo("12700000");
    }

    @Test
    void standardDaysDecember2026() {
        assertThat(PayrollService.standardWorkingDays(12, 2026)).isEqualTo(23);
    }
}
