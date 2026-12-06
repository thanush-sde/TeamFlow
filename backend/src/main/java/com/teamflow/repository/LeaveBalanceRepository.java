
package com.teamflow.repository;

import com.teamflow.entity.LeaveBalance;
import com.teamflow.entity.LeaveType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface LeaveBalanceRepository
        extends JpaRepository<LeaveBalance, Long> {

    Optional<LeaveBalance> findByEmployee_IdAndLeaveTypeAndYear(
            Long employeeId, LeaveType leaveType, int year);

    List<LeaveBalance> findByEmployee_IdAndYear(
            Long employeeId, int year);
}
