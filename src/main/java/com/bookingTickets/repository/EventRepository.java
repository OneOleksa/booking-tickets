package com.bookingTickets.repository;

import com.bookingTickets.config.DatabaseConfig;
import com.bookingTickets.exception.DataAccessException;
import com.bookingTickets.model.Event;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EventRepository {
    public List<Event> findAll() {
        String sql = "SELECT id, title, price, available_tickets FROM events ORDER BY id";
        List<Event> events = new ArrayList<>();

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                events.add(mapEvent(resultSet));
            }

            return events;
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося отримати список хакатонів", e);
        }
    }

    public Optional<Event> findById(int id) {
        String sql = "SELECT id, title, price, available_tickets FROM events WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapEvent(resultSet));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося знайти хакатон", e);
        }
    }

    private Event mapEvent(ResultSet resultSet) throws SQLException {
        return Event.builder()
                .id(resultSet.getInt("id"))
                .title(resultSet.getString("title"))
                .price(resultSet.getBigDecimal("price"))
                .availableTickets(resultSet.getInt("available_tickets"))
                .build();
    }
}
