package com.bookingTickets.repository;

import com.bookingTickets.config.DatabaseConfig;
import com.bookingTickets.exception.DataAccessException;
import com.bookingTickets.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TicketRepository {
    public List<Ticket> findByUserId(int userId) {
        String sql = "SELECT id, user_id, event_id, purchase_date FROM tickets WHERE user_id = ? ORDER BY purchase_date DESC";
        List<Ticket> tickets = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tickets.add(mapTicket(resultSet));
                }
            }

            return tickets;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати квитки користувача", e);
        }
    }

    private Ticket mapTicket(ResultSet resultSet) throws SQLException {
        return Ticket.builder()
                .id(resultSet.getInt("id"))
                .userId(resultSet.getInt("user_id"))
                .eventId(resultSet.getInt("event_id"))
                .purchaseDate(resultSet.getTimestamp("purchase_date").toLocalDateTime())
                .build();
    }
}
