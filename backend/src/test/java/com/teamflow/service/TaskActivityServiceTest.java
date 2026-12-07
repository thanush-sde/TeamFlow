
package com.teamflow.service;

import com.teamflow.entity.Task;
import com.teamflow.entity.TaskActivity;
import com.teamflow.entity.User;
import com.teamflow.project.dto.TaskActivityResponse;
import com.teamflow.repository.TaskActivityRepository;
import com.teamflow.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskActivityServiceTest {

    @Mock
    private TaskActivityRepository activityRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private Task task;

    @Mock
    private User user;

    @Mock
    private TaskActivity activity;

    @InjectMocks
    private TaskActivityService taskActivityService;

    @Test
    void recordActivitySuccessfully() {

        taskActivityService.record(
                task,
                user,
                "TASK_CREATED",
                "Created a new task"
        );

        ArgumentCaptor<TaskActivity> captor =
                ArgumentCaptor.forClass(TaskActivity.class);

        verify(activityRepository).save(captor.capture());

        TaskActivity savedActivity = captor.getValue();

        assertEquals(task, savedActivity.getTask());
        assertEquals(user, savedActivity.getPerformedBy());
        assertEquals("TASK_CREATED", savedActivity.getAction());
        assertEquals("Created a new task", savedActivity.getDetails());
    }

    @Test
    void getTaskActivitiesSuccessfully() {

        LocalDateTime createdAt = LocalDateTime.now();

        when(taskRepository.existsById(1L)).thenReturn(true);

        when(activityRepository.findAllByTask_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of(activity));

        when(activity.getId()).thenReturn(100L);
        when(activity.getTask()).thenReturn(task);
        when(activity.getAction()).thenReturn("TASK_CREATED");
        when(activity.getDetails()).thenReturn("Created a new task");
        when(activity.getPerformedBy()).thenReturn(user);
        when(activity.getCreatedAt()).thenReturn(createdAt);

        when(task.getId()).thenReturn(1L);
        when(user.getId()).thenReturn(10L);
        when(user.getName()).thenReturn("Thanush");

        List<TaskActivityResponse> responses =
                taskActivityService.getTaskActivities(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());

        TaskActivityResponse response = responses.get(0);

        assertEquals(100L, response.id());
        assertEquals(1L, response.taskId());
        assertEquals("TASK_CREATED", response.action());
        assertEquals("Created a new task", response.details());
        assertEquals(10L, response.performedById());
        assertEquals("Thanush", response.performedByName());
        assertEquals(createdAt, response.createdAt());

        verify(taskRepository).existsById(1L);
        verify(activityRepository)
                .findAllByTask_IdOrderByCreatedAtDesc(1L);
    }

    @Test
    void getTaskActivitiesReturnsEmptyList() {

        when(taskRepository.existsById(1L)).thenReturn(true);

        when(activityRepository.findAllByTask_IdOrderByCreatedAtDesc(1L))
                .thenReturn(List.of());

        List<TaskActivityResponse> responses =
                taskActivityService.getTaskActivities(1L);

        assertNotNull(responses);
        assertTrue(responses.isEmpty());

        verify(taskRepository).existsById(1L);
        verify(activityRepository)
                .findAllByTask_IdOrderByCreatedAtDesc(1L);
    }

    @Test
    void getTaskActivitiesThrowsExceptionWhenTaskNotFound() {

        when(taskRepository.existsById(1L)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskActivityService.getTaskActivities(1L)
        );

        verify(taskRepository).existsById(1L);

        verify(activityRepository, never())
                .findAllByTask_IdOrderByCreatedAtDesc(1L);
    }

    @Test
    void recordDifferentActivityTypesSuccessfully() {

        taskActivityService.record(
                task,
                user,
                "STATUS_CHANGED",
                "Changed status from TODO to IN_PROGRESS"
        );

        ArgumentCaptor<TaskActivity> captor =
                ArgumentCaptor.forClass(TaskActivity.class);

        verify(activityRepository).save(captor.capture());

        TaskActivity savedActivity = captor.getValue();

        assertEquals("STATUS_CHANGED", savedActivity.getAction());
        assertEquals(
                "Changed status from TODO to IN_PROGRESS",
                savedActivity.getDetails()
        );
    }
}
