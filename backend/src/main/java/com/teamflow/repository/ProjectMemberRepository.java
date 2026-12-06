
package com.teamflow.repository;

import com.teamflow.entity.ProjectMember;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ProjectMemberRepository
        extends JpaRepository<ProjectMember, Long> {

    boolean existsByProject_IdAndEmployee_Id(
            Long projectId,
            Long employeeId
    );

    List<ProjectMember> findAllByProject_IdOrderByAssignedAtDesc(
            Long projectId
    );

    Optional<ProjectMember> findByProject_IdAndEmployee_Id(
            Long projectId,
            Long employeeId
    );
}
