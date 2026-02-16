package edu.qou.contact.manager.app.backend.auth.model.dto;

public record AuthResponse(
        String token,
        UserResponse user
) {}
