
package com.teamflow.service;

import com.teamflow.entity.Task;
import com.teamflow.entity.TaskActivity;
import com.teamflow.entity.User;
import com.teamflow.project.dto.TaskActivityResponse;
import com.teamflow.repository.TaskActivityRepository;
import com.teamflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskActivityService {

    private final TaskActivityRepository activityRepository;
    private final TaskRepository taskRepository;

    public TaskActivityService(
            TaskActivityRepository activityRepository,
            TaskRepository taskRepository) {
        this.activityRepository = activityRepository;
        this.taskRepository = taskRepository;
    }

    public void record(
            Task task,
            User user,
            String action,
            String details) {

        TaskActivity activity = new TaskActivity();
        activity.setTask(task);
        activity.setPerformedBy(user);
        activity.setAction(action);
        activity.setDetails(details);

        activityRepository.save(activity);
    }

    @Transactional(readOnly = true)
    public List<TaskActivityResponse> getTaskActivities(Long taskId) {

        if (!taskRepository.existsById(taskId)) {
            throw new IllegalArgumentException("Task not found");
        }

        return activityRepository
                .findAllByTask_IdOrderByCreatedAtDesc(taskId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private TaskActivityResponse toResponse(TaskActivity activity) {

        User user = activity.getPerformedBy();

        return new TaskActivityResponse(
                activity.getId(),
                activity.getTask().getId(),
                activity.getAction(),
                activity.getDetails(),
                user.getId(),
                user.getName(),
                activity.getCreatedAt()
        );
    }
}
