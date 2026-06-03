package com.bookingTickets.service;

import com.bookingTickets.exception.EntityNotFoundException;
import com.bookingTickets.exception.InsufficientBalanceException;
import com.bookingTickets.exception.NoTicketsAvailableException;
import com.bookingTickets.model.Event;
import com.bookingTickets.model.User;
import com.bookingTickets.repository.EventRepository;
import com.bookingTickets.repository.PurchaseRepository;
import com.bookingTickets.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PurchaseServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private EventRepository eventRepository;

    @Mock
    private PurchaseRepository purchaseRepository;

    private PurchaseService purchaseService;

    @BeforeEach
    void setUp() {
        purchaseService = new PurchaseService(userRepository, eventRepository, purchaseRepository);
    }

    @Test
    void buyTicketWhenBalanceAndTicketsEnoughCallsRepository() {
        when(userRepository.findById(1)).thenReturn(Optional.of(userWithBalance("100.00")));
        when(eventRepository.findById(10)).thenReturn(Optional.of(eventWithPriceAndTickets("30.00", 2)));

        assertDoesNotThrow(() -> purchaseService.buyTicket(1, 10));

        verify(purchaseRepository).purchaseTicket(1, 10);
    }

    @Test
    void buyTicketWhenNoTicketsThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.of(userWithBalance("100.00")));
        when(eventRepository.findById(10)).thenReturn(Optional.of(eventWithPriceAndTickets("30.00", 0)));

        assertThrows(NoTicketsAvailableException.class, () -> purchaseService.buyTicket(1, 10));

        verify(purchaseRepository, never()).purchaseTicket(1, 10);
    }

    @Test
    void buyTicketWhenBalanceIsNotEnoughThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.of(userWithBalance("10.00")));
        when(eventRepository.findById(10)).thenReturn(Optional.of(eventWithPriceAndTickets("30.00", 2)));

        assertThrows(InsufficientBalanceException.class, () -> purchaseService.buyTicket(1, 10));

        verify(purchaseRepository, never()).purchaseTicket(1, 10);
    }

    @Test
    void buyTicketWhenUserDoesNotExistThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> purchaseService.buyTicket(1, 10));

        verify(purchaseRepository, never()).purchaseTicket(1, 10);
    }

    @Test
    void buyTicketWhenEventDoesNotExistThrowsException() {
        when(userRepository.findById(1)).thenReturn(Optional.of(userWithBalance("100.00")));
        when(eventRepository.findById(10)).thenReturn(Optional.empty());

        assertThrows(EntityNotFoundException.class, () -> purchaseService.buyTicket(1, 10));

        verify(purchaseRepository, never()).purchaseTicket(1, 10);
    }

    private User userWithBalance(String balance) {
        return User.builder()
                .id(1)
                .username("student1")
                .balance(new BigDecimal(balance))
                .build();
    }

    private Event eventWithPriceAndTickets(String price, int availableTickets) {
        return Event.builder()
                .id(10)
                .title("Java Hackathon")
                .price(new BigDecimal(price))
                .availableTickets(availableTickets)
                .build();
    }
}
