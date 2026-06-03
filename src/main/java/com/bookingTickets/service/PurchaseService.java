package com.bookingTickets.service;

import com.bookingTickets.exception.EntityNotFoundException;
import com.bookingTickets.exception.InsufficientBalanceException;
import com.bookingTickets.exception.NoTicketsAvailableException;
import com.bookingTickets.model.Event;
import com.bookingTickets.model.User;
import com.bookingTickets.repository.EventRepository;
import com.bookingTickets.repository.PurchaseRepository;
import com.bookingTickets.repository.UserRepository;

public class PurchaseService {
    private final UserRepository userRepository;
    private final EventRepository eventRepository;
    private final PurchaseRepository purchaseRepository;

    public PurchaseService() {
        this(new UserRepository(), new EventRepository(), new PurchaseRepository());
    }

    public PurchaseService(UserRepository userRepository, EventRepository eventRepository, PurchaseRepository purchaseRepository) {
        this.userRepository = userRepository;
        this.eventRepository = eventRepository;
        this.purchaseRepository = purchaseRepository;
    }

    public void buyTicket(int userId, int eventId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Користувача не знайдено"));
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new EntityNotFoundException("Хакатон не знайдено"));

        if (event.getAvailableTickets() <= 0) {
            throw new NoTicketsAvailableException("Квитків більше немає");
        }

        if (user.getBalance().compareTo(event.getPrice()) < 0) {
            throw new InsufficientBalanceException("Недостатньо коштів на балансі");
        }

        purchaseRepository.purchaseTicket(userId, eventId);
    }
}
