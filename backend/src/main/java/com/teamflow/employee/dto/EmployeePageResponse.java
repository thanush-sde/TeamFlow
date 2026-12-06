
package com.teamflow.employee.dto;

import com.teamflow.entity.Employee;

import java.util.List;

public record EmployeePageResponse(
        List<Employee> content,
        int pageNumber,
        int pageSize,
        long totalElements,
        int totalPages,
        boolean last
) {
}
