
package com.teamflow.repository;

import com.teamflow.entity.Task;
import com.teamflow.entity.TaskStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {


    List<Task> findAllByProject_IdOrderByCreatedAtDesc(Long projectId);

    List<Task> findAllByAssignedEmployee_IdOrderByCreatedAtDesc(
            Long employeeId
    );


    long countByStatus(TaskStatus status);

    long countByAssignedEmployee_Id(Long employeeId);

    long countByAssignedEmployee_IdAndStatusNot(
            Long employeeId,
            TaskStatus status
    );
}
