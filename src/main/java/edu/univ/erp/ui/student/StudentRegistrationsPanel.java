package edu.univ.erp.ui.student;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.student.StudentApi;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class StudentRegistrationsPanel extends JPanel {

    private static final int COL_COURSE_CODE = 0;
    private static final int COL_DAY_TIME = 1;
    private static final int COL_ROOM = 2;
    private static final int COL_STATUS = 3;
    private static final int COL_SECTION_ID = 4;
    private static final int COL_ENROLLMENT_ID = 5;

    private final StudentApi studentApi = new StudentApi();
    private final JTable table;
    private final DefaultTableModel model;
    private final JLabel statusLabel;
    private final JButton refreshButton;
    private final JButton dropButton;

    private static class PanelData {
        final List<Enrollment> enrollments;
        final String errorMessage;

        PanelData(List<Enrollment> enrollments,
                String errorMessage) {
            this.enrollments = enrollments;
            this.errorMessage = errorMessage;
        }
    }

    public StudentRegistrationsPanel() {
        setLayout(new BorderLayout(5, 5));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));

        JLabel title = new JLabel("My Course Registrations", SwingConstants.LEFT);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));

        header.add(title);
        add(header, BorderLayout.NORTH);

        // Table model
        model = new DefaultTableModel(
                new Object[] { "Course Code", "Day/Time", "Room", "Status", "Section ID", "Enrollment ID",
                        "Drop Deadline" },
                0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == COL_ENROLLMENT_ID) {
                    return Long.class;
                }
                return String.class;
            }
        };

        table = new JTable(model);
        table.setFillsViewportHeight(true);

        table.getColumnModel().removeColumn(
                table.getColumnModel().getColumn(table.convertColumnIndexToView(COL_SECTION_ID)));
        table.getColumnModel().removeColumn(
                table.getColumnModel().getColumn(table.convertColumnIndexToView(COL_ENROLLMENT_ID)));

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        refreshButton = new JButton("Refresh");
        dropButton = new JButton("Drop Selected");

        refreshButton.addActionListener(e -> refreshData());
        dropButton.addActionListener(e -> dropSelected());

        buttonPanel.add(refreshButton);
        buttonPanel.add(dropButton);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 8));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        refreshData();
    }

    private void setUiEnabled(boolean enabled) {
        table.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
        dropButton.setEnabled(enabled);
    }

    private void refreshData() {
        setUiEnabled(false);
        statusLabel.setText("Loading registrations...");
        model.setRowCount(0);

        SwingWorker<PanelData, Void> worker = new SwingWorker<PanelData, Void>() {
            @Override
            protected PanelData doInBackground() {
                List<Enrollment> enrollments = null;
                String error = null;

                try {
                    ApiResponse<List<Enrollment>> resp = studentApi.myEnrollments();
                    if (resp.isSuccess()) {
                        enrollments = resp.getData();
                    } else {
                        error = "Failed to load enrollments: " + resp.getMessage();
                    }
                } catch (Exception e) {
                    error = "Error loading enrollments: " + e.getMessage();
                }

                return new PanelData(enrollments, error);
            }

            @Override
            protected void done() {
                try {
                    PanelData data = get();

                    if (data.enrollments != null && !data.enrollments.isEmpty()) {
                        for (Enrollment enrollment : data.enrollments) {
                            Section section = enrollment.getSection();
                            String courseCode = section != null ? section.getCourseCode() : "";
                            String dayTime = section != null ? section.getDayTime() : "";
                            String room = section != null ? section.getRoom() : "";

                            String sectionId = enrollment.getSectionId() != null
                                    ? enrollment.getSectionId().trim()
                                    : "";

                            model.addRow(new Object[] {
                                    courseCode,
                                    dayTime,
                                    room,
                                    enrollment.getStatus(),
                                    sectionId,
                                    enrollment.getEnrollmentId(),
                                    section != null && section.getDropDeadline() != null
                                            ? section.getDropDeadline().atTime(23, 59).format(
                                                    java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
                                            : ""
                            });
                        }
                        statusLabel.setText(data.enrollments.size() + " registrations loaded.");
                    } else if (data.errorMessage == null) {
                        statusLabel.setText("No registrations found.");
                    }

                    if (data.errorMessage != null) {
                        statusLabel.setText("Error.");
                        JOptionPane.showMessageDialog(
                                StudentRegistrationsPanel.this,
                                data.errorMessage,
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                    }

                } catch (InterruptedException | ExecutionException e) {
                    e.printStackTrace();
                    statusLabel.setText("A critical error occurred.");
                    JOptionPane.showMessageDialog(
                            StudentRegistrationsPanel.this,
                            "Failed to load data: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    setUiEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void dropSelected() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a registration to drop.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = table.convertRowIndexToModel(viewRow);
        Object raw = model.getValueAt(modelRow, COL_SECTION_ID);
        String sectionId = raw != null ? raw.toString().trim() : "";
        if (sectionId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid section ID format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        setUiEnabled(false);
        statusLabel.setText("Dropping section " + sectionId + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<ApiResponse<Void>, Void>() {
            @Override
            protected ApiResponse<Void> doInBackground() {
                return studentApi.dropSection(sectionId);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();

                    JOptionPane.showMessageDialog(
                            StudentRegistrationsPanel.this,
                            resp.isSuccess() ? "Dropped successfully." : resp.getMessage(),
                            resp.isSuccess() ? "Success" : "Error",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

                    if (resp.isSuccess()) {
                        refreshData();
                    } else {
                        setUiEnabled(true);
                        statusLabel.setText("Drop failed.");
                    }

                } catch (InterruptedException | ExecutionException e) {
                    setUiEnabled(true);
                    statusLabel.setText("Drop failed.");
                    JOptionPane.showMessageDialog(
                            StudentRegistrationsPanel.this,
                            "Failed to drop section: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        };

        worker.execute();
    }
}
