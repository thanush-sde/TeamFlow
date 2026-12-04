package com.teamflow.auth.dto;

public record AuthResponse(
        String token,
        String type,
        String email,
        String role
) {}