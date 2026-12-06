
package com.teamflow.service;

import com.teamflow.entity.Employee;
import com.teamflow.entity.LeaveBalance;
import com.teamflow.entity.LeaveType;
import com.teamflow.leave.dto.LeaveBalanceResponse;
import com.teamflow.repository.EmployeeRepository;
import com.teamflow.repository.LeaveBalanceRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveBalanceServiceTest {

    @Mock
    private LeaveBalanceRepository balanceRepository;

    @Mock
    private EmployeeRepository employeeRepository;

    @Mock
    private Employee employee;

    @InjectMocks
    private LeaveBalanceService leaveBalanceService;

    private LeaveBalance createBalance(
            LeaveType type,
            int totalDays,
            int usedDays) {

        LeaveBalance balance = new LeaveBalance();

        balance.setEmployee(employee);
        balance.setLeaveType(type);
        balance.setYear(2026);
        balance.setTotalDays(totalDays);
        balance.setUsedDays(usedDays);

        return balance;
    }

    // 1. Create default balances for an employee

    @Test
    void getMyBalancesShouldCreateDefaultBalances() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employee.getId()).thenReturn(1L);
        when(employee.getFirstName()).thenReturn("Thanush");
        when(employee.getLastName()).thenReturn("K");

        List<LeaveBalance> savedBalances = new ArrayList<>();

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.CASUAL, 2026))
                .thenReturn(Optional.empty());

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.SICK, 2026))
                .thenReturn(Optional.empty());

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.EARNED, 2026))
                .thenReturn(Optional.empty());

        when(balanceRepository.save(any(LeaveBalance.class)))
                .thenAnswer(invocation -> {
                    LeaveBalance balance = invocation.getArgument(0);
                    savedBalances.add(balance);
                    return balance;
                });

        when(balanceRepository.findByEmployee_IdAndYear(1L, 2026))
                .thenAnswer(invocation -> savedBalances);

        List<LeaveBalanceResponse> responses =
                leaveBalanceService.getMyBalances(1L, 2026);

        assertEquals(3, responses.size());

        assertEquals(12, responses.stream()
                .filter(b -> b.leaveType() == LeaveType.CASUAL)
                .findFirst().orElseThrow().totalDays());

        assertEquals(12, responses.stream()
                .filter(b -> b.leaveType() == LeaveType.SICK)
                .findFirst().orElseThrow().totalDays());

        assertEquals(15, responses.stream()
                .filter(b -> b.leaveType() == LeaveType.EARNED)
                .findFirst().orElseThrow().totalDays());

        verify(balanceRepository, times(3))
                .save(any(LeaveBalance.class));
    }

    // 2. Return existing balances without creating duplicates

    @Test
    void getMyBalancesShouldNotCreateDuplicateBalances() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employee.getId()).thenReturn(1L);
        when(employee.getFirstName()).thenReturn("Thanush");
        when(employee.getLastName()).thenReturn("K");

        List<LeaveBalance> existingBalances = List.of(
                createBalance(LeaveType.CASUAL, 12, 2),
                createBalance(LeaveType.SICK, 12, 1),
                createBalance(LeaveType.EARNED, 15, 3)
        );

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.CASUAL, 2026))
                .thenReturn(Optional.of(existingBalances.get(0)));

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.SICK, 2026))
                .thenReturn(Optional.of(existingBalances.get(1)));

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.EARNED, 2026))
                .thenReturn(Optional.of(existingBalances.get(2)));

        when(balanceRepository.findByEmployee_IdAndYear(1L, 2026))
                .thenReturn(existingBalances);

        List<LeaveBalanceResponse> responses =
                leaveBalanceService.getMyBalances(1L, 2026);

        assertEquals(3, responses.size());

        verify(balanceRepository, never())
                .save(any(LeaveBalance.class));
    }

    // 3. Deduct leave successfully

    @Test
    void deductLeaveShouldUpdateUsedDays() {

        LeaveBalance balance =
                createBalance(LeaveType.CASUAL, 12, 2);

        when(employee.getId()).thenReturn(1L);

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.CASUAL, 2026))
                .thenReturn(Optional.of(balance));

        leaveBalanceService.deductLeave(
                employee,
                LeaveType.CASUAL,
                2026,
                3
        );

        assertEquals(5, balance.getUsedDays());
        assertEquals(7, balance.getRemainingDays());

        verify(balanceRepository).save(balance);
    }

    // 4. Do not deduct unpaid leave

    @Test
    void deductLeaveShouldNotDeductUnpaidLeave() {

        leaveBalanceService.deductLeave(
                employee,
                LeaveType.UNPAID,
                2026,
                5
        );

        verifyNoInteractions(balanceRepository);
    }

    // 5. Reject deduction when balance is insufficient

    @Test
    void deductLeaveShouldRejectInsufficientBalance() {

        LeaveBalance balance =
                createBalance(LeaveType.CASUAL, 12, 10);

        when(employee.getId()).thenReturn(1L);

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.CASUAL, 2026))
                .thenReturn(Optional.of(balance));

        assertThrows(
                IllegalStateException.class,
                () -> leaveBalanceService.deductLeave(
                        employee,
                        LeaveType.CASUAL,
                        2026,
                        5
                )
        );

        assertEquals(10, balance.getUsedDays());

        verify(balanceRepository, never())
                .save(any(LeaveBalance.class));
    }

    // 6. Reject when employee does not exist

    @Test
    void getMyBalancesShouldThrowWhenEmployeeNotFound() {

        when(employeeRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> leaveBalanceService.getMyBalances(100L, 2026)
        );

        verifyNoInteractions(balanceRepository);
    }

    // 7. Create a missing balance during deduction

    @Test
    void deductLeaveShouldCreateBalanceWhenMissing() {

        when(employee.getId()).thenReturn(1L);

        when(balanceRepository
                .findByEmployee_IdAndLeaveTypeAndYear(
                        1L, LeaveType.SICK, 2026))
                .thenReturn(Optional.empty());

        when(balanceRepository.save(any(LeaveBalance.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        leaveBalanceService.deductLeave(
                employee,
                LeaveType.SICK,
                2026,
                2
        );

        verify(balanceRepository, times(2))
                .save(any(LeaveBalance.class));
    }
}
