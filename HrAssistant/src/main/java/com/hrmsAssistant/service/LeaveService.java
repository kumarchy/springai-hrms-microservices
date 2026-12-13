package com.hrmsAssistant.service;

import com.hrmsAssistant.dto.ApplyLeaveRequest;
import com.hrmsAssistant.dto.LeaveBalanceResponse;
import com.hrmsAssistant.dto.LeaveRequestResponse;
import com.hrmsAssistant.dto.SetLeaveBalanceRequest;
import com.hrmsAssistant.model.*;
import com.hrmsAssistant.repository.EmployeeRepository;
import com.hrmsAssistant.repository.LeaveBalanceRepository;
import com.hrmsAssistant.repository.LeaveRequestRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaveService {
    private final EmployeeRepository employeeRepository;
    private final LeaveBalanceRepository leaveBalanceRepository;
    private final LeaveRequestRepository leaveRequestRepository;

    private static final Map<LeaveType, Integer> DEFAULT_ENTITLEMENT = new EnumMap<>(LeaveType.class);
    static {
        DEFAULT_ENTITLEMENT.put(LeaveType.ANNUAL, 18);
        DEFAULT_ENTITLEMENT.put(LeaveType.SICK, 12);
        DEFAULT_ENTITLEMENT.put(LeaveType.CASUAL, 6);
    }

    // HR admin: set a balance (maternity, extra days, corrections)

    @Transactional
    public LeaveBalanceResponse setBalance(String employeeId, SetLeaveBalanceRequest request){
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        if (request.getLeaveType() == LeaveType.UNPAID){
            throw new IllegalArgumentException("Unpaid leave has no balance");
        }

        LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndYear(employeeId, request.getLeaveType(), request.getYear())
                .orElseGet(() -> LeaveBalance.builder()
                        .employee(employee)
                        .leaveType(request.getLeaveType())
                        .year(request.getYear())
                        .usedDays(0)
                        .build());

        if (request.getTotalDays() < balance.getUsedDays()){
            throw new IllegalArgumentException("Total days cannot be less than the " + balance.getUsedDays() + " day(s) already used");
        }

        balance.setTotalDays(request.getTotalDays());
        return toBalanceResponse(leaveBalanceRepository.save(balance));
    }

    private LeaveBalanceResponse toBalanceResponse(LeaveBalance balance){
        return LeaveBalanceResponse.builder()
                .leaveType(balance.getLeaveType())
                .year(balance.getYear())
                .totalDays(balance.getTotalDays())
                .usedDays(balance.getUsedDays())
                .remainingDays(balance.getRemainingDays())
                .build();
    }

    @Transactional
    public List<LeaveBalanceResponse> getMyBalance(String employeeId){
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        int year = LocalDate.now().getYear();
        ensureDefaultBalance(employee, year);

        return leaveBalanceRepository.findByEmployeeIdAndYear(employeeId, year).stream()
                .map(this::toBalanceResponse).toList();
    }

    @Transactional
    public LeaveRequestResponse applyForLeave(String employeeId, ApplyLeaveRequest request){
        Employee employee = employeeRepository.findById(employeeId).orElseThrow(() -> new EntityNotFoundException("Employee not found"));

        LocalDate today = LocalDate.now();
        LocalDate start = request.getStartDate();
        LocalDate end = request.getEndDate();
        LeaveType type = request.getLeaveType();

        if (employee.getStatus() == EmployeeStatus.TERMINATED){
            throw new IllegalStateException("Inactive employees cannot apply for leave");
        }

        if (employee.getManager() == null){
            throw new IllegalStateException("You have no manager assigned, so your leave cannot be approved. Please contact HR.");
        }

        if (end.isBefore(start)){
            throw new IllegalArgumentException("End date cannot be before start date");
        }

        if (start.getYear() != end.getYear()){
            throw new IllegalArgumentException("Leave cannot span two calendar years. Submit a separate request for each year.");
        }

        if (start.getYear() > today.getYear() + 1){
            throw new IllegalArgumentException("Leave can be requested only for the current or next year");
        }

        if (type != LeaveType.SICK && start.isBefore(today
        )){
            throw new IllegalArgumentException("Start date cannot be in the past");
        }

        int days = (int) ChronoUnit.DAYS.between(start
        , end) +1;

        boolean overlaps = leaveRequestRepository.existsByEmployeeIdAndStatusInAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
                employeeId,
                Set.of(LeaveStatus.PENDING, LeaveStatus.APPROVED),
                end,
                start
        );

        if (overlaps){
            throw new IllegalStateException("You already have a pending or approved leave that overlaps these dates");
        }

        if (type != LeaveType.UNPAID){
            int year = start.getYear();
            ensureDefaultBalance(employee, year);
            LeaveBalance balance = leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndYear(employeeId, type, year)
                    .orElseThrow(() -> new IllegalArgumentException("No " + type + " leave balance is set up for you in " +  year + ". Please contact HR."));

            long alreadyPending = leaveRequestRepository.sumDays(employeeId, type, LeaveStatus.PENDING, LocalDate.of(year
            , 1, 1), LocalDate.of(year, 12, 31));

            long available = balance.getRemainingDays() - alreadyPending;

            if (days > available){
                throw new IllegalArgumentException("Insufficient " + type + " leave balance. Available: " + Math.max(available, 0) + " day(s), requested: " + days);
            }
        }

        LeaveRequest request1 = LeaveRequest.builder()
                .employee(employee)
                .leaveType(type)
                .startDate(start)
                .endDate(end)
                .days(days)
                .reason(request.getReason())
                .status(LeaveStatus.PENDING)
                .build();

        return toRequestResponse(leaveRequestRepository.save(request1));
    }

    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getMyRequest(String employeeId){
        return leaveRequestRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream()
                .map(this::toRequestResponse)
                .toList();
    }

    @Transactional
    public LeaveRequestResponse cancelMyRequest(String requestId, String employeeId){
        LeaveRequest request = leaveRequestRepository.findById(requestId)
                .filter(r ->r.getEmployee().getId().equals(employeeId))
                .orElseThrow(() -> new EntityNotFoundException("Leave request not found"));

        if (request.getStatus() == LeaveStatus.PENDING){
            request.setStatus(LeaveStatus.CANCELLED);
        } else if (request.getStatus() == LeaveStatus.APPROVED && request.getStartDate().isAfter(LocalDate.now())) {
            // approved but not started yet: give the days back
            if (request.getLeaveType() !=LeaveType.UNPAID){
                LeaveBalance balance = findBalance(request);
                balance.setUsedDays(Math.max(0, balance.getUsedDays() - request.getDays()));
            }
            request.setStatus(LeaveStatus.CANCELLED);
        }else {
            throw new IllegalStateException("Only pending requests, or approved leave that has not started, can be cancelled");
        }
        return toRequestResponse(request);
    }

    // Manager: pending requests and decisions
    @Transactional(readOnly = true)
    public List<LeaveRequestResponse> getPendingForManager(String managerEmployeeId){
        return leaveRequestRepository.findByEmployeeManagerIdAndStatusOrderByCreatedAtAsc(managerEmployeeId, LeaveStatus.PENDING)
                .stream().map(this::toRequestResponse).toList();
    }

    @Transactional
    public LeaveRequestResponse approve(String requestId, String managerEmployeeId, String comment){
        LeaveRequest request = findRequestForManager(requestId, managerEmployeeId);
        ensurePending(request);

        if (request.getLeaveType() != LeaveType.UNPAID){
            LeaveBalance balance = findBalance(request);
            if (request.getDays() > balance.getRemainingDays()){
                throw new IllegalStateException("The employee no longer has enough " + request.getLeaveType() + " leave balance to approve this request");
            }
            balance.setUsedDays(balance.getUsedDays() + request.getDays());
        }

        request.setStatus(LeaveStatus.APPROVED);
        finishDecision(request, managerEmployeeId, comment);
        return toRequestResponse(request);
    }

    @Transactional
    public LeaveRequestResponse reject(String requestId, String managerEmployeeId, String comment){
        if (comment == null || comment.isBlank()){
            throw new IllegalArgumentException("A comment is required when rejecting a leave request");
        }

        LeaveRequest request = findRequestForManager(requestId, managerEmployeeId);
        ensurePending(request);

        request.setStatus(LeaveStatus.REJECTED);
        finishDecision(request, managerEmployeeId, comment);
        return toRequestResponse(request);
    }

    public void ensureDefaultBalance(Employee employee, int year){
        Set<LeaveType> existing = leaveBalanceRepository.findByEmployeeIdAndYear(employee.getId(), year
        ).stream()
                .map(LeaveBalance::getLeaveType)
                .collect(Collectors.toSet());

        DEFAULT_ENTITLEMENT.forEach((type, total) ->{
            if (!existing.contains(type)){
                leaveBalanceRepository.save(LeaveBalance.builder()
                        .employee(employee)
                        .leaveType(type)
                        .year(year)
                        .totalDays(total)
                        .usedDays(0)
                        .build());
            }
        });
    }

    private LeaveRequestResponse toRequestResponse(LeaveRequest request){
        return LeaveRequestResponse.builder()
                .id(request.getId())
                .employeeId(request.getEmployee().getId())
                .employeeName(request.getEmployee().getFirstName() + " " + request.getEmployee().getLastName())
                .leaveType(request.getLeaveType())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .days(request.getDays())
                .reason(request.getReason())
                .status(request.getStatus())
                .approverName(request.getApprover() == null ? null : request.getApprover().getFirstName() + " " + request.getApprover().getLastName())
                .decisionComment(request.getDecisionComment())
                .createdAt(request.getCreatedAt())
                .decidedAt(request.getDecidedAt())
                .build();
    }

    private Employee findEmployee(String employeeId){
        return employeeRepository.findById(employeeId)
                .orElseThrow(() -> new EntityNotFoundException("Employee not found"));
    }

    private LeaveRequest findRequestForManager(String requestId, String managerEmployeeId){
        return leaveRequestRepository.findById(requestId).filter(r ->r.getEmployee().getManager() !=null
        && r.getEmployee().getManager().getId().equals(managerEmployeeId))
                .orElseThrow(() ->new EntityNotFoundException("Leave request not found"));
    }

    private void ensurePending(LeaveRequest request){
        if (request.getStatus() != LeaveStatus.PENDING){
            throw new IllegalStateException("This request has already been " + request.getStatus());
        }
    }

    private void finishDecision(LeaveRequest request, String managerEmployeeId, String comment){
        request.setApprover(findEmployee(managerEmployeeId));
        request.setDecisionComment(comment);
        request.setDecidedAt(LocalDateTime.now());
    }

    private LeaveBalance findBalance(LeaveRequest request){
        return leaveBalanceRepository.findByEmployeeIdAndLeaveTypeAndYear(request.getEmployee().getId(),
                request.getLeaveType(), request.getStartDate().getYear())
                .orElseThrow(() -> new IllegalStateException("Leave balance record not found"));
    }

}
