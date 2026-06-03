package com.bookingTickets.repository;

import com.bookingTickets.config.DatabaseConfig;
import com.bookingTickets.exception.DataAccessException;
import com.bookingTickets.exception.EntityNotFoundException;
import com.bookingTickets.exception.InsufficientBalanceException;
import com.bookingTickets.exception.NoTicketsAvailableException;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PurchaseRepository {
    public void purchaseTicket(int userId, int eventId) {
        Connection connection = null;

        try {
            connection = DatabaseConfig.getConnection();
            connection.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            connection.setAutoCommit(false);

            BigDecimal price = findEventPrice(connection, eventId);
            decreaseUserBalance(connection, userId, price);
            decreaseAvailableTickets(connection, eventId);
            insertTicket(connection, userId, eventId);

            connection.commit();
        } catch (SQLException e) {
            rollback(connection);
            throw new DataAccessException("Помилка під час купівлі квитка", e);
        } catch (RuntimeException e) {
            rollback(connection);
            throw e;
        } finally {
            close(connection);
        }
    }

    private BigDecimal findEventPrice(Connection connection, int eventId) throws SQLException {
        String sql = "SELECT price FROM events WHERE id = ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getBigDecimal("price");
                }
            }
        }

        throw new EntityNotFoundException("Хакатон не знайдено");
    }

    private void decreaseUserBalance(Connection connection, int userId, BigDecimal price) throws SQLException {
        String sql = "UPDATE users SET balance = balance - ? WHERE id = ? AND balance >= ?";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setBigDecimal(1, price);
            statement.setInt(2, userId);
            statement.setBigDecimal(3, price);

            int updatedRows = statement.executeUpdate();
            if (updatedRows != 1) {
                throw new InsufficientBalanceException("Недостатньо коштів на балансі");
            }
        }
    }

    private void decreaseAvailableTickets(Connection connection, int eventId) throws SQLException {
        String sql = "UPDATE events SET available_tickets = available_tickets - 1 WHERE id = ? AND available_tickets > 0";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, eventId);

            int updatedRows = statement.executeUpdate();
            if (updatedRows != 1) {
                throw new NoTicketsAvailableException("Квитків більше немає");
            }
        }
    }

    private void insertTicket(Connection connection, int userId, int eventId) throws SQLException {
        String sql = "INSERT INTO tickets (user_id, event_id) VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);
            statement.setInt(2, eventId);
            statement.executeUpdate();
        }
    }

    private void rollback(Connection connection) {
        if (connection == null) {
            return;
        }

        try {
            connection.rollback();
        } catch (SQLException ignored) {
        }
    }

    private void close(Connection connection) {
        if (connection == null) {
            return;
        }

        try {
            connection.setAutoCommit(true);
            connection.close();
        } catch (SQLException ignored) {
        }
    }
}
