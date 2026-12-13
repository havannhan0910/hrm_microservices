package com.hrm.attendance.state;

import com.hrm.attendance.entity.LeaveRequest;

/** Trạng thái kết thúc (APPROVED/REJECTED/CANCELLED): không cho phép chuyển tiếp. */
public class FinalState implements LeaveState {
    @Override
    public void approve(LeaveRequest r, String reviewer) {
        throw new IllegalStateException("Đơn đã ở trạng thái " + r.getStatus() + ", không thể duyệt");
    }

    @Override
    public void reject(LeaveRequest r, String reviewer) {
        throw new IllegalStateException("Đơn đã ở trạng thái " + r.getStatus() + ", không thể từ chối");
    }

    @Override
    public void cancel(LeaveRequest r) {
        throw new IllegalStateException("Đơn đã ở trạng thái " + r.getStatus() + ", không thể hủy");
    }
}
