package com.bookingTickets.repository;

import com.bookingTickets.config.DatabaseConfig;
import com.bookingTickets.exception.DataAccessException;
import com.bookingTickets.exception.UsernameAlreadyExistsException;
import com.bookingTickets.model.User;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UserRepository {
    private static final String UNIQUE_VIOLATION_STATE = "23505";

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, balance FROM users WHERE username = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося знайти користувача за username", e);
        }
    }

    public Optional<User> findById(int id) {
        String sql = "SELECT id, username, balance FROM users WHERE id = ?";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }

            return Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Не вдалося знайти користувача за id", e);
        }
    }

    public User create(String username, BigDecimal balance) {
        String sql = "INSERT INTO users (username, balance) VALUES (?, ?) RETURNING id, username, balance";

        try (Connection connection = DatabaseConfig.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setBigDecimal(2, balance);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return mapUser(resultSet);
                }
            }

            throw new DataAccessException("Не вдалося створити користувача", null);
        } catch (SQLException e) {
            if (UNIQUE_VIOLATION_STATE.equals(e.getSQLState())) {
                throw new UsernameAlreadyExistsException("Такий username вже існує");
            }

            throw new DataAccessException("Не вдалося створити користувача", e);
        }
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return User.builder()
                .id(resultSet.getInt("id"))
                .username(resultSet.getString("username"))
                .balance(resultSet.getBigDecimal("balance"))
                .build();
    }
}
