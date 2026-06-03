package com.bookingTickets.controller;

import com.bookingTickets.exception.EntityNotFoundException;
import com.bookingTickets.exception.InsufficientBalanceException;
import com.bookingTickets.exception.NoTicketsAvailableException;
import com.bookingTickets.service.PurchaseService;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/buy")
public class BuyTicketController extends HttpServlet {
    private final PurchaseService purchaseService = new PurchaseService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        int userId = (int) request.getSession().getAttribute("userId");

        try {
            int eventId = Integer.parseInt(request.getParameter("eventId"));
            purchaseService.buyTicket(userId, eventId);
            redirect(request, response, "success", "Квиток успішно куплено");
        } catch (NumberFormatException e) {
            redirect(request, response, "error", "Некоректний хакатон");
        } catch (NoTicketsAvailableException | InsufficientBalanceException | EntityNotFoundException e) {
            redirect(request, response, "error", e.getMessage());
        }
    }

    private void redirect(HttpServletRequest request, HttpServletResponse response, String parameter, String message)
            throws IOException {
        String encodedMessage = URLEncoder.encode(message, StandardCharsets.UTF_8);
        response.sendRedirect(request.getContextPath() + "/events?" + parameter + "=" + encodedMessage);
    }
}
