package edu.univ.erp.data;

import edu.univ.erp.util.DbConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDateTime;

public class SettingsRepository {

    private void upsertSetting(String key, String value) {
        final String updateSql =
                "UPDATE settings SET setting_value = ? WHERE setting_key = ?";
        final String insertSql =
                "INSERT INTO settings (setting_key, setting_value) VALUES (?, ?)";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection()) {

            try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
                updateStmt.setString(1, value);
                updateStmt.setString(2, key);
                int rowsUpdated = updateStmt.executeUpdate();

                if (rowsUpdated == 0) {
                    try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {
                        insertStmt.setString(1, key);
                        insertStmt.setString(2, value);
                        insertStmt.executeUpdate();
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to upsert setting for key: " + key, e);
        }
    }

    public boolean isMaintenanceOn() {
        final String sql =
                "SELECT setting_value FROM settings WHERE setting_key = 'maintenance'";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String value = rs.getString("setting_value");
                return "ON".equalsIgnoreCase(value);
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to check maintenance mode", e);
        }

        return false;
    }

    public void setMaintenance(boolean on) {
        upsertSetting("maintenance", on ? "ON" : "OFF");
    }

    public void setRegistrationDeadline(LocalDateTime deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Registration deadline cannot be null.");
        }
        upsertSetting("REGISTRATION_DEADLINE", deadline.toString());
    }

    public LocalDateTime getRegistrationDeadline() {
        final String sql =
                "SELECT setting_value FROM settings WHERE setting_key = 'REGISTRATION_DEADLINE'";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String value = rs.getString("setting_value");
                if (value != null && !value.isBlank()) {
                    return LocalDateTime.parse(value);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch registration deadline", e);
        }

        return null;
    }

    public void setDropDeadline(LocalDateTime deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Drop deadline cannot be null.");
        }
        upsertSetting("DROP_DEADLINE", deadline.toString());
    }

    public LocalDateTime getDropDeadline() {
        final String sql =
                "SELECT setting_value FROM settings WHERE setting_key = 'DROP_DEADLINE'";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                String value = rs.getString("setting_value");
                if (value != null && !value.isBlank()) {
                    return LocalDateTime.parse(value);
                }
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch drop deadline", e);
        }

        return null;
    }

    public void setMaintenanceBanner(String banner) {
        upsertSetting("MAINTENANCE_BANNER", banner != null ? banner : "");
    }

    public String getMaintenanceBanner() {
        final String sql =
                "SELECT setting_value FROM settings WHERE setting_key = 'MAINTENANCE_BANNER'";

        try (Connection connection = DbConnectionPool.erpDataSource().getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            if (rs.next()) {
                return rs.getString("setting_value");
            }

        } catch (Exception e) {
            throw new RuntimeException("Failed to fetch maintenance banner", e);
        }

        return "";
    }
}
