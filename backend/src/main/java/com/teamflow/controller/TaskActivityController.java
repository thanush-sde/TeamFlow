
package com.teamflow.controller;

import com.teamflow.project.dto.TaskActivityResponse;
import com.teamflow.service.TaskActivityService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/activities")
public class TaskActivityController {

    private final TaskActivityService activityService;

    public TaskActivityController(TaskActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<TaskActivityResponse> getTaskActivities(
            @PathVariable Long taskId) {

        return activityService.getTaskActivities(taskId);
    }
}
