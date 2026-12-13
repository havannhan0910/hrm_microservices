package com.hrm.attendance.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * Observer: lắng nghe sự kiện và gửi thông báo. Có thể thay bằng gửi email
 * hoặc đẩy lên message broker (RabbitMQ/Kafka) mà không sửa LeaveService.
 */
@Component
public class LeaveNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(LeaveNotificationListener.class);

    @Async
    @EventListener
    public void onLeaveStatusChanged(LeaveStatusChangedEvent e) {
        log.info("[NOTIFY] Đơn nghỉ #{} của nhân viên {} đã chuyển sang {} (người duyệt: {})",
                e.leaveId(), e.employeeId(), e.newStatus(), e.reviewer());
    }
}
