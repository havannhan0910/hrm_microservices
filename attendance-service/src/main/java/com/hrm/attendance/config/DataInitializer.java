package com.hrm.attendance.config;

import com.hrm.attendance.entity.Attendance;
import com.hrm.attendance.entity.AttendanceStatus;
import com.hrm.attendance.repository.AttendanceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/** Khởi tạo dữ liệu chấm công mẫu khi bảng attendances còn trống. */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AttendanceRepository attendanceRepo;
    private final Clock clock;

    public DataInitializer(AttendanceRepository attendanceRepo, Clock clock) {
        this.attendanceRepo = attendanceRepo;
        this.clock = clock;
    }

    @Override
    public void run(String... args) {
        if (attendanceRepo.count() > 0) return;

        LocalDate today = LocalDate.now(clock);
        YearMonth currentMonth = YearMonth.from(today);
        YearMonth previousMonth = currentMonth.minusMonths(1);

        List<LocalDate> currentMonthDays = weekdaysInRange(currentMonth.atDay(1), today.minusDays(1));
        List<LocalDate> prevMonthAllDays = weekdaysInRange(previousMonth.atDay(1), previousMonth.atEndOfMonth());
        int fromIndex = Math.max(0, prevMonthAllDays.size() - 5);
        List<LocalDate> prevMonthDays = prevMonthAllDays.subList(fromIndex, prevMonthAllDays.size());

        List<Attendance> records = new ArrayList<>();
        seedForDates(records, currentMonthDays);
        seedForDates(records, prevMonthDays);

        if (!records.isEmpty()) {
            attendanceRepo.saveAll(records);
        }
    }

    private void seedForDates(List<Attendance> records, List<LocalDate> dates) {
        for (int i = 0; i < dates.size(); i++) {
            LocalDate d = dates.get(i);

            // NV001 (FULL_TIME)
            if (i == 1) {
                records.add(record(1L, d, LocalTime.of(8, 45), LocalTime.of(17, 30), 7.75,
                        AttendanceStatus.LATE, "Đi muộn 15 phút"));
            } else if (i == 2 || i == 4) {
                records.add(record(1L, d, LocalTime.of(8, 0), LocalTime.of(19, 0), 10.0,
                        AttendanceStatus.PRESENT, "Tăng ca dự án"));
            } else {
                records.add(record(1L, d, LocalTime.of(8, 0), LocalTime.of(17, 0), 8.0,
                        AttendanceStatus.PRESENT, null));
            }

            // NV002 (FULL_TIME)
            if (i == 3) {
                records.add(record(2L, d, LocalTime.of(8, 0), LocalTime.of(18, 30), 9.5,
                        AttendanceStatus.PRESENT, "Họp tuyển dụng"));
            } else {
                records.add(record(2L, d, LocalTime.of(8, 15), LocalTime.of(17, 15), 8.0,
                        AttendanceStatus.PRESENT, null));
            }

            // NV003 (INTERN)
            if (i == 2) {
                records.add(record(3L, d, LocalTime.of(8, 50), LocalTime.of(17, 20), 7.5,
                        AttendanceStatus.LATE, "Kẹt xe"));
            } else {
                records.add(record(3L, d, LocalTime.of(8, 20), LocalTime.of(17, 20), 8.0,
                        AttendanceStatus.PRESENT, null));
            }

            // NV004 (PART_TIME)
            records.add(record(4L, d, LocalTime.of(8, 0), LocalTime.of(12, 0), 4.0,
                    AttendanceStatus.PRESENT, "Ca sáng"));
        }
    }

    private static List<LocalDate> weekdaysInRange(LocalDate start, LocalDate end) {
        List<LocalDate> days = new ArrayList<>();
        if (end.isBefore(start)) return days;
        for (LocalDate d = start; !d.isAfter(end); d = d.plusDays(1)) {
            DayOfWeek dow = d.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY && dow != DayOfWeek.SUNDAY) {
                days.add(d);
            }
        }
        return days;
    }

    private static Attendance record(Long employeeId, LocalDate workDate, LocalTime checkIn, LocalTime checkOut,
                                     double workingHours, AttendanceStatus status, String note) {
        return Attendance.builder()
                .employeeId(employeeId)
                .workDate(workDate)
                .checkIn(checkIn)
                .checkOut(checkOut)
                .workingHours(workingHours)
                .status(status)
                .note(note)
                .build();
    }
}
