package com.hrm.attendance.service;

import com.hrm.attendance.client.EmployeeClient;
import com.hrm.attendance.dto.AttendanceSummary;
import com.hrm.attendance.entity.*;
import com.hrm.attendance.exception.ApiException;
import com.hrm.attendance.repository.AttendanceRepository;
import com.hrm.attendance.repository.LeaveRequestRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.List;

@Service
@Transactional
public class AttendanceService {

    static final LocalTime WORK_START = LocalTime.of(8, 30);
    static final double STANDARD_HOURS = 8.0;

    private final AttendanceRepository attendanceRepo;
    private final LeaveRequestRepository leaveRepo;
    private final EmployeeClient employeeClient;
    private final Clock clock;

    public AttendanceService(AttendanceRepository attendanceRepo, LeaveRequestRepository leaveRepo,
                             EmployeeClient employeeClient, Clock clock) {
        this.attendanceRepo = attendanceRepo;
        this.leaveRepo = leaveRepo;
        this.employeeClient = employeeClient;
        this.clock = clock;
    }

    public Attendance checkIn(Long employeeId) {
        ensureEmployeeActive(employeeId);
        LocalDate today = LocalDate.now(clock);
        attendanceRepo.findByEmployeeIdAndWorkDate(employeeId, today).ifPresent(a -> {
            throw new ApiException(HttpStatus.CONFLICT, "Hôm nay bạn đã chấm công vào");
        });
        LocalTime now = LocalTime.now(clock).withNano(0);
        Attendance a = Attendance.builder()
                .employeeId(employeeId)
                .workDate(today)
                .checkIn(now)
                .status(now.isAfter(WORK_START) ? AttendanceStatus.LATE : AttendanceStatus.PRESENT)
                .build();
        return attendanceRepo.save(a);
    }

    public Attendance checkOut(Long employeeId) {
        LocalDate today = LocalDate.now(clock);
        Attendance a = attendanceRepo.findByEmployeeIdAndWorkDate(employeeId, today)
                .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Bạn chưa chấm công vào hôm nay"));
        if (a.getCheckOut() != null) {
            throw new ApiException(HttpStatus.CONFLICT, "Hôm nay bạn đã chấm công ra");
        }
        LocalTime now = LocalTime.now(clock).withNano(0);
        a.setCheckOut(now);
        // trừ 1 giờ nghỉ trưa
        double hours = Math.max(0, Duration.between(a.getCheckIn(), now).toMinutes() / 60.0 - 1);
        a.setWorkingHours(Math.round(hours * 100) / 100.0);
        return attendanceRepo.save(a);
    }

    @Transactional(readOnly = true)
    public List<Attendance> history(Long employeeId, int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        if (employeeId == null) {
            return attendanceRepo.findByWorkDateBetweenOrderByWorkDateDesc(ym.atDay(1), ym.atEndOfMonth());
        }
        return attendanceRepo.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employeeId, ym.atDay(1), ym.atEndOfMonth());
    }

    /** Tổng hợp công tháng – API được payroll-service gọi qua Feign. */
    @Transactional(readOnly = true)
    public AttendanceSummary summary(Long employeeId, int month, int year) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDate from = ym.atDay(1), to = ym.atEndOfMonth();

        List<Attendance> records = attendanceRepo.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateDesc(employeeId, from, to);
        long present = records.stream().filter(a -> a.getStatus() != AttendanceStatus.ABSENT).count();
        long late = records.stream().filter(a -> a.getStatus() == AttendanceStatus.LATE).count();
        double totalHours = records.stream().mapToDouble(a -> a.getWorkingHours() == null ? 0 : a.getWorkingHours()).sum();
        double overtime = records.stream()
                .mapToDouble(a -> a.getWorkingHours() == null ? 0 : Math.max(0, a.getWorkingHours() - STANDARD_HOURS))
                .sum();

        long paidLeave = 0, unpaidLeave = 0;
        for (LeaveRequest l : leaveRepo.findOverlapping(employeeId, LeaveStatus.APPROVED, from, to)) {
            long days = countWeekdays(max(l.getFromDate(), from), min(l.getToDate(), to));
            if (l.getType().isPaid()) paidLeave += days;
            else unpaidLeave += days;
        }
        return new AttendanceSummary(employeeId, month, year, present, late, paidLeave, unpaidLeave,
                round(totalHours), round(overtime));
    }

    static long countWeekdays(LocalDate from, LocalDate to) {
        long n = 0;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY) n++;
        }
        return n;
    }

    private void ensureEmployeeActive(Long employeeId) {
        if (employeeId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Tài khoản chưa được gắn với hồ sơ nhân viên");
        }
        EmployeeClient.EmployeeInfo info;
        try {
            info = employeeClient.findById(employeeId);
        } catch (Exception ex) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy nhân viên id=" + employeeId);
        }
        if (!"ACTIVE".equals(info.status())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Nhân viên không ở trạng thái đang làm việc");
        }
    }

    private static LocalDate max(LocalDate a, LocalDate b) { return a.isAfter(b) ? a : b; }

    private static LocalDate min(LocalDate a, LocalDate b) { return a.isBefore(b) ? a : b; }

    private static double round(double v) { return Math.round(v * 100) / 100.0; }
}
