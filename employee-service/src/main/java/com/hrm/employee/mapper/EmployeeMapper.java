package com.hrm.employee.mapper;

import com.hrm.employee.dto.EmployeeRequest;
import com.hrm.employee.dto.EmployeeResponse;
import com.hrm.employee.entity.Employee;
import com.hrm.employee.entity.EmployeeStatus;
import org.springframework.stereotype.Component;

/** DTO Mapper: tách mô hình dữ liệu nội bộ (Entity) khỏi hợp đồng API. */
@Component
public class EmployeeMapper {

    public EmployeeResponse toResponse(Employee e) {
        var d = e.getDepartment();
        var p = e.getPosition();
        return new EmployeeResponse(
                e.getId(), e.getCode(), e.getFullName(), e.getEmail(), e.getPhone(), e.getGender(),
                e.getDateOfBirth(), e.getAddress(), e.getHireDate(), e.getBaseSalary(),
                e.getContractType().name(), e.getStatus().name(),
                d == null ? null : d.getId(), d == null ? null : d.getName(),
                p == null ? null : p.getId(), p == null ? null : p.getName(),
                p == null ? null : p.getAllowance());
    }

    public void copy(EmployeeRequest r, Employee e) {
        if (r.code() != null && !r.code().isBlank()) {
            e.setCode(r.code().trim());
        }
        e.setFullName(r.fullName());
        e.setEmail(r.email());
        e.setPhone(r.phone());
        e.setGender(r.gender());
        e.setDateOfBirth(r.dateOfBirth());
        e.setAddress(r.address());
        e.setHireDate(r.hireDate());
        e.setBaseSalary(r.baseSalary());
        e.setContractType(r.contractType());
        e.setStatus(r.status() == null ? EmployeeStatus.ACTIVE : r.status());
    }
}
