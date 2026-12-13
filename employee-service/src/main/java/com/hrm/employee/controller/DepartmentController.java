package com.hrm.employee.controller;

import com.hrm.employee.dto.DepartmentDto;
import com.hrm.employee.dto.PositionDto;
import com.hrm.employee.service.DepartmentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }

    @GetMapping("/api/departments")
    public List<DepartmentDto> findAll() {
        return service.findAll();
    }

    @PostMapping("/api/departments")
    @ResponseStatus(HttpStatus.CREATED)
    public DepartmentDto create(@Valid @RequestBody DepartmentDto dto,
                                @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        return service.create(dto);
    }

    @PutMapping("/api/departments/{id}")
    public DepartmentDto update(@PathVariable Long id, @Valid @RequestBody DepartmentDto dto,
                                @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        return service.update(id, dto);
    }

    @DeleteMapping("/api/departments/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        service.delete(id);
    }

    @GetMapping("/api/positions")
    public List<PositionDto> positions() {
        return service.findPositions();
    }

    @PostMapping("/api/positions")
    @ResponseStatus(HttpStatus.CREATED)
    public PositionDto createPosition(@Valid @RequestBody PositionDto dto,
                                      @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        return service.createPosition(dto);
    }
}
