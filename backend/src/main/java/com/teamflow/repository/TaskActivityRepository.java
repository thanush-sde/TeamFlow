
package com.teamflow.repository;

import com.teamflow.entity.TaskActivity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TaskActivityRepository
        extends JpaRepository<TaskActivity, Long> {

    List<TaskActivity> findAllByTask_IdOrderByCreatedAtDesc(Long taskId);

    void deleteAllByTask_Id(Long taskId);
}
