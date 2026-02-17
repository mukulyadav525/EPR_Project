package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.AdminApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.InstructorAssignmentOption;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException; // Added for SwingWorker

public class AdminAssignInstructorPanel extends JPanel {

    private final AdminApi adminApi = new AdminApi();

    private final JTextField sectionIdField;
    private final JTextField instructorIdField;
    private final JComboBox<InstructorAssignmentOption> instructorCombo;
    private final JButton assignButton;
    private final JButton clearButton;
    private final JButton refreshInstructorsButton;
    private final JLabel statusLabel;

    public AdminAssignInstructorPanel() {
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        sectionIdField = new JTextField(10);
        instructorIdField = new JTextField(10);
        instructorCombo = new JComboBox<>();
        instructorCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof InstructorAssignmentOption option) {
                    setText(option.toString());
                }
                return this;
            }
        });
        instructorCombo.addActionListener(e -> syncInstructorIdField());

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Section ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(sectionIdField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Instructor ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(instructorIdField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Pick Instructor:"), gbc);
        gbc.gridx = 1;
        formPanel.add(instructorCombo, gbc);

        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        assignButton = new JButton("Assign Instructor");
        clearButton = new JButton("Clear");
        refreshInstructorsButton = new JButton("Refresh Instructors");

        buttonsPanel.add(assignButton);
        buttonsPanel.add(clearButton);
        buttonsPanel.add(refreshInstructorsButton);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        formPanel.add(buttonsPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        JLabel info = new JLabel(
                "<html>Assign an instructor to a section by their IDs.<br>" +
                        "These IDs should match existing Section and Instructor records.</html>"
        );
        add(info, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);

        assignButton.addActionListener(e -> onAssign());
        clearButton.addActionListener(e -> clearForm());
        refreshInstructorsButton.addActionListener(e -> loadInstructors());

        loadInstructors();
    }

    private void setUiEnabled(boolean enabled) {
        sectionIdField.setEnabled(enabled);
        instructorIdField.setEnabled(enabled);
        instructorCombo.setEnabled(enabled);
        assignButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        refreshInstructorsButton.setEnabled(enabled);
    }

    private void onAssign() {
        String sidText = sectionIdField.getText().trim();
        String iidText = instructorIdField.getText().trim();

        if (sidText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Section ID is required.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sectionId = sidText;
        long instructorId = resolveInstructorId(iidText);
        if (instructorId <= 0) {
            return;
        }

        setUiEnabled(false);
        statusLabel.setText("Assigning instructor to section...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() throws Exception {
                return adminApi.assignInstructor(sectionId, instructorId);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();

                    JOptionPane.showMessageDialog(
                            AdminAssignInstructorPanel.this,
                            resp.isSuccess() ? "Instructor assigned to section successfully." : resp.getMessage(),
                            resp.isSuccess() ? "Success" : "Error",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
                    );

                    if (resp.isSuccess()) {
                        clearForm();
                        statusLabel.setText("Assignment complete.");
                    } else {
                        statusLabel.setText("Assignment failed: " + resp.getMessage());
                    }

                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(AdminAssignInstructorPanel.this,
                            "Assignment failed: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("Assignment failed due to system error.");
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void clearForm() {
        sectionIdField.setText("");
        instructorIdField.setText("");
        instructorCombo.setSelectedIndex(-1);
        statusLabel.setText("Ready.");
    }

    private long resolveInstructorId(String iidText) {
        InstructorAssignmentOption selected = (InstructorAssignmentOption) instructorCombo.getSelectedItem();
        if (selected != null) {
            instructorIdField.setText(String.valueOf(selected.getInstructorId()));
            return selected.getInstructorId();
        }

        if (iidText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select or enter an instructor ID.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return -1;
        }

        try {
            long id = Long.parseLong(iidText);
            if (id <= 0) {
                throw new NumberFormatException("Instructor ID must be positive.");
            }
            return id;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Instructor ID must be a positive number.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return -1;
        }
    }

    private void loadInstructors() {
        instructorCombo.removeAllItems();
        statusLabel.setText("Loading instructors...");
        setUiEnabled(false);

        SwingWorker<ApiResponse<java.util.List<InstructorAssignmentOption>>, Void> worker =
                new SwingWorker<>() {
                    @Override
                    protected ApiResponse<java.util.List<InstructorAssignmentOption>> doInBackground() {
                        return adminApi.getInstructorOptions();
                    }

                    @Override
                    protected void done() {
                        try {
                            ApiResponse<java.util.List<InstructorAssignmentOption>> resp = get();
                            if (resp.isSuccess() && resp.getData() != null) {
                                for (InstructorAssignmentOption option : resp.getData()) {
                                    instructorCombo.addItem(option);
                                }
                                statusLabel.setText("Loaded " + instructorCombo.getItemCount() + " instructor(s).");
                                if (instructorCombo.getItemCount() > 0) {
                                    instructorCombo.setSelectedIndex(0);
                                }
                            } else {
                                statusLabel.setText("Unable to load instructors: " +
                                        (resp != null ? resp.getMessage() : "Unknown error"));
                            }
                        } catch (Exception e) {
                            statusLabel.setText("Error loading instructors: " + e.getMessage());
                        } finally {
                            setUiEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void syncInstructorIdField() {
        InstructorAssignmentOption selected = (InstructorAssignmentOption) instructorCombo.getSelectedItem();
        if (selected != null) {
            instructorIdField.setText(String.valueOf(selected.getInstructorId()));
        }
    }
}