package edu.qou.contact.manager.app.backend.auth.service.impl;

import edu.qou.contact.manager.app.backend.auth.model.dto.AuthResponse;
import edu.qou.contact.manager.app.backend.auth.model.dto.LoginRequest;
import edu.qou.contact.manager.app.backend.auth.model.dto.RegisterRequest;
import edu.qou.contact.manager.app.backend.auth.model.entity.User;
import edu.qou.contact.manager.app.backend.auth.model.mapper.UserMapper;
import edu.qou.contact.manager.app.backend.auth.repository.UserRepository;
import edu.qou.contact.manager.app.backend.auth.service.AuthService;
import edu.qou.contact.manager.app.backend.common.exception.DuplicateResourceException;
import edu.qou.contact.manager.app.backend.auth.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserMapper userMapper;

    @Override
    public AuthResponse login(LoginRequest request) {
        var authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = (User) authentication.getPrincipal();
        String token = jwtService.generateToken(user);
        return new AuthResponse(token, userMapper.toUserResponse(user));
    }

    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new DuplicateResourceException("An account with this email already exists.");
        }

        User user = User.builder()
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .firstName(request.firstName())
                .lastName(request.lastName())
                .role("USER")
                .build();

        user = userRepository.save(user);

        String token = jwtService.generateToken(user);
        return new AuthResponse(token, userMapper.toUserResponse(user));
    }
}
