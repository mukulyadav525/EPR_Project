package edu.univ.erp.auth;

import edu.univ.erp.domain.UserAccount;
import edu.univ.erp.util.DbConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthRepository {


    public UserAccount findByUsername(String username) {
        if (username == null) {
            return null;
        }

        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty()) {
            return null;
        }

        final String sql = "SELECT user_id, username, role, status " +
                "FROM users " +
                "WHERE username = ? AND status = 'ACTIVE'";

        try (Connection connection = DbConnectionPool.authDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, normalizedUsername);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    UserAccount userAccount = new UserAccount();
                    userAccount.setUserId(resultSet.getLong("user_id"));
                    userAccount.setUsername(resultSet.getString("username"));
                    userAccount.setRole(resultSet.getString("role"));
                    userAccount.setStatus(resultSet.getString("status"));
                    return userAccount;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch user by username: " + normalizedUsername, e);
        }

        return null;
    }

    public UserAccount findByUserId(long userId) {
        if (userId <= 0) {
            return null;
        }

        final String sql = "SELECT user_id, username, role, status " +
                "FROM users " +
                "WHERE user_id = ? AND status = 'ACTIVE'";

        try (Connection connection = DbConnectionPool.authDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setLong(1, userId);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    UserAccount userAccount = new UserAccount();
                    userAccount.setUserId(resultSet.getLong("user_id"));
                    userAccount.setUsername(resultSet.getString("username"));
                    userAccount.setRole(resultSet.getString("role"));
                    userAccount.setStatus(resultSet.getString("status"));
                    return userAccount;
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch user by ID: " + userId, e);
        }

        return null;
    }

    public String getPasswordHash(String username) {
        if (username == null) {
            return null;
        }

        String normalizedUsername = username.trim();
        if (normalizedUsername.isEmpty()) {
            return null;
        }

        final String sql = "SELECT password_hash " +
                "FROM users " +
                "WHERE username = ? AND status = 'ACTIVE'";

        try (Connection connection = DbConnectionPool.authDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, normalizedUsername);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("password_hash");
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch password hash for username: " + normalizedUsername, e);
        }

        return null;
    }

    public void updatePassword(long userId, String newPasswordHash) {
        if (userId <= 0 || newPasswordHash == null || newPasswordHash.isBlank()) {
            throw new IllegalArgumentException("Invalid user ID or password hash.");
        }

        final String sql = "UPDATE users SET password_hash = ? WHERE user_id = ?";

        try (Connection connection = DbConnectionPool.authDataSource().getConnection();
                PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, newPasswordHash);
            statement.setLong(2, userId);

            int affected = statement.executeUpdate();
            if (affected == 0) {
                throw new RuntimeException("User not found for password update: " + userId);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to update password for user ID: " + userId, e);
        }
    }
}
