package com.hrm.payroll.client;

import com.hrm.payroll.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

@Component
public class AttendanceClientFallback implements AttendanceClient {
    @Override
    public AttendanceSummary summary(Long employeeId, int month, int year) {
        throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "attendance-service tạm thời không khả dụng");
    }
}
