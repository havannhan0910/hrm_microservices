package com.hrm.payroll.client;

import com.hrm.payroll.exception.ApiException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.List;

/** Fallback khi Circuit Breaker mở: trả lỗi 503 nhanh thay vì treo request. */
@Component
public class EmployeeClientFallback implements EmployeeClient {
    @Override
    public EmployeeInfo findById(Long id) {
        throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "employee-service tạm thời không khả dụng");
    }

    @Override
    public List<EmployeeInfo> findActive() {
        throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE, "employee-service tạm thời không khả dụng");
    }
}
