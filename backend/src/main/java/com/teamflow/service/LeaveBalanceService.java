
package com.teamflow.service;

import com.teamflow.entity.*;
import com.teamflow.leave.dto.LeaveBalanceResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.LeaveBalanceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class LeaveBalanceService {

    private final LeaveBalanceRepository balanceRepository;
    private final EmployeeRepository employeeRepository;

    public LeaveBalanceService(
            LeaveBalanceRepository balanceRepository,
            EmployeeRepository employeeRepository) {
        this.balanceRepository = balanceRepository;
        this.employeeRepository = employeeRepository;
    }

    private int getDefaultDays(LeaveType type) {
        return switch (type) {
            case CASUAL -> 12;
            case SICK -> 12;
            case EARNED -> 15;
            case UNPAID -> 0;
        };
    }

    private LeaveBalance getOrCreate(
            Employee employee, LeaveType type, int year) {

        return balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        employee.getId(), type, year)
                .orElseGet(() -> {
                    LeaveBalance balance = new LeaveBalance();
                    balance.setEmployee(employee);
                    balance.setLeaveType(type);
                    balance.setYear(year);
                    balance.setTotalDays(getDefaultDays(type));
                    balance.setUsedDays(0);

                    return balanceRepository.save(balance);
                });
    }

    @Transactional
    public List<LeaveBalanceResponse> getMyBalances(
            Long employeeId, int year) {

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Employee not found"));

        for (LeaveType type : List.of(
                LeaveType.CASUAL,
                LeaveType.SICK,
                LeaveType.EARNED)) {
            getOrCreate(employee, type, year);
        }

        return balanceRepository.findByEmployee_IdAndYear(employeeId, year)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public void deductLeave(
            Employee employee, LeaveType type, int year, int days) {

        if (type == LeaveType.UNPAID) {
            return;
        }

        LeaveBalance balance = getOrCreate(employee, type, year);

        if (balance.getRemainingDays() < days) {
            throw new IllegalStateException(
                    "Insufficient " + type + " leave balance. Remaining: "
                            + balance.getRemainingDays());
        }

        balance.setUsedDays(balance.getUsedDays() + days);
        balanceRepository.save(balance);
    }

    private LeaveBalanceResponse toResponse(LeaveBalance balance) {
        Employee employee = balance.getEmployee();

        return new LeaveBalanceResponse(
                employee.getId(),
                employee.getFirstName() + " " + employee.getLastName(),
                balance.getLeaveType(),
                balance.getYear(),
                balance.getTotalDays(),
                balance.getUsedDays(),
                balance.getRemainingDays()
        );
    }
}
