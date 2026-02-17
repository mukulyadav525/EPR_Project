package edu.univ.erp.ui.admin;

import edu.univ.erp.api.admin.AdminApi;
import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class AdminSectionsPanel extends JPanel {

    private final AdminApi adminApi = new AdminApi();

    private final JTextField sectionIdField, courseCodeField, dayTimeField,
            roomField, capacityField, semesterField, yearField;

    private final JButton createButton, updateButton, deleteButton, clearButton;
    private final JTable sectionsTable;
    private final DefaultTableModel tableModel;
    private final JLabel statusLabel;

    private String selectedSectionId = null;

    public AdminSectionsPanel() {
        setLayout(new BorderLayout(8, 8));

        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        sectionIdField = new JTextField(8);
        courseCodeField = new JTextField(12);
        dayTimeField = new JTextField(20);
        roomField = new JTextField(10);
        capacityField = new JTextField(6);
        semesterField = new JTextField(8);
        yearField = new JTextField(6);

        int row = 0;

        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Section ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(sectionIdField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Course Code:"), gbc);
        gbc.gridx = 1;
        formPanel.add(courseCodeField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Day/Time:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dayTimeField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Room:"), gbc);
        gbc.gridx = 1;
        formPanel.add(roomField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1;
        formPanel.add(capacityField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Semester:"), gbc);
        gbc.gridx = 1;
        formPanel.add(semesterField, gbc);

        row++;
        gbc.gridx = 0; gbc.gridy = row;
        formPanel.add(new JLabel("Year:"), gbc);
        gbc.gridx = 1;
        formPanel.add(yearField, gbc);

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
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 2;
        formPanel.add(buttonPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new Object[]{"ID", "Course Code", "Day/Time", "Room", "Capacity", "Semester", "Year"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };

        sectionsTable = new JTable(tableModel);
        sectionsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        sectionsTable.setRowHeight(22);
        sectionsTable.getColumnModel().getColumn(0).setPreferredWidth(40);

        add(new JScrollPane(sectionsTable), BorderLayout.CENTER);

        statusLabel = new JLabel("Ready.");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        add(statusLabel, BorderLayout.SOUTH);

        createButton.addActionListener(e -> onCreate());
        updateButton.addActionListener(e -> onUpdate());
        deleteButton.addActionListener(e -> onDelete());
        clearButton.addActionListener(e -> clearForm());

        sectionsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) onTableSelectionChanged();
        });

        loadSections();
    }

    private void setUiEnabled(boolean enabled) {
        sectionIdField.setEnabled(enabled && selectedSectionId == null);

        courseCodeField.setEnabled(enabled);
        dayTimeField.setEnabled(enabled);
        roomField.setEnabled(enabled);
        capacityField.setEnabled(enabled);
        semesterField.setEnabled(enabled);
        yearField.setEnabled(enabled);

        sectionsTable.setEnabled(enabled);
        createButton.setEnabled(enabled);
        clearButton.setEnabled(enabled);

        if (enabled && sectionsTable.getSelectedRow() != -1) {
            updateButton.setEnabled(true);
            deleteButton.setEnabled(true);
        } else {
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
        }
    }

    private void onCreate() {
        Section section = buildSectionFromForm(false);
        if (section == null) return;

        setUiEnabled(false);
        statusLabel.setText("Creating section " + section.getSectionId() +
                " for course " + section.getCourseCode() + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() {
                return adminApi.createSection(section);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                "Section created successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        loadSections();
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                resp.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        setUiEnabled(true);
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            AdminSectionsPanel.this,
                            "Failed to create section: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onUpdate() {
        if (selectedSectionId == null) return;

        Section section = buildSectionFromForm(true);
        if (section == null) return;

        section.setSectionId(selectedSectionId);

        setUiEnabled(false);
        statusLabel.setText("Updating section " + selectedSectionId + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<Void> doInBackground() {
                return adminApi.updateSection(section);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                "Section updated successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        loadSections();
                        reselectById(selectedSectionId);
                    } else {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                resp.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            AdminSectionsPanel.this,
                            "Failed to update section: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onDelete() {
        if (selectedSectionId == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this section?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;

        setUiEnabled(false);
        statusLabel.setText("Deleting section " + selectedSectionId + "...");

        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<>() {
            private final String sectionIdToDelete = selectedSectionId;

            @Override
            protected ApiResponse<Void> doInBackground() {
                return adminApi.deleteSection(sectionIdToDelete);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    if (resp.isSuccess()) {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                "Section deleted successfully.",
                                "Success",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        loadSections();
                        clearForm();
                    } else {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                resp.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            AdminSectionsPanel.this,
                            "Failed to delete section: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onTableSelectionChanged() {
        int row = sectionsTable.getSelectedRow();
        if (row == -1) {
            selectedSectionId = null;
            updateButton.setEnabled(false);
            deleteButton.setEnabled(false);
            sectionIdField.setEnabled(true);
            return;
        }

        String id = String.valueOf(tableModel.getValueAt(row, 0));
        selectedSectionId = id;

        sectionIdField.setText(id);
        courseCodeField.setText((String) tableModel.getValueAt(row, 1));
        dayTimeField.setText((String) tableModel.getValueAt(row, 2));
        roomField.setText((String) tableModel.getValueAt(row, 3));
        capacityField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        semesterField.setText((String) tableModel.getValueAt(row, 5));
        yearField.setText(String.valueOf(tableModel.getValueAt(row, 6)));

        sectionIdField.setEnabled(false);
        updateButton.setEnabled(true);
        deleteButton.setEnabled(true);
    }

    private void clearForm() {
        selectedSectionId = null;

        sectionIdField.setText("");
        courseCodeField.setText("");
        dayTimeField.setText("");
        roomField.setText("");
        capacityField.setText("");
        semesterField.setText("");
        yearField.setText("");

        sectionsTable.clearSelection();
        updateButton.setEnabled(false);
        deleteButton.setEnabled(false);

        // Back to create mode
        sectionIdField.setEnabled(true);

        statusLabel.setText("Ready.");
    }

    private Section buildSectionFromForm(boolean forUpdate) {
        String sectionIdInput = sectionIdField.getText().trim();
        if (!forUpdate) {
            if (sectionIdInput.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Section ID is required.",
                        "Input Error",
                        JOptionPane.WARNING_MESSAGE
                );
                return null;
            }
        }

        String courseCode = courseCodeField.getText().trim();
        String dayTime = dayTimeField.getText().trim();
        String room = roomField.getText().trim();
        String capacityText = capacityField.getText().trim();
        String semester = semesterField.getText().trim();
        String yearText = yearField.getText().trim();

        if (courseCode.isEmpty() || dayTime.isEmpty() || room.isEmpty()
                || capacityText.isEmpty() || semester.isEmpty() || yearText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "All fields are required.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return null;
        }

        int capacity;
        int year;
        try {
            capacity = Integer.parseInt(capacityText);
            year = Integer.parseInt(yearText);
            if (capacity < 0 || year < 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Capacity and Year must be valid non-negative integers.",
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return null;
        }

        Section section = new Section();
        if (!forUpdate) {
            section.setSectionId(sectionIdInput);
        } else if (selectedSectionId != null) {
            section.setSectionId(selectedSectionId);
        }

        section.setCourseCode(courseCode);
        section.setDayTime(dayTime);
        section.setRoom(room);
        section.setCapacity(capacity);
        section.setSemester(semester);
        section.setYear(year);

        return section;
    }

    private void loadSections() {
        setUiEnabled(false);
        statusLabel.setText("Loading sections...");
        tableModel.setRowCount(0);

        SwingWorker<ApiResponse<List<Section>>, Void> worker = new SwingWorker<>() {
            @Override
            protected ApiResponse<List<Section>> doInBackground() {
                return adminApi.getAllSections();
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<List<Section>> resp = get();
                    if (!resp.isSuccess()) {
                        JOptionPane.showMessageDialog(
                                AdminSectionsPanel.this,
                                "Failed to load sections: " + resp.getMessage(),
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        statusLabel.setText("Error loading sections.");
                    } else {
                        List<Section> sections = resp.getData();
                        if (sections == null || sections.isEmpty()) {
                            statusLabel.setText("No sections found.");
                        } else {
                            for (Section s : sections) {
                                String id = s.getSectionId() != null ? s.getSectionId().trim() : "";
                                tableModel.addRow(new Object[]{
                                        id,
                                        s.getCourseCode(),
                                        s.getDayTime(),
                                        s.getRoom(),
                                        s.getCapacity(),
                                        s.getSemester(),
                                        s.getYear()
                                });
                            }
                            statusLabel.setText(sections.size() + " sections loaded.");
                        }
                    }
                } catch (InterruptedException | ExecutionException e) {
                    JOptionPane.showMessageDialog(
                            AdminSectionsPanel.this,
                            "Failed to load sections: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    statusLabel.setText("Error loading sections.");
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void reselectById(String id) {
        if (id == null || id.isBlank()) return;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            Object value = tableModel.getValueAt(i, 0);
            if (value != null && id.equals(value.toString())) {
                sectionsTable.setRowSelectionInterval(i, i);
                break;
            }
        }
    }
}
