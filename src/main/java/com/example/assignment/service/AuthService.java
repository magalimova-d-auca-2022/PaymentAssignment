package com.example.assignment.service;

import com.example.assignment.entity.Session;
import com.example.assignment.entity.User;
import com.example.assignment.repository.SessionRepository;
import com.example.assignment.repository.UserRepository;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final long BLOCK_TIME_MILLIS = 5 * 60 * 1000;

    private final UserRepository userRepository;
    private final SessionRepository sessionRepository;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public AuthService(UserRepository userRepository,
                       SessionRepository sessionRepository) {
        this.userRepository = userRepository;
        this.sessionRepository = sessionRepository;
    }

    public String login(String username, String password) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid username or password"));

        if (isBlocked(user)) {
            throw new IllegalArgumentException("Too many failed attempts. Try again later");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            handleFailedLogin(user);
            throw new IllegalArgumentException("Invalid username or password");
        }

        user.setFailedLoginAttempts(0);
        user.setBlockedUntil(null);
        userRepository.save(user);

        String token = UUID.randomUUID().toString();

        Session session = new Session(token, user);
        sessionRepository.save(session);

        return token;
    }

    public void logout(String token) {
        Session session = sessionRepository.findByTokenAndValidTrue(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid token"));

        session.setValid(false);
        sessionRepository.save(session);
    }

    public User getUserByToken(String token) {
        Session session = sessionRepository.findByTokenAndValidTrue(token)
                .orElseThrow(() ->
                        new IllegalArgumentException("Invalid token"));

        return session.getUser();
    }

    private boolean isBlocked(User user) {
        if (user.getBlockedUntil() == null) {
            return false;
        }

        if (System.currentTimeMillis() >= user.getBlockedUntil()) {
            user.setBlockedUntil(null);
            user.setFailedLoginAttempts(0);
            userRepository.save(user);
            return false;
        }

        return true;
    }

    private void handleFailedLogin(User user) {
        int attempts = user.getFailedLoginAttempts() + 1;
        user.setFailedLoginAttempts(attempts);

        if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setBlockedUntil(
                    System.currentTimeMillis() + BLOCK_TIME_MILLIS
            );
        }

        userRepository.save(user);
    }
}