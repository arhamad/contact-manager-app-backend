package edu.qou.contact.manager.app.backend.contact.model.dto;

import java.time.Instant;

public record ContactResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phone,
        String notes,
        Instant createdAt,
        Instant updatedAt
) {}
