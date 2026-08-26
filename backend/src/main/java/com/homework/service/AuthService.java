package com.homework.service;

import com.homework.dto.*;
import com.homework.entity.User;
import com.homework.exception.UserNotFoundException;
import com.homework.repository.UserRepository;
import com.homework.util.JwtUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public LoginResponse login(LoginRequest request) {
        log.info("Login attempt for user: {}", request.getUsername());

        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> {
                    log.warn("Login failed: user not found - {}", request.getUsername());
                    return new UserNotFoundException("用户名或密码错误");
                });

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            log.warn("Login failed: invalid password for user - {}", request.getUsername());
            throw new UserNotFoundException("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user.getUsername(), user.getRole(), user.getId());
        log.info("User {} logged in successfully with role {}", user.getUsername(), user.getRole());

        return new LoginResponse(token, user.getRole(), user.getUsername(), user.getName());
    }
}
