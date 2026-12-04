package com.teamflow.auth.dto;

public record LoginRequest(
        String email,
        String password
) {}