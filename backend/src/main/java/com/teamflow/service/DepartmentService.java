
package com.teamflow.service;

import com.teamflow.department.dto.DepartmentRequest;
import com.teamflow.entity.Department;
import com.teamflow.exception.DuplicateResourceException;
import com.teamflow.repository.DepartmentRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;

    public DepartmentService(DepartmentRepository departmentRepository) {
        this.departmentRepository = departmentRepository;
    }

    public Department createDepartment(DepartmentRequest request) {

        if (departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException(
                    "Department already exists"
            );
        }

        Department department = new Department();
        department.setName(request.name());
        department.setDescription(request.description());

        return departmentRepository.save(department);
    }

    public List<Department> getAllDepartments() {
        return departmentRepository.findAll();
    }

    public Department getDepartmentById(Long id) {
        return departmentRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Department not found with ID: " + id)
                );
    }

    public Department updateDepartment(Long id, DepartmentRequest request) {

        Department department = getDepartmentById(id);

        boolean nameChanged =
                !department.getName().equalsIgnoreCase(request.name());

        if (nameChanged &&
                departmentRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateResourceException(
                    "Department name already exists"
            );
        }

        department.setName(request.name());
        department.setDescription(request.description());

        return departmentRepository.save(department);
    }

    public void deleteDepartment(Long id) {

        Department department = getDepartmentById(id);

        departmentRepository.delete(department);
    }
}
