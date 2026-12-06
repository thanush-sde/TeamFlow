
package com.teamflow.controller;

import com.teamflow.employee.dto.EmployeePageResponse;
import com.teamflow.employee.dto.UpdateEmployeeProfileRequest;
import com.teamflow.entity.Employee;
import com.teamflow.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/employees")
@CrossOrigin(origins = "http://localhost:5173")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Get all employees with pagination, sorting and search
    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    @GetMapping
    public EmployeePageResponse getAllEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String keyword) {

        return employeeService.getAllEmployees(
                page, size, sortBy, direction, keyword
        );
    }

    // Get own employee profile
    @PreAuthorize("isAuthenticated()")
    @GetMapping("/me")
    public Employee getMyProfile(Authentication authentication) {
        return employeeService.getMyProfile(
                authentication.getName()
        );
    }

    // Update permitted fields in own profile
    @PreAuthorize("isAuthenticated()")
    @PutMapping("/me")
    public Employee updateMyProfile(
            Authentication authentication,
            @Valid @RequestBody UpdateEmployeeProfileRequest request) {

        return employeeService.updateMyProfile(
                authentication.getName(), request
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'HR', 'MANAGER')")
    @GetMapping("/{id}")
    public Employee getEmployeeById(@PathVariable Long id) {
        return employeeService.getEmployeeById(id);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @PostMapping
    public Employee createEmployee(
            @Valid @RequestBody Employee employee) {

        return employeeService.createEmployee(employee);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'HR')")
    @PutMapping("/{id}")
    public Employee updateEmployee(
            @PathVariable Long id,
            @Valid @RequestBody Employee employee) {

        return employeeService.updateEmployee(id, employee);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteEmployee(@PathVariable Long id) {

        employeeService.deleteEmployee(id);
        return "Employee deleted successfully";
    }
}
