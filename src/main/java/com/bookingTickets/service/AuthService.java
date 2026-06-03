package com.bookingTickets.service;

import com.bookingTickets.exception.EntityNotFoundException;
import com.bookingTickets.model.User;
import com.bookingTickets.repository.UserRepository;

public class AuthService {
    private final UserRepository userRepository;

    public AuthService() {
        this(new UserRepository());
    }

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User login(String username) {
        if (username == null || username.isBlank()) {
            throw new EntityNotFoundException("Введіть username");
        }

        return userRepository.findByUsername(username.trim())
                .orElseThrow(() -> new EntityNotFoundException("Користувача не знайдено"));
    }
}
