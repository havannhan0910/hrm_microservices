package com.hrm.attendance;

import com.hrm.attendance.client.EmployeeClient;
import com.hrm.attendance.entity.Attendance;
import com.hrm.attendance.entity.AttendanceStatus;
import com.hrm.attendance.repository.AttendanceRepository;
import com.hrm.attendance.repository.LeaveRequestRepository;
import com.hrm.attendance.service.AttendanceService;
import org.junit.jupiter.api.Test;

import java.time.*;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AttendanceServiceTest {

    private final ZoneId zone = ZoneId.of("Asia/Ho_Chi_Minh");

    private AttendanceService serviceAt(LocalDateTime time, AttendanceRepository repo) {
        Clock clock = Clock.fixed(time.atZone(zone).toInstant(), zone);
        EmployeeClient client = mock(EmployeeClient.class);
        when(client.findById(1L)).thenReturn(new EmployeeClient.EmployeeInfo(1L, "NV001", "An", "ACTIVE"));
        return new AttendanceService(repo, mock(LeaveRequestRepository.class), client, clock);
    }

    @Test
    void checkInAfter830IsLate() {
        AttendanceRepository repo = mock(AttendanceRepository.class);
        when(repo.findByEmployeeIdAndWorkDate(any(), any())).thenReturn(Optional.empty());
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Attendance a = serviceAt(LocalDateTime.of(2026, 12, 10, 8, 45), repo).checkIn(1L);
        assertThat(a.getStatus()).isEqualTo(AttendanceStatus.LATE);
    }

    @Test
    void checkInOnTimeIsPresent() {
        AttendanceRepository repo = mock(AttendanceRepository.class);
        when(repo.findByEmployeeIdAndWorkDate(any(), any())).thenReturn(Optional.empty());
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Attendance a = serviceAt(LocalDateTime.of(2026, 12, 10, 8, 0), repo).checkIn(1L);
        assertThat(a.getStatus()).isEqualTo(AttendanceStatus.PRESENT);
    }

    @Test
    void checkOutComputesHoursMinusLunch() {
        AttendanceRepository repo = mock(AttendanceRepository.class);
        Attendance existing = Attendance.builder().employeeId(1L).workDate(LocalDate.of(2026, 12, 10))
                .checkIn(LocalTime.of(8, 0)).status(AttendanceStatus.PRESENT).build();
        when(repo.findByEmployeeIdAndWorkDate(any(), any())).thenReturn(Optional.of(existing));
        when(repo.save(any())).thenAnswer(i -> i.getArgument(0));

        Attendance a = serviceAt(LocalDateTime.of(2026, 12, 10, 17, 30), repo).checkOut(1L);
        assertThat(a.getWorkingHours()).isEqualTo(8.5);
    }
}
