
package com.teamflow.controller;

import com.teamflow.auth.dto.CreateUserRequest;
import com.teamflow.auth.dto.UserResponse;
import com.teamflow.service.UserManagementService;

import jakarta.validation.Valid;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/users")
@CrossOrigin(origins = "http://localhost:5173")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

    private final UserManagementService userManagementService;

    public AdminUserController(
            UserManagementService userManagementService) {

        this.userManagementService = userManagementService;
    }


    @PostMapping
    public UserResponse createUser(
            @Valid @RequestBody CreateUserRequest request) {

        return userManagementService.createUser(request);
    }

    @PutMapping("/{userId}/employee/{employeeId}")
    public String linkEmployee(
            @PathVariable Long userId,
            @PathVariable Long employeeId) {

        userManagementService.linkEmployee(userId, employeeId);

        return "Employee linked successfully";
    }
    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userManagementService.getAllUsers();
    }
}
