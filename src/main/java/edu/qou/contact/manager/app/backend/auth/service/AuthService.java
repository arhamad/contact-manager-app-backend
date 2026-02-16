package edu.qou.contact.manager.app.backend.auth.service;

import edu.qou.contact.manager.app.backend.auth.model.dto.AuthResponse;
import edu.qou.contact.manager.app.backend.auth.model.dto.LoginRequest;
import edu.qou.contact.manager.app.backend.auth.model.dto.RegisterRequest;

public interface AuthService {
    AuthResponse login(LoginRequest request);
    AuthResponse register(RegisterRequest request);
}
