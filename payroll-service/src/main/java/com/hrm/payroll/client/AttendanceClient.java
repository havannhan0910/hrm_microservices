package com.hrm.payroll.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "attendance-service", fallback = AttendanceClientFallback.class)
public interface AttendanceClient {

    @GetMapping("/api/attendances/summary")
    AttendanceSummary summary(@RequestParam("employeeId") Long employeeId,
                              @RequestParam("month") int month,
                              @RequestParam("year") int year);

    record AttendanceSummary(Long employeeId, int month, int year, long presentDays, long lateDays,
                             long paidLeaveDays, long unpaidLeaveDays, double totalHours, double overtimeHours) {
    }
}
