package com.hrm.attendance.controller;

import com.hrm.attendance.dto.LeaveRequestDto;
import com.hrm.attendance.entity.LeaveRequest;
import com.hrm.attendance.service.LeaveService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaves")
public class LeaveController {

    private final LeaveService service;

    public LeaveController(LeaveService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public LeaveRequest create(@Valid @RequestBody LeaveRequestDto dto,
                               @RequestHeader(value = "X-User-Role", required = false) String role,
                               @RequestHeader(value = "X-Employee-Id", required = false) Long selfId) {
        Long employeeId = Roles.isManager(role) && dto.employeeId() != null ? dto.employeeId() : selfId;
        return service.create(employeeId, dto);
    }

    @GetMapping
    public List<LeaveRequest> list(@RequestHeader(value = "X-User-Role", required = false) String role,
                                   @RequestHeader(value = "X-Employee-Id", required = false) Long selfId) {
        return service.list(Roles.isManager(role) ? null : selfId);
    }

    @PutMapping("/{id}/approve")
    public LeaveRequest approve(@PathVariable Long id,
                                @RequestHeader(value = "X-User-Role", required = false) String role,
                                @RequestHeader(value = "X-User-Name", required = false) String reviewer) {
        Roles.requireManager(role);
        return service.approve(id, reviewer);
    }

    @PutMapping("/{id}/reject")
    public LeaveRequest reject(@PathVariable Long id,
                               @RequestHeader(value = "X-User-Role", required = false) String role,
                               @RequestHeader(value = "X-User-Name", required = false) String reviewer) {
        Roles.requireManager(role);
        return service.reject(id, reviewer);
    }

    @PutMapping("/{id}/cancel")
    public LeaveRequest cancel(@PathVariable Long id,
                               @RequestHeader(value = "X-Employee-Id", required = false) Long selfId) {
        return service.cancel(id, selfId);
    }
}
