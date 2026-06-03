<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.bookingTickets.util.HtmlUtil" %>
<%
    String errorMessage = (String) request.getAttribute("errorMessage");
    String contextPath = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Вхід</title>
</head>
<body>
    <h1>Система бронювання квитків</h1>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <p style="color:red;"><%= HtmlUtil.escape(errorMessage) %></p>
    <% } %>

    <form method="post" action="<%= contextPath %>/login">
        <label>
            Username:
            <input type="text" name="username" required>
        </label>
        <button type="submit">Увійти</button>
    </form>

    <p><a href="<%= contextPath %>/register">Немає акаунта? Зареєструватися</a></p>
</body>
</html>
