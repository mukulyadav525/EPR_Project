package edu.univ.erp.ui.auth;

import edu.univ.erp.api.auth.AuthApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.UserAccount;
import edu.univ.erp.ui.admin.AdminDashboard;
import edu.univ.erp.ui.instructor.InstructorDashboard;
import edu.univ.erp.ui.student.StudentDashboard;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.concurrent.ExecutionException;
import java.util.Arrays;

public class LoginFrame extends JFrame {

    private final AuthApi authApi = new AuthApi();

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel messageLabel;
    private JButton loginButton;

    public LoginFrame() {
        setTitle("IIITD University ERP - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 300);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(0x123456));

        JLabel instituteLabel = new JLabel(
                "<html><center><b>IIIT-D</b><br>ERP System</center></html>"
        );
        instituteLabel.setForeground(Color.WHITE);
        instituteLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        instituteLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel infoLabel = new JLabel(
                "<html><center>Login as a <b>Student</b>, <b>Instructor</b>, or <b>Admin</b><br>" +
                        "to access your respective dashboard and system features.</center></html>"
        );
        infoLabel.setForeground(Color.LIGHT_GRAY);
        infoLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        infoLabel.setHorizontalAlignment(SwingConstants.CENTER);

        leftPanel.add(instituteLabel, BorderLayout.CENTER);
        leftPanel.add(infoLabel, BorderLayout.SOUTH);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        usernameField = new JTextField(20);
        passwordField = new JPasswordField(20);
        loginButton = new JButton("Login");
        messageLabel = new JLabel(" ", SwingConstants.CENTER);
        messageLabel.setForeground(Color.RED);

        loginButton.addActionListener(e -> doLogin());

        gbc.gridx = 0;
        gbc.gridy = 0;
        rightPanel.add(new JLabel("Username:"), gbc);

        gbc.gridy++;
        rightPanel.add(usernameField, gbc);

        gbc.gridy++;
        rightPanel.add(new JLabel("Password:"), gbc);

        gbc.gridy++;
        rightPanel.add(passwordField, gbc);

        gbc.gridy++;
        rightPanel.add(loginButton, gbc);

        gbc.gridy++;
        rightPanel.add(messageLabel, gbc);

        DocumentListener clearErrorListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                clearMessage();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                clearMessage();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                clearMessage();
            }
        };
        usernameField.getDocument().addDocumentListener(clearErrorListener);
        passwordField.getDocument().addDocumentListener(clearErrorListener);

        setLayout(new GridLayout(1, 2));
        add(leftPanel);
        add(rightPanel);
    }

    private void clearMessage() {
        messageLabel.setText(" ");
    }

    private void doLogin() {
        String username = usernameField.getText().trim();
        char[] passwordChars = passwordField.getPassword();

        if (username.isEmpty() || passwordChars.length == 0) {
            messageLabel.setText("Please enter both username and password.");
            return;
        }

        loginButton.setEnabled(false);
        usernameField.setEnabled(false);
        passwordField.setEnabled(false);
        messageLabel.setText("Logging in, please wait...");

        SwingWorker<ApiResponse<UserAccount>, Void> worker =
                new SwingWorker<ApiResponse<UserAccount>, Void>() {
                    @Override
                    protected ApiResponse<UserAccount> doInBackground() throws Exception {
                        return authApi.login(username, new String(passwordChars));
                    }

                    @Override
                    protected void done() {
                        try {
                            ApiResponse<UserAccount> response = get();

                            if (response.isSuccess() && response.getData() != null) {
                                UserAccount userAccount = response.getData();
                                messageLabel.setForeground(new Color(0x006600));
                                messageLabel.setText("Welcome, " + userAccount.getUsername() + "!");
                                openDashboard(userAccount.getRole());
                            } else {
                                messageLabel.setForeground(Color.RED);
                                messageLabel.setText(
                                        response.getMessage() != null
                                                ? response.getMessage()
                                                : "Login failed."
                                );
                                enableLoginUI();
                            }
                        } catch (InterruptedException | ExecutionException ex) {
                            messageLabel.setForeground(Color.RED);
                            String errorMessage = (ex.getCause() != null)
                                    ? ex.getCause().getMessage()
                                    : ex.getMessage();
                            messageLabel.setText("Login error: " + errorMessage);
                            enableLoginUI();
                            ex.printStackTrace();
                        } finally {
                            Arrays.fill(passwordChars, '\0');
                        }
                    }
                };

        worker.execute();
    }

    private void enableLoginUI() {
        loginButton.setEnabled(true);
        usernameField.setEnabled(true);
        passwordField.setEnabled(true);
    }

    private void openDashboard(String role) {
        if (role == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No role assigned to this user.",
                    "Login Error",
                    JOptionPane.ERROR_MESSAGE
            );
            enableLoginUI();
            return;
        }

        String normalizedRole = role.toUpperCase();

        dispose();
        switch (normalizedRole) {
            case "STUDENT" -> new StudentDashboard().setVisible(true);
            case "INSTRUCTOR" -> new InstructorDashboard().setVisible(true);
            case "ADMIN" -> new AdminDashboard().setVisible(true);
            default -> {
                JOptionPane.showMessageDialog(
                        this,
                        "Unknown user role: " + role,
                        "Login Error",
                        JOptionPane.ERROR_MESSAGE
                );
                System.exit(1);
            }
        }
    }
}
