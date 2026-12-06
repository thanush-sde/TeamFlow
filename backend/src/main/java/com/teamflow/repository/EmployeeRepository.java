
package com.teamflow.repository;

import com.teamflow.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    boolean existsByEmail(String email);

    Optional<Employee> findByEmailIgnoreCase(String email);

    List<Employee> findAllByDepartment_Id(Long departmentId);
}
