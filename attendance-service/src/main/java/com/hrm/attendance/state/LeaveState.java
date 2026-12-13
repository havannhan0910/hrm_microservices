package com.hrm.attendance.state;

import com.hrm.attendance.entity.LeaveRequest;

/**
 * State pattern: mỗi trạng thái của đơn nghỉ phép quyết định các chuyển trạng thái hợp lệ.
 */
public interface LeaveState {
    void approve(LeaveRequest request, String reviewer);

    void reject(LeaveRequest request, String reviewer);

    void cancel(LeaveRequest request);
}
