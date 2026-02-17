package edu.univ.erp.ui.common;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.maintenance.MaintenanceApi;
import edu.univ.erp.auth.SessionContext;
import edu.univ.erp.domain.UserAccount;

import javax.swing.*;
import java.awt.*;

public abstract class BaseFrame extends JFrame {

    private final MaintenanceApi maintenanceApi = new MaintenanceApi();

    private JLabel maintenanceBannerLabel;
    private JLabel userLabel;
    private JToggleButton maintenanceToggleButton;

    public BaseFrame(String title) {
        super(title);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);

        getContentPane().setLayout(new BorderLayout());
        initHeader();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        UserAccount currentUser = SessionContext.getCurrentUser();
        String userText;
        if (currentUser == null) {
            userText = "User: (not logged in)";
        } else {
            userText = "User: " + currentUser.getUsername()
                    + "  [" + currentUser.getRole() + "]";
        }

        userLabel = new JLabel(userText);
        JPanel leftPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftPanel.setOpaque(false);
        leftPanel.add(userLabel);

        boolean maintenanceOn = currentMaintenanceFlag();

        maintenanceBannerLabel = new JLabel(
                "⚙ Maintenance Mode is ON – Some features may be unavailable",
                SwingConstants.CENTER);
        maintenanceBannerLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        maintenanceBannerLabel.setForeground(Color.BLACK);
        maintenanceBannerLabel.setOpaque(true);
        maintenanceBannerLabel.setBackground(new Color(255, 204, 0));
        maintenanceBannerLabel.setBorder(
                BorderFactory.createEmptyBorder(4, 8, 4, 8));
        maintenanceBannerLabel.setVisible(maintenanceOn);

        maintenanceToggleButton = new JToggleButton("Toggle");
        maintenanceToggleButton.setSelected(maintenanceOn);
        maintenanceToggleButton.addActionListener(e -> onToggleClicked());

        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> onLogoutClicked());

        JPanel rightPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightPanel.setOpaque(false);

        JPanel maintenancePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        maintenancePanel.setOpaque(false);
        maintenancePanel.add(new JLabel("Maintenance:"));
        maintenancePanel.add(maintenanceToggleButton);

        maintenancePanel.setVisible(isCurrentUserAdmin());

        rightPanel.add(maintenancePanel);
        rightPanel.add(Box.createHorizontalStrut(10));

        JButton changePasswordButton = new JButton("Change Password");
        changePasswordButton.addActionListener(e -> {
            edu.univ.erp.ui.auth.ChangePasswordDialog dialog = new edu.univ.erp.ui.auth.ChangePasswordDialog(this);
            dialog.setVisible(true);
        });
        rightPanel.add(changePasswordButton);
        rightPanel.add(logoutButton);

        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(maintenanceBannerLabel, BorderLayout.CENTER);
        headerPanel.add(rightPanel, BorderLayout.EAST);

        getContentPane().add(headerPanel, BorderLayout.NORTH);
    }

    private void onLogoutClicked() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            SessionContext.clear();
            dispose();

            SwingUtilities.invokeLater(() -> {
                edu.univ.erp.ui.auth.LoginFrame loginFrame = new edu.univ.erp.ui.auth.LoginFrame();
                loginFrame.setVisible(true);
            });
        }
    }

    private boolean currentMaintenanceFlag() {
        try {
            ApiResponse<Boolean> resp = maintenanceApi.isMaintenanceOn();
            return resp != null && resp.isSuccess()
                    && Boolean.TRUE.equals(resp.getData());
        } catch (Exception e) {
            return false;
        }
    }

    private boolean isCurrentUserAdmin() {
        UserAccount currentUser = SessionContext.getCurrentUser();
        return currentUser != null
                && "ADMIN".equalsIgnoreCase(currentUser.getRole());
    }

    private void onToggleClicked() {
        if (!isCurrentUserAdmin()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Only Admin can change maintenance mode.",
                    "Access Denied",
                    JOptionPane.WARNING_MESSAGE);
            maintenanceToggleButton.setSelected(currentMaintenanceFlag());
            return;
        }

        boolean newState = maintenanceToggleButton.isSelected();

        try {
            maintenanceApi.setMaintenanceMode(newState);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to update maintenance mode: " + ex.getMessage(),
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }

        refreshBanner();

        JOptionPane.showMessageDialog(
                this,
                newState
                        ? "Maintenance mode is now ON. Some operations are disabled."
                        : "Maintenance mode is now OFF. Normal operations resumed.",
                "Maintenance Mode Updated",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public void refreshBanner() {
        boolean on = currentMaintenanceFlag();
        if (maintenanceBannerLabel != null) {
            maintenanceBannerLabel.setVisible(on);
        }
        if (maintenanceToggleButton != null) {
            maintenanceToggleButton.setSelected(on);
            maintenanceToggleButton.setVisible(isCurrentUserAdmin());
        }
    }

}
