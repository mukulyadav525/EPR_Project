package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.AdminApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.ui.common.BaseFrame;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class AdminMaintenancePanel extends JPanel {

    private final AdminApi adminApi = new AdminApi();

    private final JCheckBox maintenanceCheck;
    private final JTextArea bannerArea;
    private final JLabel statusLabel;
    private final JButton applyButton;
    private final JButton refreshButton;

    public AdminMaintenancePanel() {
        setLayout(new BorderLayout(10, 10));

        JPanel topPanel = new JPanel(new BorderLayout(8, 8));
        maintenanceCheck = new JCheckBox("Maintenance Mode (ON/OFF)");
        statusLabel = new JLabel("Loading maintenance status...");
        statusLabel.setForeground(Color.DARK_GRAY);

        topPanel.add(maintenanceCheck, BorderLayout.WEST);
        topPanel.add(statusLabel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        JPanel bannerPanel = new JPanel(new BorderLayout(5, 5));
        bannerPanel.setBorder(BorderFactory.createTitledBorder("Maintenance Banner Message"));

        bannerArea = new JTextArea(5, 40);
        bannerArea.setLineWrap(true);
        bannerArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(bannerArea);

        bannerPanel.add(new JLabel("Message shown when maintenance is ON:"), BorderLayout.NORTH);
        bannerPanel.add(scrollPane, BorderLayout.CENTER);

        add(bannerPanel, BorderLayout.CENTER);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        refreshButton = new JButton("Refresh");
        applyButton = new JButton("Apply");

        buttonsPanel.add(refreshButton);
        buttonsPanel.add(applyButton);

        add(buttonsPanel, BorderLayout.SOUTH);

        applyButton.addActionListener(e -> onApply());
        refreshButton.addActionListener(e -> loadState());

        loadState();
    }

    private void setUiEnabled(boolean enabled) {
        maintenanceCheck.setEnabled(enabled);
        bannerArea.setEnabled(enabled);
        applyButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
    }

    private void onApply() {
        final boolean maintenanceOn = maintenanceCheck.isSelected();
        final String banner;

        String inputBanner = bannerArea.getText().trim();
        if (maintenanceOn && inputBanner.isEmpty()) {
            banner = "The system is currently under maintenance. Please try again later.";
        } else {
            banner = inputBanner;
        }

        setUiEnabled(false);
        statusLabel.setText(maintenanceOn ? "Enabling maintenance..." : "Disabling maintenance...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() {
                return adminApi.setMaintenanceMode(maintenanceOn, banner);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();

                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(
                                AdminMaintenancePanel.this,
                                maintenanceOn
                                        ? "Maintenance mode enabled with updated banner."
                                        : "Maintenance mode disabled.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        loadState();

                        Window window = SwingUtilities.getWindowAncestor(AdminMaintenancePanel.this);
                        if (window instanceof BaseFrame baseFrame) {
                            baseFrame.refreshBanner(); // now public
                        }

                    } else {
                        JOptionPane.showMessageDialog(
                                AdminMaintenancePanel.this,
                                resp.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        loadState();
                    }

                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            AdminMaintenancePanel.this,
                            "Failed to apply settings: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    setUiEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void loadState() {
        setUiEnabled(false);
        statusLabel.setText("Loading maintenance state...");

        SwingWorker<ApiResponse<AdminApi.MaintenanceStatus>, Void> worker =
                new SwingWorker<>() {
                    @Override
                    protected ApiResponse<AdminApi.MaintenanceStatus> doInBackground() {
                        return adminApi.getMaintenanceStatus();
                    }

                    @Override
                    protected void done() {
                        try {
                            ApiResponse<AdminApi.MaintenanceStatus> resp = get();

                            if (!resp.isSuccess() || resp.getData() == null) {
                                JOptionPane.showMessageDialog(
                                        AdminMaintenancePanel.this,
                                        "Failed to load maintenance status: " + resp.getMessage(),
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE
                                );
                                statusLabel.setText("Load error.");
                                return;
                            }

                            AdminApi.MaintenanceStatus status = resp.getData();

                            maintenanceCheck.setSelected(status.on);
                            bannerArea.setText(status.banner != null ? status.banner : "");
                            updateStatusLabel(status.on);

                        } catch (InterruptedException | ExecutionException e) {
                            JOptionPane.showMessageDialog(
                                    AdminMaintenancePanel.this,
                                    "Failed to load settings: " + e.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                            statusLabel.setText("System error during load.");
                        } finally {
                            setUiEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void updateStatusLabel(boolean on) {
        if (on) {
            statusLabel.setText("Status: MAINTENANCE MODE ON");
            statusLabel.setForeground(new Color(178, 34, 34));
        } else {
            statusLabel.setText("Status: Maintenance mode OFF");
            statusLabel.setForeground(new Color(0, 128, 0));
        }
    }
}
