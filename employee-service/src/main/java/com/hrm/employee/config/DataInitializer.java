package com.hrm.employee.config;

import com.hrm.employee.entity.*;
import com.hrm.employee.repository.DepartmentRepository;
import com.hrm.employee.repository.EmployeeRepository;
import com.hrm.employee.repository.PositionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final String POS_STAFF = "Nhân viên";
    private static final String POS_SPECIALIST = "Chuyên viên";
    private static final String POS_MANAGER = "Quản lý";
    private static final String POS_LEADER = "Lãnh đạo";

    private static final String LEGACY_DEV = "Lập trình viên";
    private static final String LEGACY_LEAD = "Trưởng phòng";

    private final DepartmentRepository departmentRepo;
    private final PositionRepository positionRepo;
    private final EmployeeRepository employeeRepo;
    private final TransactionTemplate txTemplate;

    public DataInitializer(DepartmentRepository d, PositionRepository p,
                           EmployeeRepository e, TransactionTemplate txTemplate) {
        this.departmentRepo = d;
        this.positionRepo = p;
        this.employeeRepo = e;
        this.txTemplate = txTemplate;
    }

    @Override
    public void run(String... args) {
        txTemplate.executeWithoutResult(status -> {
            if (employeeRepo.count() == 0) {
                seedFreshData();
            } else {
                migratePositionsIfNeeded();
            }
        });
    }

    private void seedFreshData() {
        Department it = departmentRepo.save(Department.builder().code("IT").name("Phòng Công nghệ").build());
        Department hr = departmentRepo.save(Department.builder().code("HR").name("Phòng Nhân sự").build());
        Department acc = departmentRepo.save(Department.builder().code("ACC").name("Phòng Kế toán").build());

        Position staff = ensurePosition(POS_STAFF, new BigDecimal("500000"));
        Position specialist = ensurePosition(POS_SPECIALIST, new BigDecimal("1000000"));
        Position manager = ensurePosition(POS_MANAGER, new BigDecimal("3000000"));
        ensurePosition(POS_LEADER, new BigDecimal("5000000"));

        employeeRepo.save(Employee.builder().code("NV001").fullName("Nguyễn Văn An").email("an.nv@hrm.vn")
                .phone("0912345678").gender("Nam").dateOfBirth(LocalDate.of(1998, 5, 12))
                .hireDate(LocalDate.of(2022, 3, 1)).baseSalary(new BigDecimal("15000000"))
                .contractType(ContractType.FULL_TIME).department(it).position(specialist).build());
        employeeRepo.save(Employee.builder().code("NV002").fullName("Trần Thị Bình").email("binh.tt@hrm.vn")
                .phone("0987654321").gender("Nữ").dateOfBirth(LocalDate.of(1995, 9, 20))
                .hireDate(LocalDate.of(2020, 7, 15)).baseSalary(new BigDecimal("20000000"))
                .contractType(ContractType.FULL_TIME).department(hr).position(manager).build());
        employeeRepo.save(Employee.builder().code("NV003").fullName("Lê Minh Cường").email("cuong.lm@hrm.vn")
                .phone("0901122334").gender("Nam").dateOfBirth(LocalDate.of(2003, 1, 8))
                .hireDate(LocalDate.of(2025, 6, 1)).baseSalary(new BigDecimal("5000000"))
                .contractType(ContractType.INTERN).department(it).position(staff).build());
        employeeRepo.save(Employee.builder().code("NV004").fullName("Phạm Thu Dung").email("dung.pt@hrm.vn")
                .phone("0933445566").gender("Nữ").dateOfBirth(LocalDate.of(1999, 11, 2))
                .hireDate(LocalDate.of(2023, 2, 10)).baseSalary(new BigDecimal("8000000"))
                .contractType(ContractType.PART_TIME).department(acc).position(staff).build());
    }

    private void migratePositionsIfNeeded() {
        Optional<Position> oldDev = positionRepo.findByName(LEGACY_DEV);
        Optional<Position> oldLead = positionRepo.findByName(LEGACY_LEAD);
        boolean hadLegacy = oldDev.isPresent() || oldLead.isPresent();

        Position staff = ensurePosition(POS_STAFF, new BigDecimal("500000"));
        Position specialist = ensurePosition(POS_SPECIALIST, new BigDecimal("1000000"));
        Position manager = ensurePosition(POS_MANAGER, new BigDecimal("3000000"));
        ensurePosition(POS_LEADER, new BigDecimal("5000000"));
        positionRepo.flush();

        if (!hadLegacy) {
            return;
        }

        assignEmployeePosition("NV001", specialist);
        assignEmployeePosition("NV002", manager);
        assignEmployeePosition("NV003", staff);
        assignEmployeePosition("NV004", staff);
        employeeRepo.flush();

        if (oldDev.isPresent()) {
            reassignByOldPosition(oldDev.get().getId(), specialist);
        }
        if (oldLead.isPresent()) {
            reassignByOldPosition(oldLead.get().getId(), manager);
        }
        employeeRepo.flush();

        deleteOldPositionIfUnused(oldDev);
        deleteOldPositionIfUnused(oldLead);
    }

    private Position ensurePosition(String name, BigDecimal allowance) {
        return positionRepo.findByName(name)
                .map(existing -> {
                    if (existing.getAllowance() == null || existing.getAllowance().compareTo(allowance) != 0) {
                        existing.setAllowance(allowance);
                        return positionRepo.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> positionRepo.save(Position.builder().name(name).allowance(allowance).build()));
    }

    private void assignEmployeePosition(String code, Position position) {
        employeeRepo.findByCode(code).ifPresent(emp -> {
            emp.setPosition(position);
            employeeRepo.save(emp);
        });
    }

    private void reassignByOldPosition(Long oldPositionId, Position targetPosition) {
        List<Employee> affected = employeeRepo.findByPositionId(oldPositionId);
        for (Employee emp : affected) {
            emp.setPosition(targetPosition);
        }
        if (!affected.isEmpty()) {
            employeeRepo.saveAll(affected);
        }
    }

    private void deleteOldPositionIfUnused(Optional<Position> oldPos) {
        oldPos.ifPresent(pos -> {
            if (employeeRepo.countByPositionId(pos.getId()) == 0) {
                positionRepo.delete(pos);
            }
        });
    }
}
