package com.hrm.payroll.strategy;

/**
 * Strategy pattern: mỗi loại hợp đồng có một cách tính lương gộp riêng.
 * Thêm loại hợp đồng mới chỉ cần thêm một lớp cài đặt (Open/Closed Principle).
 */
public interface SalaryCalculationStrategy {

    /** Loại hợp đồng mà chiến lược này xử lý (FULL_TIME, PART_TIME, INTERN). */
    String contractType();

    SalaryResult calculate(SalaryContext ctx);
}
