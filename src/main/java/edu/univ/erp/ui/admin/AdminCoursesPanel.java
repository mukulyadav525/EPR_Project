package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.AdminApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.Course;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException; // Added for SwingWorker

public class AdminCoursesPanel extends JPanel {

    private final AdminApi adminApi = new AdminApi();

    private final JTextField codeField;
    private final JTextField titleField;
    private final JTextField creditsField;
    private final JTextField regDeadlineField;
    private final JTextField dropDeadlineField;
    private final JButton createButton;
    private final JButton updateButton;
    private final JButton deleteButton;
    private final JButton clearButton;
    private final JTable coursesTable;
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel; // NEW: For status feedback

    public AdminCoursesPanel() {
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        codeField = new JTextField(15);
        titleField = new JTextField(25);
        creditsField = new JTextField(5);
        int row = 0;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Course Code:"), gbc);
        gbc.gridx = 1;
        formPanel.add(codeField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Credits:"), gbc);
        gbc.gridx = 1;
        formPanel.add(creditsField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Reg. Deadline (DD-MM-YYYY):"), gbc);
        gbc.gridx = 1;
        regDeadlineField = new JTextField(10);
        formPanel.add(regDeadlineField, gbc);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Drop Deadline (DD-MM-YYYY):"), gbc);
        gbc.gridx = 1;
        dropDeadlineField = new JTextField(10);
        formPanel.add(dropDeadlineField, gbc);
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        createButton = new JButton("Create");
        updateButton = new JButton("Update");
        deleteButton = new JButton("Delete");
        clearButton = new JButton("Clear");
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
        buttonPanel.add(createButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);
        add(formPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[] { "Code", "Title", "Credits", "Reg. Deadline", "Drop Deadline" }, 0) {
            @Override
            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return false;
            }
        };
        coursesTable = new JTable(tableModel);
        coursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        coursesTable.setRowHeight(22);
        add(new JScrollPane(coursesTable), BorderLayout.CENTER);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> onCreate());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        clearButton.addActionListener(e -> clearForm());

        coursesTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                onTableSelectionChanged();
            }
        });
        loadCourses();
    }

    private void setUiEnabled(boolean enabled) {
        codeField.setEnabled(enabled);
        titleField.setEnabled(enabled);
        creditsField.setEnabled(enabled);
        regDeadlineField.setEnabled(enabled);
        dropDeadlineField.setEnabled(enabled);
        createButton.setEnabled(enabled);
        updateButton.setEnabled(enabled);
        deleteButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);
        coursesTable.setEnabled(enabled);

        if (enabled && coursesTable.getSelectedRow() == -1) {
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
        }
    }

    private void onCreate() {
        if (!validateInputs(codeField.getText(), titleField.getText(), creditsField.getText())) {
            return;
        }

        Course course = new Course();
        course.setCode(codeField.getText().trim());
        course.setTitle(titleField.getText().trim());
        course.setCredits(Integer.parseInt(creditsField.getText().trim()));
        course.setRegistrationDeadline(parseDate(regDeadlineField.getText().trim()));
        course.setDropDeadline(parseDate(dropDeadlineField.getText().trim()));

        setUiEnabled(false);
        statusLabel.setText("Creating course: " + course.getCode() + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() throws Exception {
                return adminApi.createCourse(course); // DB Write
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this, "Course created successfully.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadCourses();
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this, resp.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        setUiEnabled(true);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(AdminCoursesPanel.this, "Failed to create course: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onUpdate() {
        if (!validateInputs(codeField.getText(), titleField.getText(), creditsField.getText())) {
            return;
        }

        Course course = new Course();
        course.setCode(codeField.getText().trim());
        course.setTitle(titleField.getText().trim());
        course.setCredits(Integer.parseInt(creditsField.getText().trim()));
        course.setRegistrationDeadline(parseDate(regDeadlineField.getText().trim()));
        course.setDropDeadline(parseDate(dropDeadlineField.getText().trim()));

        setUiEnabled(false);
        statusLabel.setText("Updating course: " + course.getCode() + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() throws Exception {
                return adminApi.updateCourse(course);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this, "Course updated successfully.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadCourses();
                        selectRowByCode(course.getCode());
                    } else {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this, resp.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        setUiEnabled(true);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(AdminCoursesPanel.this, "Failed to update course: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onDelete() {
        int selectedRow = coursesTable.getSelectedRow();
        if (selectedRow == -1)
            return;

        String code = (String) tableModel.getValueAt(selectedRow, 0);

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete course \"" + code + "\"?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION)
            return;

        setUiEnabled(false);
        statusLabel.setText("Deleting course: " + code + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() throws Exception {
                return adminApi.deleteCourse(code);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this, "Course deleted successfully.",
                                "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadCourses();
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this, resp.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        setUiEnabled(true);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(AdminCoursesPanel.this, "Failed to delete course: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onTableSelectionChanged() {
        int row = coursesTable.getSelectedRow();
        if (row == -1) {
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
            return;
        }
        String code = (String) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        Integer credits = (Integer) tableModel.getValueAt(row, 2);
        Object regObj = tableModel.getValueAt(row, 3);
        Object dropObj = tableModel.getValueAt(row, 4);

        codeField.setText(code);
        titleField.setText(title);
        creditsField.setText(String.valueOf(credits));
        regDeadlineField.setText(regObj != null ? regObj.toString() : "");
        dropDeadlineField.setText(dropObj != null ? dropObj.toString() : "");
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    private void clearForm() {
        codeField.setText("");
        titleField.setText("");
        creditsField.setText("");
        regDeadlineField.setText("");
        dropDeadlineField.setText("");
        coursesTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);
    }

    private boolean validateInputs(String code, String title, String creditsText) {
        if (code.isEmpty() || title.isEmpty() || creditsText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields (Code, Title, Credits) are required.",
                    "Input Error", JOptionPane.WARNING_MESSAGE);
            return false;
        }
        try {
            int credits = Integer.parseInt(creditsText);
            if (credits < 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Credits must be a valid non-negative integer.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!isValidDate(regDeadlineField.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Invalid Registration Deadline format. Use DD-MM-YYYY.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!isValidDate(dropDeadlineField.getText().trim())) {
            JOptionPane.showMessageDialog(this, "Invalid Drop Deadline format. Use DD-MM-YYYY.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private java.time.LocalDate parseDate(String text) {
        if (text == null || text.isBlank())
            return null;
        try {
            return java.time.LocalDate.parse(text, java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isValidDate(String text) {
        if (text == null || text.isBlank())
            return true;
        try {
            java.time.LocalDate.parse(text, java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void loadCourses() {
        setUiEnabled(false);
        statusLabel.setText("Loading courses...");
        tableModel.setRowCount(0);

        SwingWorker<ApiResponse<List<Course>>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<List<Course>> doInBackground() throws Exception {
                return adminApi.getAllCourses();
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<List<Course>> resp = get();
                    if (!resp.isSuccess()) {
                        JOptionPane.showMessageDialog(AdminCoursesPanel.this,
                                "Failed to load courses: " + resp.getMessage(),
                                "Error", JOptionPane.ERROR_MESSAGE);
                        statusLabel.setText("Error loading courses.");
                    } else {
                        List<Course> courses = resp.getData();
                        if (courses == null || courses.isEmpty()) {
                            statusLabel.setText("No courses found.");
                        } else {
                            for (Course c : courses) {
                                tableModel.addRow(new Object[] {
                                        c.getCode(),
                                        c.getTitle(),
                                        c.getCredits(),
                                        c.getRegistrationDeadline() != null
                                                ? c.getRegistrationDeadline().format(
                                                        java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                                                : "",
                                        c.getDropDeadline() != null ? c.getDropDeadline()
                                                .format(java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy")) : ""
                                });
                            }
                            statusLabel.setText(courses.size() + " courses loaded.");
                        }
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(AdminCoursesPanel.this,
                            "Failed to load courses: " + e.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("Error loading courses.");
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void selectRowByCode(String code) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            if (code.equals(tableModel.getValueAt(i, 0))) {
                coursesTable.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
}