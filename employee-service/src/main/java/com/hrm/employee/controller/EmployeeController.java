package com.hrm.employee.controller;

import com.hrm.employee.dto.EmployeeRequest;
import com.hrm.employee.dto.EmployeeResponse;
import com.hrm.employee.dto.PageResponse;
import com.hrm.employee.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<EmployeeResponse> search(@RequestParam(required = false) String keyword,
                                                 @RequestParam(required = false) Long departmentId,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "10") int size) {
        return service.search(keyword, departmentId, page, size);
    }

    @GetMapping("/{id}")
    public EmployeeResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    /** Dùng nội bộ cho payroll-service khi tính lương hàng loạt. */
    @GetMapping("/active")
    public List<EmployeeResponse> active() {
        return service.findActive();
    }

    @GetMapping("/stats")
    public Map<String, Object> stats() {
        return service.stats();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeeResponse create(@Valid @RequestBody EmployeeRequest req,
                                   @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        return service.create(req);
    }

    @PutMapping("/{id}")
    public EmployeeResponse update(@PathVariable Long id, @Valid @RequestBody EmployeeRequest req,
                                   @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id,
                       @RequestHeader(value = "X-User-Role", required = false) String role) {
        RoleGuard.requireHrOrAdmin(role);
        service.delete(id);
    }
}
