package com.hrm.payroll.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.math.BigDecimal;
import java.util.List;

@FeignClient(name = "employee-service", fallback = EmployeeClientFallback.class)
public interface EmployeeClient {

    @GetMapping("/api/employees/{id}")
    EmployeeInfo findById(@PathVariable("id") Long id);

    @GetMapping("/api/employees/active")
    List<EmployeeInfo> findActive();

    record EmployeeInfo(Long id, String code, String fullName, String status, String contractType,
                        BigDecimal baseSalary, BigDecimal allowance, String departmentName) {
    }
}
