package com.hrm.attendance.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/** Proxy (OpenFeign) gọi sang employee-service qua Service Discovery. */
@FeignClient(name = "employee-service")
public interface EmployeeClient {

    @GetMapping("/api/employees/{id}")
    EmployeeInfo findById(@PathVariable("id") Long id);

    record EmployeeInfo(Long id, String code, String fullName, String status) {
    }
}
