package com.hrm.employee.service;

import com.hrm.employee.dto.DepartmentDto;
import com.hrm.employee.dto.PositionDto;
import com.hrm.employee.entity.Department;
import com.hrm.employee.entity.Position;
import com.hrm.employee.exception.ApiException;
import com.hrm.employee.repository.DepartmentRepository;
import com.hrm.employee.repository.EmployeeRepository;
import com.hrm.employee.repository.PositionRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class DepartmentService {

    private final DepartmentRepository departmentRepo;
    private final PositionRepository positionRepo;
    private final EmployeeRepository employeeRepo;

    public DepartmentService(DepartmentRepository departmentRepo, PositionRepository positionRepo,
                             EmployeeRepository employeeRepo) {
        this.departmentRepo = departmentRepo;
        this.positionRepo = positionRepo;
        this.employeeRepo = employeeRepo;
    }

    @Transactional(readOnly = true)
    public List<DepartmentDto> findAll() {
        return departmentRepo.findAll().stream().map(this::toDto).toList();
    }

    public DepartmentDto create(DepartmentDto dto) {
        if (departmentRepo.existsByCode(dto.code())) {
            throw new ApiException(HttpStatus.CONFLICT, "Mã phòng ban đã tồn tại");
        }
        Department d = Department.builder().code(dto.code()).name(dto.name()).description(dto.description()).build();
        return toDto(departmentRepo.save(d));
    }

    public DepartmentDto update(Long id, DepartmentDto dto) {
        Department d = departmentRepo.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng ban"));
        d.setCode(dto.code());
        d.setName(dto.name());
        d.setDescription(dto.description());
        return toDto(departmentRepo.save(d));
    }

    public void delete(Long id) {
        if (employeeRepo.countByDepartmentId(id) > 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Phòng ban vẫn còn nhân viên, không thể xóa");
        }
        departmentRepo.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<PositionDto> findPositions() {
        return positionRepo.findAll(Sort.by(Sort.Order.asc("allowance"), Sort.Order.asc("id"))).stream()
                .map(p -> new PositionDto(p.getId(), p.getName(), p.getAllowance())).toList();
    }

    public PositionDto createPosition(PositionDto dto) {
        Position p = positionRepo.save(Position.builder().name(dto.name()).allowance(dto.allowance()).build());
        return new PositionDto(p.getId(), p.getName(), p.getAllowance());
    }

    private DepartmentDto toDto(Department d) {
        return new DepartmentDto(d.getId(), d.getCode(), d.getName(), d.getDescription(),
                employeeRepo.countByDepartmentId(d.getId()));
    }
}
