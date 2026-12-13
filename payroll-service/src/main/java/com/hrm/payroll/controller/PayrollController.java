package com.hrm.payroll.controller;

import com.hrm.payroll.entity.Payslip;
import com.hrm.payroll.entity.PayslipStatus;
import com.hrm.payroll.exception.ApiException;
import com.hrm.payroll.service.PayrollService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/payroll")
public class PayrollController {

    private final PayrollService service;

    public PayrollController(PayrollService service) {
        this.service = service;
    }

    @PostMapping("/calculate")
    public List<Payslip> calculateAll(@RequestParam int month, @RequestParam int year,
                                      @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireManager(role);
        return service.calculateAll(month, year);
    }

    @PostMapping("/calculate/{employeeId}")
    public Payslip calculateOne(@PathVariable Long employeeId, @RequestParam int month, @RequestParam int year,
                                @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireManager(role);
        return service.calculateOne(employeeId, month, year);
    }

    @GetMapping
    public List<Payslip> byPeriod(@RequestParam int month, @RequestParam int year,
                                  @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireManager(role);
        return service.findByPeriod(month, year);
    }

    @GetMapping("/my")
    public List<Payslip> mine(@RequestHeader(value = "X-Employee-Id", required = false) Long employeeId) {
        if (employeeId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tài khoản chưa gắn với nhân viên");
        }
        return service.findByEmployee(employeeId);
    }

    @PutMapping("/{id}/confirm")
    public Payslip confirm(@PathVariable Long id, @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireManager(role);
        return service.changeStatus(id, PayslipStatus.CONFIRMED);
    }

    @PutMapping("/{id}/paid")
    public Payslip paid(@PathVariable Long id, @RequestHeader(value = "X-User-Role", required = false) String role) {
        requireManager(role);
        return service.changeStatus(id, PayslipStatus.PAID);
    }

    private void requireManager(String role) {
        if (!"ADMIN".equals(role) && !"HR".equals(role)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Chỉ HR/ADMIN được thực hiện thao tác này");
        }
    }
}
