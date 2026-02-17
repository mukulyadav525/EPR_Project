package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.AdminApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.UserProvisioningResult;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class AdminUsersPanel extends JPanel {

    private final AdminApi adminApi = new AdminApi();

    private final JTextField usernameField;
    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;
    private final JComboBox<String> roleCombo;
    private final JButton createButton;
    private final JButton clearButton;
    private final JLabel statusLabel;
    private final JPanel studentFieldsPanel;
    private JTextField studentRollField;
    private JTextField studentProgramField;
    private JSpinner studentYearSpinner;
    private final JPanel instructorFieldsPanel;
    private JTextField instructorDepartmentField;
    private final JTextArea resultArea;

    public AdminUsersPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("User Management", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        add(title, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        confirmPasswordField = new JPasswordField(20);
        roleCombo = new JComboBox<>(new String[]{"STUDENT", "INSTRUCTOR", "ADMIN"});

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Confirm Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(confirmPasswordField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roleCombo, gbc);

        createButton = new JButton("Create User");
        clearButton = new JButton("Clear");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttonPanel.add(createButton);
        buttonPanel.add(clearButton);

        row++;
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        studentFieldsPanel = buildStudentFieldsPanel();
        instructorFieldsPanel = buildInstructorFieldsPanel();

        resultArea = new JTextArea(5, 40);
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        JScrollPane resultScroll = new JScrollPane(resultArea);
        JPanel resultPanel = new JPanel(new BorderLayout());
        resultPanel.setBorder(BorderFactory.createTitledBorder("Last Created IDs"));
        resultPanel.add(resultScroll, BorderLayout.CENTER);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        formPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        studentFieldsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        instructorFieldsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        resultPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        centerPanel.add(formPanel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(studentFieldsPanel);
        centerPanel.add(instructorFieldsPanel);
        centerPanel.add(Box.createVerticalStrut(8));
        centerPanel.add(resultPanel);

        add(centerPanel, BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> onCreateUser());
        clearButton.addActionListener(e -> clearForm());
        roleCombo.addActionListener(e -> updateRoleSpecificFields());

        updateRoleSpecificFields();
    }

    private void setUiEnabled(boolean enabled) {
        usernameField.setEnabled(enabled);
        passwordField.setEnabled(enabled);
        confirmPasswordField.setEnabled(enabled);
        roleCombo.setEnabled(enabled);
        createButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        studentRollField.setEnabled(enabled && studentFieldsPanel.isVisible());
        studentProgramField.setEnabled(enabled && studentFieldsPanel.isVisible());
        studentYearSpinner.setEnabled(enabled && studentFieldsPanel.isVisible());
        instructorDepartmentField.setEnabled(enabled && instructorFieldsPanel.isVisible());
    }

    private void clearForm() {
        usernameField.setText("");
        passwordField.setText("");
        confirmPasswordField.setText("");
        roleCombo.setSelectedIndex(0);
        studentRollField.setText("");
        studentProgramField.setText("");
        studentYearSpinner.setValue(1);
        instructorDepartmentField.setText("");
        statusLabel.setText("Ready.");
    }

    private String buildSuccessMessage(String apiMessage, UserProvisioningResult result) {
        if (result == null) {
            return apiMessage != null ? apiMessage : "User created successfully.";
        }

        StringBuilder builder = new StringBuilder();
        builder.append(apiMessage != null ? apiMessage : "User created successfully.");
        builder.append("\nUser ID: ").append(result.getUserId());

        if (result.hasStudentProfile()) {
            builder.append("\nStudent ID: ").append(result.getStudentId());
            if (result.getStudentRollNo() != null) {
                builder.append(" (").append(result.getStudentRollNo()).append(')');
            }
        }

        if (result.hasInstructorProfile()) {
            builder.append("\nInstructor ID: ").append(result.getInstructorId());
            if (result.getInstructorDepartment() != null) {
                builder.append(" (").append(result.getInstructorDepartment()).append(')');
            }
        }

        return builder.toString();
    }

    private void onCreateUser() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirm = new String(confirmPasswordField.getPassword());
        String role = (String) roleCombo.getSelectedItem();

        if (username.isEmpty() || password.isEmpty() || confirm.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Username, password and confirm password are required.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!password.equals(confirm)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Password and Confirm Password do not match.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String trimmedRole = role != null ? role.trim().toUpperCase() : "";

        String studentRoll = null;
        String studentProgram = null;
        Integer studentYear = null;
        String instructorDept = null;

        if ("STUDENT".equals(trimmedRole)) {
            studentRoll = studentRollField.getText().trim();
            studentProgram = studentProgramField.getText().trim();
            studentYear = (Integer) studentYearSpinner.getValue();

            if (studentRoll.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Student roll number is required for student accounts.",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
            if (studentProgram.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Program is required for student accounts.",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        } else if ("INSTRUCTOR".equals(trimmedRole)) {
            instructorDept = instructorDepartmentField.getText().trim();
            if (instructorDept.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Department is required for instructor accounts.",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }
        }

        final String usernameFinal = username;
        final String roleFinal = role;
        final String passwordFinal = password;
        final String studentRollFinal = studentRoll;
        final String studentProgramFinal = studentProgram;
        final Integer studentYearFinal = studentYear;
        final String instructorDeptFinal = instructorDept;

        setUiEnabled(false);
        statusLabel.setText("Creating user '" + usernameFinal + "'...");

        SwingWorker<ApiResponse<UserProvisioningResult>, Void> worker =
                new SwingWorker<>() {
                    @Override
                    protected ApiResponse<UserProvisioningResult> doInBackground() {
                        return adminApi.createUser(
                                usernameFinal,
                                roleFinal,
                                passwordFinal,
                                studentRollFinal,
                                studentProgramFinal,
                                studentYearFinal,
                                instructorDeptFinal
                        );
                    }

                    @Override
                    protected void done() {
                        try {
                            ApiResponse<UserProvisioningResult> resp = get();
                            if (resp.isSuccess()) {
                                UserProvisioningResult result = resp.getData();
                                String message = buildSuccessMessage(resp.getMessage(), result);
                                resultArea.setText(message);
                                JOptionPane.showMessageDialog(
                                        AdminUsersPanel.this,
                                        "User created successfully.",
                                        "Success",
                                        JOptionPane.INFORMATION_MESSAGE
                                );
                                clearForm();
                            } else {
                                JOptionPane.showMessageDialog(
                                        AdminUsersPanel.this,
                                        resp.getMessage(),
                                        "Error",
                                        JOptionPane.ERROR_MESSAGE
                                );
                                statusLabel.setText("Failed to create user.");
                            }
                        } catch (InterruptedException | ExecutionException e) {
                            JOptionPane.showMessageDialog(
                                    AdminUsersPanel.this,
                                    "Failed to create user: " + e.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                            statusLabel.setText("System error while creating user.");
                        } finally {
                            setUiEnabled(true);
                        }
                    }
                };

        worker.execute();
    }


    private JPanel buildStudentFieldsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Student Profile"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        studentRollField = new JTextField(15);
        studentProgramField = new JTextField(15);
        studentYearSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Roll No:"), gbc);
        gbc.gridx = 1;
        panel.add(studentRollField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Program:"), gbc);
        gbc.gridx = 1;
        panel.add(studentProgramField, gbc);

        gbc.gridx = 0;
        gbc.gridy++;
        panel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        panel.add(studentYearSpinner, gbc);

        return panel;
    }

    private JPanel buildInstructorFieldsPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Instructor Profile"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(2, 2, 2, 2);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        instructorDepartmentField = new JTextField(20);
        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        panel.add(instructorDepartmentField, gbc);

        return panel;
    }

    private void updateRoleSpecificFields() {
        String role = (String) roleCombo.getSelectedItem();
        boolean isStudent = "STUDENT".equalsIgnoreCase(role);
        boolean isInstructor = "INSTRUCTOR".equalsIgnoreCase(role);

        studentFieldsPanel.setVisible(isStudent);
        instructorFieldsPanel.setVisible(isInstructor);

        if (createButton.isEnabled()) {
             studentRollField.setEnabled(isStudent);
             studentProgramField.setEnabled(isStudent);
             studentYearSpinner.setEnabled(isStudent);
             instructorDepartmentField.setEnabled(isInstructor);
        }

        revalidate();
        repaint();
    }
}
