package com.hrm.attendance.state;

import com.hrm.attendance.entity.LeaveRequest;
import com.hrm.attendance.entity.LeaveStatus;

public class PendingState implements LeaveState {
    @Override
    public void approve(LeaveRequest r, String reviewer) {
        r.setStatus(LeaveStatus.APPROVED);
        r.setReviewedBy(reviewer);
    }

    @Override
    public void reject(LeaveRequest r, String reviewer) {
        r.setStatus(LeaveStatus.REJECTED);
        r.setReviewedBy(reviewer);
    }

    @Override
    public void cancel(LeaveRequest r) {
        r.setStatus(LeaveStatus.CANCELLED);
    }
}
