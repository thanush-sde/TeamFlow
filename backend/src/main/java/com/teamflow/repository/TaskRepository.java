
package com.teamflow.repository;

import com.teamflow.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskRepository extends JpaRepository<Task, Long> {

    List<Task> findAllByProject_IdOrderByCreatedAtDesc(Long projectId);

    List<Task> findAllByAssignedEmployee_IdOrderByCreatedAtDesc(
            Long employeeId
    );
}
