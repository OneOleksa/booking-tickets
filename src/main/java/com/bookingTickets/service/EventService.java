package com.bookingTickets.service;

import com.bookingTickets.model.Event;
import com.bookingTickets.repository.EventRepository;

import java.util.List;

public class EventService {
    private final EventRepository eventRepository;

    public EventService() {
        this(new EventRepository());
    }

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> findAll() {
        return eventRepository.findAll();
    }

    public long countAvailable(List<Event> events) {
        return events.stream()
                .filter(event -> event.getAvailableTickets() > 0)
                .count();
    }
}
