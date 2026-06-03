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
    <title>Реєстрація</title>
</head>
<body>
    <h1>Реєстрація студента</h1>

    <% if (errorMessage != null && !errorMessage.isBlank()) { %>
        <p style="color:red;"><%= HtmlUtil.escape(errorMessage) %></p>
    <% } %>

    <form method="post" action="<%= contextPath %>/register">
        <label>
            Username:
            <input type="text" name="username" minlength="3" maxlength="50" required>
        </label>
        <button type="submit">Зареєструватися</button>
    </form>

    <p><a href="<%= contextPath %>/login">Уже є акаунт? Увійти</a></p>
</body>
</html>
