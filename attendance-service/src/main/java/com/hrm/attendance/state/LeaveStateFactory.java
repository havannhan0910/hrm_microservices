package com.hrm.attendance.state;

import com.hrm.attendance.entity.LeaveStatus;

public final class LeaveStateFactory {
    private static final LeaveState PENDING = new PendingState();
    private static final LeaveState FINAL = new FinalState();

    private LeaveStateFactory() {
    }

    public static LeaveState of(LeaveStatus status) {
        return status == LeaveStatus.PENDING ? PENDING : FINAL;
    }
}
