
package com.teamflow.controller;

import com.teamflow.project.dto.TaskActivityResponse;
import com.teamflow.service.ProjectAccessService;
import com.teamflow.service.TaskActivityService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/activities")
public class TaskActivityController {

    private final TaskActivityService activityService;
    private final ProjectAccessService projectAccessService;

    public TaskActivityController(
            TaskActivityService activityService,
            ProjectAccessService projectAccessService) {

        this.activityService = activityService;
        this.projectAccessService = projectAccessService;
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<TaskActivityResponse> getTaskActivities(
            @PathVariable Long taskId) {

        projectAccessService.checkTaskAccess(taskId);

        return activityService.getTaskActivities(taskId);
    }
}
