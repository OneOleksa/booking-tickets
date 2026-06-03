package com.bookingTickets.controller;

import com.bookingTickets.exception.EntityNotFoundException;
import com.bookingTickets.model.Event;
import com.bookingTickets.model.User;
import com.bookingTickets.repository.UserRepository;
import com.bookingTickets.service.EventService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/events")
public class EventsController extends HttpServlet {
    private static final String EVENTS_VIEW = "/WEB-INF/views/events.jsp";

    private final EventService eventService = new EventService();
    private final UserRepository userRepository = new UserRepository();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        int userId = (int) request.getSession().getAttribute("userId");
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("Користувача не знайдено"));
        List<Event> events = eventService.findAll();

        response.setContentType("text/html; charset=UTF-8");
        request.setAttribute("user", user);
        request.setAttribute("events", events);
        request.setAttribute("availableEventsCount", eventService.countAvailable(events));
        request.setAttribute("successMessage", request.getParameter("success"));
        request.setAttribute("errorMessage", request.getParameter("error"));
        request.getRequestDispatcher(EVENTS_VIEW).forward(request, response);
    }
}
