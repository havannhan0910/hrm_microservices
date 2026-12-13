package com.hrm.payroll.service;

import com.hrm.payroll.client.AttendanceClient;
import com.hrm.payroll.client.EmployeeClient;
import com.hrm.payroll.entity.Payslip;
import com.hrm.payroll.entity.PayslipStatus;
import com.hrm.payroll.exception.ApiException;
import com.hrm.payroll.repository.PayslipRepository;
import com.hrm.payroll.strategy.SalaryContext;
import com.hrm.payroll.strategy.SalaryResult;
import com.hrm.payroll.strategy.SalaryStrategyFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * Facade điều phối nghiệp vụ tính lương: gọi employee-service và attendance-service,
 * chọn chiến lược theo loại hợp đồng, tính khấu trừ và lưu phiếu lương.
 */
@Service
@Transactional
public class PayrollService {

    private final PayslipRepository repo;
    private final EmployeeClient employeeClient;
    private final AttendanceClient attendanceClient;
    private final SalaryStrategyFactory strategyFactory;
    private final DeductionCalculator deductions;

    public PayrollService(PayslipRepository repo, EmployeeClient employeeClient, AttendanceClient attendanceClient,
                          SalaryStrategyFactory strategyFactory, DeductionCalculator deductions) {
        this.repo = repo;
        this.employeeClient = employeeClient;
        this.attendanceClient = attendanceClient;
        this.strategyFactory = strategyFactory;
        this.deductions = deductions;
    }

    public List<Payslip> calculateAll(int month, int year) {
        List<Payslip> result = new ArrayList<>();
        for (EmployeeClient.EmployeeInfo e : employeeClient.findActive()) {
            result.add(calculate(e, month, year));
        }
        return result;
    }

    public Payslip calculateOne(Long employeeId, int month, int year) {
        return calculate(employeeClient.findById(employeeId), month, year);
    }

    Payslip calculate(EmployeeClient.EmployeeInfo e, int month, int year) {
        Payslip existing = repo.findByEmployeeIdAndMonthAndYear(e.id(), month, year).orElse(null);
        if (existing != null && existing.getStatus() != PayslipStatus.DRAFT) {
            return existing; // phiếu đã chốt thì không tính lại
        }

        AttendanceClient.AttendanceSummary s = attendanceClient.summary(e.id(), month, year);
        int standardDays = standardWorkingDays(month, year);

        SalaryContext ctx = new SalaryContext(e.baseSalary(), e.allowance(), standardDays,
                s.presentDays(), s.paidLeaveDays(), s.totalHours(), s.overtimeHours());
        SalaryResult r = strategyFactory.get(e.contractType()).calculate(ctx);

        BigDecimal insurance = r.insured() ? deductions.insurance(e.baseSalary()) : BigDecimal.ZERO;
        BigDecimal tax = deductions.personalIncomeTax(r.gross(), insurance);
        BigDecimal net = r.gross().subtract(insurance).subtract(tax).max(BigDecimal.ZERO);

        Payslip p = Payslip.builder()
                .id(existing == null ? null : existing.getId())
                .employeeId(e.id()).employeeCode(e.code()).employeeName(e.fullName())
                .departmentName(e.departmentName()).contractType(e.contractType())
                .month(month).year(year).standardDays(standardDays)
                .workedDays(r.workedDays()).overtimeHours(s.overtimeHours())
                .baseSalary(e.baseSalary()).allowance(r.allowance()).overtimePay(r.overtimePay())
                .grossSalary(r.gross()).insurance(insurance).personalTax(tax).netSalary(net)
                .status(PayslipStatus.DRAFT)
                .build();
        return repo.save(p);
    }

    @Transactional(readOnly = true)
    public List<Payslip> findByPeriod(int month, int year) {
        return repo.findByMonthAndYearOrderByEmployeeCode(month, year);
    }

    @Transactional(readOnly = true)
    public List<Payslip> findByEmployee(Long employeeId) {
        return repo.findByEmployeeIdOrderByYearDescMonthDesc(employeeId);
    }

    public Payslip changeStatus(Long id, PayslipStatus target) {
        Payslip p = repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phiếu lương"));
        boolean valid = (p.getStatus() == PayslipStatus.DRAFT && target == PayslipStatus.CONFIRMED)
                || (p.getStatus() == PayslipStatus.CONFIRMED && target == PayslipStatus.PAID);
        if (!valid) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Không thể chuyển từ " + p.getStatus() + " sang " + target);
        }
        p.setStatus(target);
        return repo.save(p);
    }

    /** Ngày công chuẩn = số ngày từ thứ 2 đến thứ 6 trong tháng. */
    public static int standardWorkingDays(int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        int n = 0;
        for (LocalDate d = ym.atDay(1); !d.isAfter(ym.atEndOfMonth()); d = d.plusDays(1)) {
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) n++;
        }
        return n;
    }
}
