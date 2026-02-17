package edu.univ.erp.auth;

import edu.univ.erp.domain.UserAccount;
import edu.univ.erp.util.DbConnectionPool;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class AuthService {

    private final AuthRepository authRepository = new AuthRepository();

    private static final String DUMMY_HASH = "$2a$10$f.B3.jLqK/eY9w/k.1.pP.e1Nf7m9tT5d8A9.G8R.B1.Wz4/I32K.";

    public UserAccount login(String username, String password) {
        if (isBlank(username) || isBlank(password)) {
            return null;
        }

        String normalizedUsername = normalizeUsername(username);
        String rawPassword = password;

        String storedPasswordHash = authRepository.getPasswordHash(normalizedUsername);

        if (storedPasswordHash == null) {
            BCrypt.checkpw(rawPassword, DUMMY_HASH);
            return null;
        }

        boolean passwordMatches = BCrypt.checkpw(rawPassword, storedPasswordHash);
        if (!passwordMatches) {
            return null;
        }

        UserAccount userAccount = authRepository.findByUsername(normalizedUsername);
        if (userAccount != null) {
            SessionContext.setCurrentUser(userAccount);
        }

        return userAccount;
    }

    public void logout() {
        SessionContext.clear();
    }

    public String hashPassword(String rawPassword) {
        if (isBlank(rawPassword)) {
            throw new IllegalArgumentException("Password cannot be empty.");
        }
        return BCrypt.hashpw(rawPassword, BCrypt.gensalt());
    }

    public UserAccount createUser(String username, String role, String rawPassword) {
        if (isBlank(username) || isBlank(role) || isBlank(rawPassword)) {
            throw new IllegalArgumentException("Username, role and password are required.");
        }

        String normalizedUsername = normalizeUsername(username);
        String normalizedRole = role.trim().toUpperCase();

        if (!isValidRole(normalizedRole)) {
            throw new IllegalArgumentException("Invalid role: " + role);
        }

        String passwordHash = hashPassword(rawPassword);

        final String sql = "INSERT INTO users (username, password_hash, role, status) " +
                "VALUES (?, ?, ?, 'ACTIVE')";

        try (Connection conn = DbConnectionPool.authDataSource().getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, normalizedUsername);
            ps.setString(2, passwordHash);
            ps.setString(3, normalizedRole);

            int inserted = ps.executeUpdate();
            if (inserted == 0) {
                return null;
            }

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    long userId = keys.getLong(1);
                    return new UserAccount(userId, normalizedUsername, normalizedRole, "ACTIVE");
                }
            }

            return null;

        } catch (SQLException e) {
            System.err.println("Failed to create user " + normalizedUsername + ": " + e.getMessage());
            return null;
        }
    }

    public String changePassword(long userId, String oldPassword, String newPassword) {
        if (userId <= 0) {
            return "Invalid user ID.";
        }
        if (isBlank(oldPassword) || isBlank(newPassword)) {
            return "Old and new passwords are required.";
        }
        if (oldPassword.equals(newPassword)) {
            return "New password cannot be the same as the old password.";
        }

        UserAccount user = authRepository.findByUserId(userId);
        if (user == null) {
            return "User not found.";
        }

        String storedHash = authRepository.getPasswordHash(user.getUsername());
        if (storedHash == null) {
            return "User not active or password not found.";
        }

        if (!BCrypt.checkpw(oldPassword, storedHash)) {
            return "Incorrect old password.";
        }

        String newHash = hashPassword(newPassword);

        try {
            authRepository.updatePassword(userId, newHash);
            return null;
        } catch (Exception e) {
            return "Failed to update password: " + e.getMessage();
        }
    }

    private boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private String normalizeUsername(String username) {
        return username.trim().toLowerCase();
    }

    private boolean isValidRole(String role) {
        return "ADMIN".equals(role)
                || "STUDENT".equals(role)
                || "INSTRUCTOR".equals(role);
    }
}
