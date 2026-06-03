package com.bookingTickets.service;

import com.bookingTickets.exception.UsernameAlreadyExistsException;
import com.bookingTickets.exception.ValidationException;
import com.bookingTickets.model.User;
import com.bookingTickets.repository.UserRepository;

import java.math.BigDecimal;

public class RegistrationService {
    private static final BigDecimal START_BALANCE = new BigDecimal("100.00");

    private final UserRepository userRepository;

    public RegistrationService() {
        this(new UserRepository());
    }

    public RegistrationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User register(String username) {
        String normalizedUsername = normalize(username);

        if (userRepository.findByUsername(normalizedUsername).isPresent()) {
            throw new UsernameAlreadyExistsException("Такий username вже існує");
        }

        return userRepository.create(normalizedUsername, START_BALANCE);
    }

    private String normalize(String username) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Введіть username");
        }

        String normalizedUsername = username.trim();
        if (normalizedUsername.length() < 3) {
            throw new ValidationException("Username має містити мінімум 3 символи");
        }

        if (normalizedUsername.length() > 50) {
            throw new ValidationException("Username має містити максимум 50 символів");
        }

        return normalizedUsername;
    }
}
