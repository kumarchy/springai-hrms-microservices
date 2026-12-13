package com.hrmsAssistant.repository;

import com.hrmsAssistant.model.LeaveRequest;
import com.hrmsAssistant.model.LeaveStatus;
import com.hrmsAssistant.model.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;

public interface LeaveRequestRepository  extends JpaRepository<LeaveRequest, String> {
    List<LeaveRequest> findByEmployeeIdOrderByCreatedAtDesc(String employeeId);

    List<LeaveRequest> findByEmployeeManagerIdAndStatusOrderByCreatedAtAsc(String managerId, LeaveStatus status);

    boolean existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            String employeeId, Collection<LeaveStatus> statuses, LocalDate newEnd, LocalDate newStart
    );

    @Query("""
          select coalesce(sum(r.days), 0) from LeaveRequest r 
          where r.employee.id = :employeeId
          and r.leaveType = :leaveType
          and r.status = :status
          and r.startDate >= :from and r.startDate <= :to
          """)
    long sumDays(@Param("employeeId") String employeeId,
                 @Param("leaveType") LeaveType leaveType,
                 @Param("status") LeaveStatus status,
                 @Param("from") LocalDate from,
                 @Param("to") LocalDate to);
}
