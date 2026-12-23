package com.rentaltracker.service;

import com.rentaltracker.domain.User;
import com.rentaltracker.repository.UserRepository;
import com.rentaltracker.security.PasswordHasher;
import com.rentaltracker.validation.UserValidator;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AuthenticationService {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(AuthenticationService.class);

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final UserValidator userValidator;

    public AuthenticationService(
            UserRepository userRepository,
            PasswordHasher passwordHasher) {

        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.userValidator = new UserValidator();
    }

    public User register(String username, String password) {

        try {
            userValidator.validateRegistration(username, password);
                } catch (IllegalArgumentException e) {

            if (username == null || username.isBlank()) {
                LOGGER.atWarn()
                        .addKeyValue("event", "REGISTRATION_VALIDATION_FAILED")
                        .log("Registration rejected: username is empty.");
            } else {
                LOGGER.atWarn()
                        .addKeyValue("event", "REGISTRATION_VALIDATION_FAILED")
                        .addKeyValue("username", username)
                        .log("Registration rejected: password is empty.");
            }

            throw e;
        }

        if (userRepository.findByUsername(username) != null) {
            LOGGER.atWarn()
                    .addKeyValue("event", "REGISTRATION_FAILED")
                    .addKeyValue("username", username)
                    .log("Registration rejected: username already exists.");

            throw new IllegalArgumentException("Username already exists.");
        }

        String passwordHash = passwordHasher.hashPassword(password);

        User user = new User(0, username, null);

        userRepository.save(user, passwordHash);

        User registeredUser = userRepository.findByUsername(username);

        LOGGER.atInfo()
                .addKeyValue("event", "USER_REGISTERED")
                .addKeyValue("userId", registeredUser.getId())
                .addKeyValue("username", username)
                .log("User registered successfully.");

        return registeredUser;
    }

    public User login(String username, String password) {

        if (!userValidator.hasValidLoginCredentials(username, password)) {

            LOGGER.atWarn()
                    .addKeyValue("event", "LOGIN_FAILED")
                    .log("Login rejected: missing credentials.");

            return null;
        }

        User user = userRepository.findByUsername(username);

        if (user == null) {

            LOGGER.atWarn()
                    .addKeyValue("event", "LOGIN_FAILED")
                    .addKeyValue("username", username)
                    .log("Login rejected: user not found.");

            return null;
        }

        String passwordHash =
                userRepository.findPasswordHashByUsername(username);

        if (passwordHash == null
                || !passwordHasher.verifyPassword(password, passwordHash)) {

            LOGGER.atWarn()
                    .addKeyValue("event", "LOGIN_FAILED")
                    .addKeyValue("username", username)
                    .log("Login rejected: invalid credentials.");

            return null;
        }

        LOGGER.atInfo()
                .addKeyValue("event", "USER_LOGIN_SUCCESS")
                .addKeyValue("userId", user.getId())
                .addKeyValue("username", username)
                .log("User logged in successfully.");

        return user;
    }
}