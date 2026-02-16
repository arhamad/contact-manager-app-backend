package edu.qou.contact.manager.app.backend.auth.model.dto;

public record UserResponse(
        Long id,
        String email,
        String firstName,
        String lastName,
        String role
) {}
