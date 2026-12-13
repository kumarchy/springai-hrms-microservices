package com.hrmsAssistant.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "leave_balances",
uniqueConstraints = @UniqueConstraint(columnNames = {"employee_id", "leave_type", "balance_year"}))
public class LeaveBalance {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "employee_id")
    private Employee employee;

    @Enumerated(EnumType.STRING)
    @Column(name = "leave_type", nullable = false)
    private LeaveType leaveType;

    @Column(name = "balance_year", nullable = false)
    private int year;

    @Column(nullable = false)
    private int totalDays;

    @Column(nullable = false)
    private int usedDays;

    @Version
    private Long version;

    public int getRemainingDays(){
        return totalDays - usedDays;
    }
}
