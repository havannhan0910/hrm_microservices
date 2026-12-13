package com.hrm.employee.config;

import com.hrm.employee.entity.*;
import com.hrm.employee.repository.DepartmentRepository;
import com.hrm.employee.repository.EmployeeRepository;
import com.hrm.employee.repository.PositionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

@Component
public class DataInitializer implements CommandLineRunner {

    private final DepartmentRepository departmentRepo;
    private final PositionRepository positionRepo;
    private final EmployeeRepository employeeRepo;

    public DataInitializer(DepartmentRepository d, PositionRepository p, EmployeeRepository e) {
        this.departmentRepo = d;
        this.positionRepo = p;
        this.employeeRepo = e;
    }

    @Override
    public void run(String... args) {
        if (employeeRepo.count() > 0) return;
        Department it = departmentRepo.save(Department.builder().code("IT").name("Phòng Công nghệ").build());
        Department hr = departmentRepo.save(Department.builder().code("HR").name("Phòng Nhân sự").build());
        Department acc = departmentRepo.save(Department.builder().code("ACC").name("Phòng Kế toán").build());

        Position dev = positionRepo.save(Position.builder().name("Lập trình viên").allowance(new BigDecimal("1000000")).build());
        Position lead = positionRepo.save(Position.builder().name("Trưởng phòng").allowance(new BigDecimal("3000000")).build());
        Position staff = positionRepo.save(Position.builder().name("Chuyên viên").allowance(new BigDecimal("500000")).build());

        employeeRepo.save(Employee.builder().code("NV001").fullName("Nguyễn Văn An").email("an.nv@hrm.vn")
                .phone("0912345678").gender("Nam").dateOfBirth(LocalDate.of(1998, 5, 12))
                .hireDate(LocalDate.of(2022, 3, 1)).baseSalary(new BigDecimal("15000000"))
                .contractType(ContractType.FULL_TIME).department(it).position(dev).build());
        employeeRepo.save(Employee.builder().code("NV002").fullName("Trần Thị Bình").email("binh.tt@hrm.vn")
                .phone("0987654321").gender("Nữ").dateOfBirth(LocalDate.of(1995, 9, 20))
                .hireDate(LocalDate.of(2020, 7, 15)).baseSalary(new BigDecimal("20000000"))
                .contractType(ContractType.FULL_TIME).department(hr).position(lead).build());
        employeeRepo.save(Employee.builder().code("NV003").fullName("Lê Minh Cường").email("cuong.lm@hrm.vn")
                .phone("0901122334").gender("Nam").dateOfBirth(LocalDate.of(2003, 1, 8))
                .hireDate(LocalDate.of(2025, 6, 1)).baseSalary(new BigDecimal("5000000"))
                .contractType(ContractType.INTERN).department(it).position(dev).build());
        employeeRepo.save(Employee.builder().code("NV004").fullName("Phạm Thu Dung").email("dung.pt@hrm.vn")
                .phone("0933445566").gender("Nữ").dateOfBirth(LocalDate.of(1999, 11, 2))
                .hireDate(LocalDate.of(2023, 2, 10)).baseSalary(new BigDecimal("8000000"))
                .contractType(ContractType.PART_TIME).department(acc).position(staff).build());
    }
}
