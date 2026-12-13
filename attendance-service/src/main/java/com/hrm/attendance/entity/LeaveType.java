package com.hrm.attendance.entity;

public enum LeaveType {
    ANNUAL(true), SICK(true), UNPAID(false);

    private final boolean paid;

    LeaveType(boolean paid) {
        this.paid = paid;
    }

    public boolean isPaid() {
        return paid;
    }
}
