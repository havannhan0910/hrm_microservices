package com.hrm.attendance.repository;

import com.hrm.attendance.entity.LeaveRequest;
import com.hrm.attendance.entity.LeaveStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LeaveRequestRepository extends JpaRepository<LeaveRequest, Long> {
    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(Long employeeId);

    List<LeaveRequest> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT l FROM LeaveRequest l
            WHERE l.employeeId = :employeeId AND l.status = :status
              AND l.fromDate <= :to AND l.toDate >= :from
            """)
    List<LeaveRequest> findOverlapping(@Param("employeeId") Long employeeId, @Param("status") LeaveStatus status,
                                       @Param("from") LocalDate from, @Param("to") LocalDate to);
}
