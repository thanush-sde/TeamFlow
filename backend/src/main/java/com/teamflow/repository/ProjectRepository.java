
package com.teamflow.repository;

import com.teamflow.entity.Project;
import com.teamflow.entity.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    Optional<Project> findById(Long id);

    long countByStatus(ProjectStatus status);
}
