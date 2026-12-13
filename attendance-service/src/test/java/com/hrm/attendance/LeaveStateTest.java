package com.hrm.attendance;

import com.hrm.attendance.entity.LeaveRequest;
import com.hrm.attendance.entity.LeaveStatus;
import com.hrm.attendance.entity.LeaveType;
import com.hrm.attendance.state.LeaveStateFactory;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Kiểm thử đơn vị cho State pattern – không cần Spring context. */
class LeaveStateTest {

    private LeaveRequest newRequest() {
        return LeaveRequest.builder().employeeId(1L).type(LeaveType.ANNUAL)
                .fromDate(LocalDate.of(2026, 12, 1)).toDate(LocalDate.of(2026, 12, 3)).build();
    }

    @Test
    void pendingCanBeApproved() {
        LeaveRequest r = newRequest();
        LeaveStateFactory.of(r.getStatus()).approve(r, "hr");
        assertThat(r.getStatus()).isEqualTo(LeaveStatus.APPROVED);
        assertThat(r.getReviewedBy()).isEqualTo("hr");
    }

    @Test
    void approvedCannotBeRejected() {
        LeaveRequest r = newRequest();
        LeaveStateFactory.of(r.getStatus()).approve(r, "hr");
        assertThatThrownBy(() -> LeaveStateFactory.of(r.getStatus()).reject(r, "hr"))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void totalDaysIsInclusive() {
        assertThat(newRequest().totalDays()).isEqualTo(3);
    }
}
