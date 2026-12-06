
package com.teamflow.service;

import com.teamflow.entity.Task;
import com.teamflow.entity.TaskComment;
import com.teamflow.entity.User;
import com.teamflow.project.dto.TaskCommentRequest;
import com.teamflow.project.dto.TaskCommentResponse;
import com.teamflow.repository.TaskCommentRepository;
import com.teamflow.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TaskCommentService {

    private final TaskCommentRepository commentRepository;
    private final TaskRepository taskRepository;
    private final TaskActivityService activityService;
    private final ProjectAccessService projectAccessService;

    public TaskCommentService(
            TaskCommentRepository commentRepository,
            TaskRepository taskRepository,
            TaskActivityService activityService,
            ProjectAccessService projectAccessService) {

        this.commentRepository = commentRepository;
        this.taskRepository = taskRepository;
        this.activityService = activityService;
        this.projectAccessService = projectAccessService;
    }

    @Transactional
    public TaskCommentResponse addComment(
            Long taskId,
            TaskCommentRequest request,
            User user) {

        projectAccessService.checkTaskAccess(taskId);

        Task task = findTask(taskId);

        TaskComment comment = new TaskComment();
        comment.setTask(task);
        comment.setAuthor(user);
        comment.setContent(request.content().trim());

        TaskComment saved = commentRepository.save(comment);

        activityService.record(
                task,
                user,
                "COMMENT_ADDED",
                "Added a comment to the task"
        );

        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<TaskCommentResponse> getComments(Long taskId) {

        projectAccessService.checkTaskAccess(taskId);

        if (!taskRepository.existsById(taskId)) {
            throw new IllegalArgumentException("Task not found");
        }

        return commentRepository
                .findAllByTask_IdOrderByCreatedAtAsc(taskId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TaskCommentResponse updateComment(
            Long taskId,
            Long commentId,
            TaskCommentRequest request,
            User user) {

        projectAccessService.checkTaskAccess(taskId);

        TaskComment comment = findOwnComment(commentId, user);

        if (!comment.getTask().getId().equals(taskId)) {
            throw new IllegalArgumentException(
                    "Comment does not belong to this task"
            );
        }

        comment.setContent(request.content().trim());

        TaskComment updated = commentRepository.save(comment);

        activityService.record(
                comment.getTask(),
                user,
                "COMMENT_UPDATED",
                "Updated a task comment"
        );

        return toResponse(updated);
    }

    @Transactional
    public void deleteComment(
            Long taskId,
            Long commentId,
            User user) {

        projectAccessService.checkTaskAccess(taskId);

        TaskComment comment = findOwnComment(commentId, user);

        if (!comment.getTask().getId().equals(taskId)) {
            throw new IllegalArgumentException(
                    "Comment does not belong to this task"
            );
        }

        Task task = comment.getTask();

        activityService.record(
                task,
                user,
                "COMMENT_DELETED",
                "Deleted a task comment"
        );

        commentRepository.delete(comment);
    }

    private Task findTask(Long taskId) {

        return taskRepository.findById(taskId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Task not found"));
    }

    private TaskComment findOwnComment(
            Long commentId,
            User user) {

        return commentRepository
                .findByIdAndAuthor_Id(commentId, user.getId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Comment not found or you are not its author"
                        ));
    }

    private TaskCommentResponse toResponse(TaskComment comment) {

        User author = comment.getAuthor();

        return new TaskCommentResponse(
                comment.getId(),
                comment.getTask().getId(),
                comment.getContent(),
                author.getId(),
                author.getName(),
                comment.getCreatedAt(),
                comment.getUpdatedAt()
        );
    }
}
