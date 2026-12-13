package com.hrm.attendance.controller;

import com.hrm.attendance.dto.AttendanceSummary;
import com.hrm.attendance.entity.Attendance;
import com.hrm.attendance.service.AttendanceService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendances")
public class AttendanceController {

    private final AttendanceService service;

    public AttendanceController(AttendanceService service) {
        this.service = service;
    }

    @PostMapping("/check-in")
    public Attendance checkIn(@RequestHeader(value = "X-Employee-Id", required = false) Long employeeId) {
        return service.checkIn(employeeId);
    }

    @PostMapping("/check-out")
    public Attendance checkOut(@RequestHeader(value = "X-Employee-Id", required = false) Long employeeId) {
        return service.checkOut(employeeId);
    }

    /**
     * Nhân viên chỉ xem được bảng công của chính mình; HR/ADMIN xem được tất cả
     * hoặc lọc theo employeeId.
     */
    @GetMapping
    public List<Attendance> history(@RequestParam(required = false) Long employeeId,
                                    @RequestParam(required = false) Integer month,
                                    @RequestParam(required = false) Integer year,
                                    @RequestHeader(value = "X-User-Role", required = false) String role,
                                    @RequestHeader(value = "X-Employee-Id", required = false) Long selfId) {
        LocalDate now = LocalDate.now();
        Long target = Roles.isManager(role) ? employeeId : selfId;
        return service.history(target, month == null ? now.getMonthValue() : month,
                year == null ? now.getYear() : year);
    }

    @GetMapping("/summary")
    public AttendanceSummary summary(@RequestParam Long employeeId, @RequestParam int month, @RequestParam int year) {
        return service.summary(employeeId, month, year);
    }
}
