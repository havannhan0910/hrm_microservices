package com.hrm.attendance.event;

import com.hrm.attendance.entity.LeaveStatus;

/** Sự kiện miền được phát khi trạng thái đơn nghỉ phép thay đổi (Observer). */
public record LeaveStatusChangedEvent(Long leaveId, Long employeeId, LeaveStatus newStatus, String reviewer) {
}
