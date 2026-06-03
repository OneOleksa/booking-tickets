package com.bookingTickets.service;

import com.bookingTickets.exception.UsernameAlreadyExistsException;
import com.bookingTickets.exception.ValidationException;
import com.bookingTickets.model.User;
import com.bookingTickets.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.eq;

@ExtendWith(MockitoExtension.class)
class RegistrationServiceTest {
    @Mock
    private UserRepository userRepository;

    private RegistrationService registrationService;

    @BeforeEach
    void setUp() {
        registrationService = new RegistrationService(userRepository);
    }

    @Test
    void registerWhenUsernameIsNewCreatesUserWithStartBalance() {
        User createdUser = User.builder()
                .id(4)
                .username("student4")
                .balance(new BigDecimal("100.00"))
                .build();
        when(userRepository.findByUsername("student4")).thenReturn(Optional.empty());
        when(userRepository.create("student4", new BigDecimal("100.00"))).thenReturn(createdUser);

        User actualUser = registrationService.register(" student4 ");

        assertSame(createdUser, actualUser);
        ArgumentCaptor<BigDecimal> balanceCaptor = ArgumentCaptor.forClass(BigDecimal.class);
        verify(userRepository).create(eq("student4"), balanceCaptor.capture());
        assertEquals(new BigDecimal("100.00"), balanceCaptor.getValue());
    }

    @Test
    void registerWhenUsernameAlreadyExistsThrowsException() {
        when(userRepository.findByUsername("student1")).thenReturn(Optional.of(User.builder().build()));

        assertThrows(UsernameAlreadyExistsException.class, () -> registrationService.register("student1"));

        verify(userRepository, never()).create("student1", new BigDecimal("100.00"));
    }

    @Test
    void registerWhenUsernameIsBlankThrowsException() {
        assertThrows(ValidationException.class, () -> registrationService.register(" "));

        verify(userRepository, never()).findByUsername("");
    }

    @Test
    void registerWhenUsernameIsTooShortThrowsException() {
        assertThrows(ValidationException.class, () -> registrationService.register("ab"));

        verify(userRepository, never()).findByUsername("ab");
    }
}
