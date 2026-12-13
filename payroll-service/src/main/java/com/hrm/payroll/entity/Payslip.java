package com.hrm.payroll.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Phiếu lương tháng. Lưu bản sao (snapshot) thông tin nhân viên tại thời điểm tính
 * để không phụ thuộc vào employee-service khi tra cứu lại.
 * Được tạo bằng Builder pattern (Lombok @Builder).
 */
@Entity
@Table(name = "payslips",
        uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "pay_month", "pay_year"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payslip {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "employee_code", length = 20)
    private String employeeCode;

    @Column(name = "employee_name", length = 100)
    private String employeeName;

    @Column(name = "department_name", length = 100)
    private String departmentName;

    @Column(name = "contract_type", length = 20)
    private String contractType;

    @Column(name = "pay_month", nullable = false)
    private int month;

    @Column(name = "pay_year", nullable = false)
    private int year;

    @Column(name = "standard_days")
    private int standardDays;

    @Column(name = "worked_days")
    private double workedDays;

    @Column(name = "overtime_hours")
    private double overtimeHours;

    @Column(name = "base_salary", precision = 15, scale = 2)
    private BigDecimal baseSalary;

    @Column(precision = 15, scale = 2)
    private BigDecimal allowance;

    @Column(name = "overtime_pay", precision = 15, scale = 2)
    private BigDecimal overtimePay;

    @Column(name = "gross_salary", precision = 15, scale = 2)
    private BigDecimal grossSalary;

    @Column(precision = 15, scale = 2)
    private BigDecimal insurance;

    @Column(name = "personal_tax", precision = 15, scale = 2)
    private BigDecimal personalTax;

    @Column(name = "net_salary", precision = 15, scale = 2)
    private BigDecimal netSalary;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @Builder.Default
    private PayslipStatus status = PayslipStatus.DRAFT;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @PrePersist
    @PreUpdate
    void touch() {
        createdAt = LocalDateTime.now();
    }
}
