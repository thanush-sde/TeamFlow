
package com.teamflow.repository;

import com.teamflow.entity.TaskComment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TaskCommentRepository
        extends JpaRepository<TaskComment, Long> {

    List<TaskComment> findAllByTask_IdOrderByCreatedAtAsc(Long taskId);

    Optional<TaskComment> findByIdAndAuthor_Id(
            Long commentId,
            Long authorId
    );

    void deleteAllByTask_Id(Long taskId);
}
