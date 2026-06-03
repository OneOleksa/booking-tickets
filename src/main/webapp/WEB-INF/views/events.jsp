<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.bookingTickets.model.Event" %>
<%@ page import="com.bookingTickets.model.User" %>
<%@ page import="com.bookingTickets.util.HtmlUtil" %>
<%
    User user = (User) request.getAttribute("user");
    List<Event> events = (List<Event>) request.getAttribute("events");
    Long availableEventsCount = (Long) request.getAttribute("availableEventsCount");
    String successMessage = (String) request.getAttribute("successMessage");
    String errorMessage = (String) request.getAttribute("errorMessage");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Хакатони</title>
</head>
<body>
    <h1>Хакатони університету</h1>
    <p>Користувач: <%= HtmlUtil.escape(user.getUsername()) %></p>
    <p>Баланс: <%= HtmlUtil.money(user.getBalance()) %></p>
    <p>Хакатонів з доступними квитками: <%= availableEventsCount %></p>

    <% if (successMessage != null && !successMessage.isBlank()) { %>
        <p style="color:green;"><%= HtmlUtil.escape(successMessage) %></p>
    <% } %>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <p style="color:red;"><%= HtmlUtil.escape(errorMessage) %></p>
    <% } %>

    <table border="1" cellpadding="8" cellspacing="0">
        <tr>
            <th>Назва</th>
            <th>Ціна</th>
            <th>Доступні квитки</th>
            <th>Дія</th>
        </tr>

        <% for (Event event : events) { %>
            <tr>
                <td><%= HtmlUtil.escape(event.getTitle()) %></td>
                <td><%= HtmlUtil.money(event.getPrice()) %></td>
                <td><%= event.getAvailableTickets() %></td>
                <td>
                    <% if (event.getAvailableTickets() > 0) { %>
                        <form method="post" action="<%= contextPath %>/buy">
                            <input type="hidden" name="eventId" value="<%= event.getId() %>">
                            <button type="submit">Купити</button>
                        </form>
                    <% } else { %>
                        Немає квитків
                    <% } %>
                </td>
            </tr>
        <% } %>
    </table>

    <br>
    <form method="post" action="<%= contextPath %>/logout">
        <button type="submit">Вийти</button>
    </form>
</body>
</html>
