
package com.teamflow.repository;

import com.teamflow.entity.Attendance;
import com.teamflow.entity.AttendanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    boolean existsByEmployee_IdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate
    );

    Optional<Attendance> findByEmployee_IdAndAttendanceDate(
            Long employeeId,
            LocalDate attendanceDate
    );

    List<Attendance> findAllByEmployee_IdOrderByAttendanceDateDesc(
            Long employeeId
    );

    List<Attendance> findAllByOrderByAttendanceDateDesc();

    long countByStatus(AttendanceStatus status);
}
