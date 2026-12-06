
package com.teamflow.controller;

import com.teamflow.entity.User;
import com.teamflow.project.dto.TaskCommentRequest;
import com.teamflow.project.dto.TaskCommentResponse;
import com.teamflow.service.TaskCommentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks/{taskId}/comments")
public class TaskCommentController {

    private final TaskCommentService commentService;

    public TaskCommentController(TaskCommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping
    @PreAuthorize("isAuthenticated()")
    public TaskCommentResponse addComment(
            @PathVariable Long taskId,
            @Valid @RequestBody TaskCommentRequest request) {

        return commentService.addComment(
                taskId, request, getLoggedInUser()
        );
    }

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<TaskCommentResponse> getComments(
            @PathVariable Long taskId) {

        return commentService.getComments(taskId);
    }

    @PutMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public TaskCommentResponse updateComment(
            @PathVariable Long taskId,
            @PathVariable Long commentId,
            @Valid @RequestBody TaskCommentRequest request) {

        return commentService.updateComment(
                taskId, commentId, request, getLoggedInUser()
        );
    }

    @DeleteMapping("/{commentId}")
    @PreAuthorize("isAuthenticated()")
    public String deleteComment(
            @PathVariable Long taskId,
            @PathVariable Long commentId) {

        commentService.deleteComment(
                taskId, commentId, getLoggedInUser()
        );

        return "Comment deleted successfully";
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !(authentication.getPrincipal() instanceof User)) {

            throw new IllegalStateException("User is not authenticated");
        }

        return (User) authentication.getPrincipal();
    }
}
