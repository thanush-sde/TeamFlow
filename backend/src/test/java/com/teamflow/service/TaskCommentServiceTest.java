
package com.teamflow.service;

import com.teamflow.entity.Task;
import com.teamflow.entity.TaskComment;
import com.teamflow.entity.User;
import com.teamflow.project.dto.TaskCommentRequest;
import com.teamflow.project.dto.TaskCommentResponse;
import com.teamflow.repository.TaskCommentRepository;
import com.teamflow.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskCommentServiceTest {

    @Mock
    private TaskCommentRepository commentRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private TaskActivityService taskActivityService;

    @Mock
    private ProjectAccessService projectAccessService;

    @Mock
    private User user;

    @Mock
    private Task task;

    @InjectMocks
    private TaskCommentService taskCommentService;

    private TaskComment comment;

    @BeforeEach
    void setUp() {
        comment = new TaskComment();
        comment.setId(100L);
        comment.setTask(task);
        comment.setContent("This is a test comment");
        comment.setAuthor(user);
    }

    @Test
    void addCommentSuccessfully() {

        when(user.getId()).thenReturn(10L);
        when(user.getName()).thenReturn("Thanush");
        when(task.getId()).thenReturn(1L);

        when(taskRepository.findById(1L))
                .thenReturn(Optional.of(task));

        when(commentRepository.save(any(TaskComment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskCommentRequest request =
                new TaskCommentRequest("  This is a test comment  ");

        TaskCommentResponse response =
                taskCommentService.addComment(1L, request, user);

        assertNotNull(response);
        assertEquals(1L, response.taskId());
        assertEquals("This is a test comment", response.content());
        assertEquals(10L, response.authorId());
        assertEquals("Thanush", response.authorName());

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository).save(any(TaskComment.class));
        verify(taskActivityService).record(
                any(Task.class),
                eq(user),
                eq("COMMENT_ADDED"),
                anyString()
        );
    }

    @Test
    void addCommentThrowsExceptionWhenTaskNotFound() {

        when(taskRepository.findById(1L))
                .thenReturn(Optional.empty());

        TaskCommentRequest request =
                new TaskCommentRequest("Test comment");

        assertThrows(
                IllegalArgumentException.class,
                () -> taskCommentService.addComment(1L, request, user)
        );

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository, never()).save(any(TaskComment.class));
        verifyNoInteractions(taskActivityService);
    }

    @Test
    void getCommentsSuccessfully() {

        when(task.getId()).thenReturn(1L);
        when(user.getId()).thenReturn(10L);
        when(user.getName()).thenReturn("Thanush");

        when(taskRepository.existsById(1L)).thenReturn(true);

        when(commentRepository.findAllByTask_IdOrderByCreatedAtAsc(1L))
                .thenReturn(List.of(comment));

        List<TaskCommentResponse> responses =
                taskCommentService.getComments(1L);

        assertNotNull(responses);
        assertEquals(1, responses.size());
        assertEquals(100L, responses.get(0).id());
        assertEquals(1L, responses.get(0).taskId());
        assertEquals("This is a test comment", responses.get(0).content());
        assertEquals(10L, responses.get(0).authorId());
        assertEquals("Thanush", responses.get(0).authorName());

        verify(projectAccessService).checkTaskAccess(1L);
        verify(taskRepository).existsById(1L);
    }

    @Test
    void getCommentsThrowsExceptionWhenTaskNotFound() {

        when(taskRepository.existsById(1L)).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> taskCommentService.getComments(1L)
        );

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository, never())
                .findAllByTask_IdOrderByCreatedAtAsc(anyLong());
    }

    @Test
    void updateCommentSuccessfully() {

        when(user.getId()).thenReturn(10L);
        when(user.getName()).thenReturn("Thanush");
        when(task.getId()).thenReturn(1L);

        when(commentRepository.findByIdAndAuthor_Id(100L, 10L))
                .thenReturn(Optional.of(comment));

        when(commentRepository.save(any(TaskComment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        TaskCommentRequest request =
                new TaskCommentRequest("  Updated comment  ");

        TaskCommentResponse response =
                taskCommentService.updateComment(1L, 100L, request, user);

        assertNotNull(response);
        assertEquals("Updated comment", response.content());
        assertEquals(1L, response.taskId());

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository).save(comment);
        verify(taskActivityService).record(
                eq(task),
                eq(user),
                eq("COMMENT_UPDATED"),
                anyString()
        );
    }

    @Test
    void updateCommentThrowsExceptionWhenCommentNotOwnedByUser() {

        when(user.getId()).thenReturn(20L);

        when(commentRepository.findByIdAndAuthor_Id(100L, 20L))
                .thenReturn(Optional.empty());

        TaskCommentRequest request =
                new TaskCommentRequest("Updated comment");

        assertThrows(
                IllegalArgumentException.class,
                () -> taskCommentService.updateComment(1L, 100L, request, user)
        );

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository, never()).save(any(TaskComment.class));
    }

    @Test
    void updateCommentThrowsExceptionWhenCommentBelongsToAnotherTask() {

        Task anotherTask = mock(Task.class);
        when(anotherTask.getId()).thenReturn(2L);

        comment.setTask(anotherTask);

        when(user.getId()).thenReturn(10L);

        when(commentRepository.findByIdAndAuthor_Id(100L, 10L))
                .thenReturn(Optional.of(comment));

        TaskCommentRequest request =
                new TaskCommentRequest("Updated comment");

        assertThrows(
                IllegalArgumentException.class,
                () -> taskCommentService.updateComment(1L, 100L, request, user)
        );

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository, never()).save(any(TaskComment.class));
    }

    @Test
    void deleteCommentSuccessfully() {

        when(user.getId()).thenReturn(10L);
        when(task.getId()).thenReturn(1L);

        when(commentRepository.findByIdAndAuthor_Id(100L, 10L))
                .thenReturn(Optional.of(comment));

        taskCommentService.deleteComment(1L, 100L, user);

        verify(projectAccessService).checkTaskAccess(1L);
        verify(taskActivityService).record(
                eq(task),
                eq(user),
                eq("COMMENT_DELETED"),
                anyString()
        );
        verify(commentRepository).delete(comment);
    }

    @Test
    void deleteCommentThrowsExceptionWhenCommentNotOwnedByUser() {

        when(user.getId()).thenReturn(20L);

        when(commentRepository.findByIdAndAuthor_Id(100L, 20L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> taskCommentService.deleteComment(1L, 100L, user)
        );

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository, never()).delete(any(TaskComment.class));
    }

    @Test
    void deleteCommentThrowsExceptionWhenCommentBelongsToAnotherTask() {

        Task anotherTask = mock(Task.class);
        when(anotherTask.getId()).thenReturn(2L);

        comment.setTask(anotherTask);

        when(user.getId()).thenReturn(10L);

        when(commentRepository.findByIdAndAuthor_Id(100L, 10L))
                .thenReturn(Optional.of(comment));

        assertThrows(
                IllegalArgumentException.class,
                () -> taskCommentService.deleteComment(1L, 100L, user)
        );

        verify(projectAccessService).checkTaskAccess(1L);
        verify(commentRepository, never()).delete(any(TaskComment.class));
    }
}
