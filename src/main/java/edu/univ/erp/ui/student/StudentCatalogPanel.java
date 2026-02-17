package edu.univ.erp.ui.student;

import edu.univ.erp.api.catalog.CatalogApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.student.StudentApi;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class StudentCatalogPanel extends JPanel {

    private final CatalogApi catalogApi = new CatalogApi();
    private final StudentApi studentApi = new StudentApi();

    private final JTable table;
    private final DefaultTableModel model;
    private final JLabel statusLabel;
    private final JButton refreshButton;
    private final JButton registerButton;

    private static class CatalogData {
        final List<Section> sections;
        final String errorMessage;

        CatalogData(List<Section> sections, String errorMessage) {
            this.sections = sections;
            this.errorMessage = errorMessage;
        }
    }

    public StudentCatalogPanel() {
        setLayout(new BorderLayout(5, 5));

        JLabel titleLabel = new JLabel("Course Catalog / Register for Sections", SwingConstants.LEFT);
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        topPanel.add(titleLabel, BorderLayout.WEST);
        add(topPanel, BorderLayout.NORTH);

        // Table Model
        model = new DefaultTableModel(
                new Object[] { "Section ID", "Course Code", "Course Title", "Credits", "Day/Time", "Room", "Instructor",
                        "Seats (Avail/Cap)", "Reg. Deadline" },
                0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        table = new JTable(model);
        table.setFillsViewportHeight(true);

        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        refreshButton = new JButton("Refresh");
        registerButton = new JButton("Register");

        refreshButton.addActionListener(e -> refreshCatalogData());
        registerButton.addActionListener(e -> registerSelected());

        buttonPanel.add(refreshButton);
        buttonPanel.add(registerButton);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(0, 8, 4, 8));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(statusLabel, BorderLayout.WEST);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        refreshCatalogData();
    }

    private void setUiEnabled(boolean enabled) {
        table.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }

    private void refreshCatalogData() {
        setUiEnabled(false);
        statusLabel.setText("Loading catalog...");
        model.setRowCount(0);

        SwingWorker<CatalogData, Void> worker = new SwingWorker<CatalogData, Void>() {

            @Override
            protected CatalogData doInBackground() {
                String errorMsg = null;
                List<Section> sections = null;
                // Fetch sections
                try {
                    ApiResponse<List<Section>> resp = catalogApi.listSections();
                    if (resp.isSuccess()) {
                        sections = resp.getData();
                    } else {
                        errorMsg = resp.getMessage();
                    }
                } catch (Exception e) {
                    errorMsg = "Failed to load sections: " + e.getMessage();
                }

                return new CatalogData(sections, errorMsg);
            }

            @Override
            protected void done() {
                try {
                    CatalogData data = get();

                    if (data.sections != null) {
                        for (Section s : data.sections) {
                            String sectionId = s.getSectionId() != null ? s.getSectionId().trim() : "";
                            String seatsText = buildSeatsText(s);
                            model.addRow(new Object[] {
                                    sectionId,
                                    s.getCourseCode(),
                                    s.getCourseTitle(),
                                    s.getCredits(),
                                    s.getDayTime(),
                                    s.getRoom(),
                                    s.getInstructorName() != null ? s.getInstructorName() : "Not Finalised",
                                    seatsText,
                                    s.getRegistrationDeadline() != null
                                            ? s.getRegistrationDeadline().atTime(23, 59).format(
                                                    java.time.format.DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"))
                                            : ""
                            });
                        }
                        statusLabel.setText(data.sections.size() + " sections found.");
                    }

                    if (data.errorMessage != null) {
                        JOptionPane.showMessageDialog(
                                StudentCatalogPanel.this,
                                data.errorMessage,
                                "Error",
                                JOptionPane.ERROR_MESSAGE);
                        statusLabel.setText("Error loading catalog.");
                    }

                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            StudentCatalogPanel.this,
                            "Critical error: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    statusLabel.setText("Critical error.");
                } finally {
                    setUiEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private String buildSeatsText(Section s) {
        int available = s.getSeatsAvailable();
        if (available <= 0 && s.getCapacity() <= 0) {
            return "0";
        }
        return Math.max(0, available) + " / " + s.getCapacity();
    }

    private void registerSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a section first.",
                    "Selection Required",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sectionId = String.valueOf(model.getValueAt(row, 0)).trim();
        if (sectionId.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid section ID for the selected row.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        setUiEnabled(false);
        statusLabel.setText("Registering in section " + sectionId + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<ApiResponse<Void>, Void>() {

            @Override
            protected ApiResponse<Void> doInBackground() {
                return studentApi.registerInSection(sectionId);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();

                    JOptionPane.showMessageDialog(
                            StudentCatalogPanel.this,
                            resp.isSuccess() ? "Registered successfully!" : resp.getMessage(),
                            resp.isSuccess() ? "Success" : "Error",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);

                    if (resp.isSuccess()) {
                        refreshCatalogData();
                    } else {
                        setUiEnabled(true);
                    }

                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            StudentCatalogPanel.this,
                            "Error: " + e.getMessage(),
                            "Registration Failed",
                            JOptionPane.ERROR_MESSAGE);
                    setUiEnabled(true);
                }
            }
        };

        worker.execute();
    }
}
