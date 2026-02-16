package edu.qou.contact.manager.app.backend.auth.service;

import edu.qou.contact.manager.app.backend.auth.model.entity.User;
import org.springframework.security.core.userdetails.UserDetails;

public interface JwtService {
    String generateToken(User user);
    String extractEmail(String token);
    boolean isTokenValid(String token, UserDetails userDetails);
}
