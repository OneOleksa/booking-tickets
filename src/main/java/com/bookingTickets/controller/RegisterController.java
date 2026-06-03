package com.bookingTickets.controller;

import com.bookingTickets.exception.UsernameAlreadyExistsException;
import com.bookingTickets.exception.ValidationException;
import com.bookingTickets.model.User;
import com.bookingTickets.service.RegistrationService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/register")
public class RegisterController extends HttpServlet {
    private static final String REGISTER_VIEW = "/WEB-INF/views/register.jsp";

    private final RegistrationService registrationService = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            response.sendRedirect(request.getContextPath() + "/events");
            return;
        }

        render(request, response, null);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String username = request.getParameter("username");

        try {
            User user = registrationService.register(username);
            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("username", user.getUsername());
            response.sendRedirect(request.getContextPath() + "/events");
        } catch (ValidationException | UsernameAlreadyExistsException e) {
            render(request, response, e.getMessage());
        }
    }

    private void render(HttpServletRequest request, HttpServletResponse response, String errorMessage)
            throws ServletException, IOException {
        response.setContentType("text/html; charset=UTF-8");
        request.setAttribute("errorMessage", errorMessage);
        request.getRequestDispatcher(REGISTER_VIEW).forward(request, response);
    }
}
