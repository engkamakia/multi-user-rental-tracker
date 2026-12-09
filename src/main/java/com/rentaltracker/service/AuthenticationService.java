package com.rentaltracker.service;

import com.rentaltracker.domain.User;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.security.PasswordHasher;

public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public AuthenticationService(
            UserRepository userRepository,
            PasswordHasher passwordHasher) {

        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    public User register(String username, String password) {

        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("Username cannot be empty.");
        }

        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }

        if (userRepository.findByUsername(username) != null) {
            throw new IllegalArgumentException("Username already exists.");
        }

        String passwordHash = passwordHasher.hashPassword(password);

        User user = new User(0, username, null);

        userRepository.save(user, passwordHash);

        return userRepository.findByUsername(username);
    }

    public User login(String username, String password) {

        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return null;
        }

        User user = userRepository.findByUsername(username);

        if (user == null) {
            return null;
        }

        String passwordHash = userRepository.findPasswordHashByUsername(username);

        if (passwordHash == null
                || !passwordHasher.verifyPassword(password, passwordHash)) {
            return null;
        }

        return user;
    }
}