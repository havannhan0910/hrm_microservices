package com.hrm.attendance.service;

import com.hrm.attendance.dto.LeaveRequestDto;
import com.hrm.attendance.entity.LeaveRequest;
import com.hrm.attendance.event.LeaveStatusChangedEvent;
import com.hrm.attendance.exception.ApiException;
import com.hrm.attendance.repository.LeaveRequestRepository;
import com.hrm.attendance.state.LeaveState;
import com.hrm.attendance.state.LeaveStateFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class LeaveService {

    private final LeaveRequestRepository repo;
    private final ApplicationEventPublisher publisher;

    public LeaveService(LeaveRequestRepository repo, ApplicationEventPublisher publisher) {
        this.repo = repo;
        this.publisher = publisher;
    }

    public LeaveRequest create(Long employeeId, LeaveRequestDto dto) {
        if (employeeId == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Thiếu mã nhân viên");
        }
        if (dto.toDate().isBefore(dto.fromDate())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Ngày kết thúc phải sau ngày bắt đầu");
        }
        LeaveRequest r = LeaveRequest.builder()
                .employeeId(employeeId).fromDate(dto.fromDate()).toDate(dto.toDate())
                .type(dto.type()).reason(dto.reason()).build();
        return repo.save(r);
    }

    @Transactional(readOnly = true)
    public List<LeaveRequest> list(Long employeeId) {
        return employeeId == null ? repo.findAllByOrderByCreatedAtDesc()
                : repo.findByEmployeeIdOrderByCreatedAtDesc(employeeId);
    }

    public LeaveRequest approve(Long id, String reviewer) {
        return transition(id, reviewer, Action.APPROVE);
    }

    public LeaveRequest reject(Long id, String reviewer) {
        return transition(id, reviewer, Action.REJECT);
    }

    public LeaveRequest cancel(Long id, Long employeeId) {
        LeaveRequest r = get(id);
        if (employeeId != null && !employeeId.equals(r.getEmployeeId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không thể hủy đơn của người khác");
        }
        return transition(id, null, Action.CANCEL);
    }

    private enum Action { APPROVE, REJECT, CANCEL }

    private LeaveRequest transition(Long id, String reviewer, Action action) {
        LeaveRequest r = get(id);
        LeaveState state = LeaveStateFactory.of(r.getStatus());
        try {
            switch (action) {
                case APPROVE -> state.approve(r, reviewer);
                case REJECT -> state.reject(r, reviewer);
                case CANCEL -> state.cancel(r);
            }
        } catch (IllegalStateException ex) {
            throw new ApiException(HttpStatus.BAD_REQUEST, ex.getMessage());
        }
        LeaveRequest saved = repo.save(r);
        publisher.publishEvent(new LeaveStatusChangedEvent(saved.getId(), saved.getEmployeeId(),
                saved.getStatus(), reviewer));
        return saved;
    }

    private LeaveRequest get(Long id) {
        return repo.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy đơn nghỉ"));
    }
}
