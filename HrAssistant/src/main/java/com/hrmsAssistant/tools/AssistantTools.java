package com.hrmsAssistant.tools;

import com.hrmsAssistant.dto.EmployeeSummary;
import com.hrmsAssistant.dto.LeaveRequestResponse;
import com.hrmsAssistant.dto.ManagerInfo;
import com.hrmsAssistant.service.EmployeeService;
import com.hrmsAssistant.service.LeaveService;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

@Component
@Slf4j
@RequiredArgsConstructor
public class AssistantTools {
    private final EmployeeService employeeService;
    private final LeaveService leaveService;

    @Tool(description = "Get the logged-in employee's own profile: name, email, department, job title, " + "hire date and employment status.")
    public Object getProfile(ToolContext ctx){
        return run(() -> employeeService.getProfile(employeeId(ctx)));
    }

    @Tool(description = "Get the logged-in employee's manager (who they report to).")
    public Object getManager(ToolContext ctx){
        return run(() -> {
            ManagerInfo info = employeeService.getManagerOf(employeeId(ctx));
            if (info == null) {
                return Map.of("message", "No manager is recorded for this employee.");
            }
            return info;
        });
    }

    @Tool(description = "Get the logged-in employee's leave balances for the current year: total, used and "
            + "remaining days for each leave type.")
    public Object getMyLeaveBalance(ToolContext ctx){
        return run(() -> leaveService.getMyBalance(employeeId(ctx)));
    }

    @Tool(description = "Get the logged-in employee's most recent leave requests (up to 10) with their status "
            + "(PENDING, APPROVED, REJECTED, CANCELLED), dates and any manager comment.")
    public Object getMyLeaveRequests(ToolContext ctx){
        return run(() -> {
            List<LeaveRequestResponse> all = leaveService.getMyRequest(employeeId(ctx));
            return all.isEmpty() ? Map.of("message", "No leave requests found.") : all.stream().limit(10).toList();
        });
    }

    @Tool(description = "MANAGERS ONLY. List the logged-in manager's direct reports (name, job title, department).")
    public Object getMyTeam(ToolContext ctx){
        return run(() -> {
            requireManager(ctx);
            List<EmployeeSummary> team = employeeService.getTeam(employeeId(ctx));
            return team.isEmpty() ? Map.of("message", "You have no direct reports.") : team;
        });
    }

    @Tool(description = "MANAGERS ONLY. Look up the details of one of the logged-in manager's own direct reports "
            + "by name. It cannot find anyone who is not a direct report of the manager.")
    public Object findTeamMember(@ToolParam(description = "Full or partial name of the team member") String name,
                                 ToolContext ctx){
        return run(() -> {
            requireManager(ctx);
            if (name == null || name.isBlank()){
                throw new IllegalArgumentException("A name is required");
            }

            String callerId = employeeId(ctx);
            String needle = name.trim().toLowerCase();

            List<EmployeeSummary> matches = employeeService.getTeam(callerId).stream().filter(e -> e.getName() !=null && e.getName().toLowerCase().contains(needle))
                    .limit(5)
                    .toList();

            if (matches.isEmpty()){
                return Map.of("message", "No direct report matches that name.");
            }

            return matches.stream().map(m -> employeeService.getTeamMember(m.getId(), callerId)).toList();
        });
    }

    @Tool(description = "MANAGERS ONLY. List leave requests from the manager's direct reports that are waiting "
            + "for a decision. This tool only reads; it cannot approve or reject.")
    public Object getPendingLeaveForMyTeam(ToolContext ctx){
        return run(() ->{
            requireManager(ctx);

            List<LeaveRequestResponse> pending = leaveService.getPendingForManager(employeeId(ctx));
            return pending.isEmpty() ? Map.of("message", "No pending leave requests from your team.") : pending;
        });
    }

    private void requireManager(ToolContext ctx){
        Object role = ctx.getContext().get("role");
        if (role == null || !Set.of("MANAGER", "HR_ADMIN").contains(role.toString())){
            throw new IllegalStateException("This information is available to managers only.");
        }
    }

    private String employeeId(ToolContext ctx) { return fromContext(ctx, "employeeId");}
    private String conversationId(ToolContext ctx) { return fromContext(ctx, "conversationId"); }
    private String turnId(ToolContext ctx) { return fromContext(ctx, "turnId"); }

    private String fromContext(ToolContext ctx, String key){
        Object value = ctx == null ? null : ctx.getContext().get(key);
        if (value == null){
            throw new IllegalStateException("Your identity could not be verified for this request");
        }

        return value.toString();
    }

    private Object run(Supplier<Object> action){
        try {
            return action.get();
        }catch (IllegalArgumentException | IllegalStateException | EntityNotFoundException | AccessDeniedException e){
            return Map.of("error", e.getMessage());
        }catch (Exception e){
            log.error("HR tool failed", e);
            return Map.of("error", "Something went wrong while processing this request.");
        }
    }
}
