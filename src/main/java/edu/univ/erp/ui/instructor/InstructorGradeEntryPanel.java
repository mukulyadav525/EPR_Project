package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.instructor.InstructorApi;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;
import java.util.ArrayList;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.api.grade.GradeApi;

public class InstructorGradeEntryPanel extends JPanel {

    private final InstructorApi instructorApi = new InstructorApi();
    private final GradeApi gradeApi = new GradeApi();

    private final JComboBox<Section> sectionCombo;
    private final JLabel sectionSummaryLabel;
    private final DefaultTableModel weightModel;
    private final JTable weightTable;
    private final JComboBox<String> weightComponentField;
    private final JTextField weightPercentField;
    private final JButton addUpdateBtn;
    private final JButton removeBtn;
    private final JLabel totalWeightLabel;
    private final JTextField enrollmentIdField;
    private final JComboBox<String> componentField;
    private final JTextField scoreField;
    private final JButton saveScoreButton;
    private final JButton computeFinalBtn;
    private final JButton refreshSectionsBtn;
    private final DefaultTableModel rosterModel;
    private final JTable rosterTable;
    private final JLabel rosterStatusLabel;
    private final JButton refreshRosterBtn;
    private final JButton exportGradesBtn;

    private final Map<String, Map<String, Double>> sectionWeights = new LinkedHashMap<String, Map<String, Double>>();

    private static final String[] COMPONENT_TYPES = { "QUIZ", "PROJECT", "ASSIGNMENTS", "MID SEM", "END SEM" };

    public InstructorGradeEntryPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JLabel title = new JLabel("Grade Entry & Final Computation");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 16f));
        title.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));

        JPanel sectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        sectionCombo = new JComboBox<Section>();
        sectionCombo.addActionListener(e -> onSectionChanged());

        sectionCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Section) {
                    Section s = (Section) value;
                    String text = s.getCourseCode();
                    if (s.getSemester() != null) {
                        text += " - " + s.getSemester() + " " + s.getYear();
                    }
                    setText(text);
                }
                return this;
            }
        });

        refreshSectionsBtn = new JButton("Refresh Sections");
        refreshSectionsBtn.addActionListener(e -> loadSections());

        sectionSummaryLabel = new JLabel(" ");
        sectionSummaryLabel.setForeground(Color.DARK_GRAY);

        sectionPanel.add(new JLabel("Select Section:"));
        sectionPanel.add(sectionCombo);
        sectionPanel.add(refreshSectionsBtn);
        sectionPanel.add(sectionSummaryLabel);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(title, BorderLayout.NORTH);
        northPanel.add(sectionPanel, BorderLayout.CENTER);

        add(northPanel, BorderLayout.NORTH);

        JPanel center = new JPanel(new GridLayout(1, 3, 10, 0));

        JPanel weightsPanel = new JPanel(new BorderLayout());
        weightsPanel.setBorder(BorderFactory.createTitledBorder("Component Weights"));

        totalWeightLabel = new JLabel("Total: 0%");
        totalWeightLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        weightsPanel.add(totalWeightLabel, BorderLayout.NORTH);

        weightModel = new DefaultTableModel(new Object[] { "Component", "Weight (%)" }, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        weightTable = new JTable(weightModel);
        weightsPanel.add(new JScrollPane(weightTable), BorderLayout.CENTER);

        JPanel weightInputPanel = new JPanel(new GridLayout(3, 2, 5, 5));
        weightInputPanel.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));

        weightInputPanel.add(new JLabel("Component:"));
        weightComponentField = new JComboBox<>(COMPONENT_TYPES);
        weightComponentField.setEditable(true);
        weightInputPanel.add(weightComponentField);

        weightInputPanel.add(new JLabel("Weight (%):"));
        weightPercentField = new JTextField();
        weightInputPanel.add(weightPercentField);

        addUpdateBtn = new JButton("Add / Update");
        removeBtn = new JButton("Remove Selected");
        weightInputPanel.add(addUpdateBtn);
        weightInputPanel.add(removeBtn);

        weightsPanel.add(weightInputPanel, BorderLayout.SOUTH);

        center.add(weightsPanel);

        JPanel rosterPanel = new JPanel(new BorderLayout());
        rosterPanel.setBorder(BorderFactory.createTitledBorder("Enrolled Students"));

        rosterStatusLabel = new JLabel("Select a section to view students.");
        rosterStatusLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 0));
        rosterPanel.add(rosterStatusLabel, BorderLayout.NORTH);

        rosterModel = new DefaultTableModel(new Object[] { "Enrollment ID", "Student Username", "Roll No", "Status" },
                0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        rosterTable = new JTable(rosterModel);
        rosterTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        rosterTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateEnrollmentFromSelection();
            }
        });
        rosterPanel.add(new JScrollPane(rosterTable), BorderLayout.CENTER);

        refreshRosterBtn = new JButton("Refresh Students");
        refreshRosterBtn.addActionListener(e -> loadRosterForSection(getSelectedSectionId()));

        exportGradesBtn = new JButton("Export Grades");
        exportGradesBtn.addActionListener(e -> exportGrades());

        JPanel rosterButtonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        rosterButtonPanel.add(refreshRosterBtn);
        rosterButtonPanel.add(exportGradesBtn);

        rosterPanel.add(rosterButtonPanel, BorderLayout.SOUTH);

        center.add(rosterPanel);

        JPanel rightPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        rightPanel.setBorder(BorderFactory.createTitledBorder("Score Entry & Final Grade"));

        rightPanel.add(new JLabel("Enrollment ID:"));
        enrollmentIdField = new JTextField();
        rightPanel.add(enrollmentIdField);

        rightPanel.add(new JLabel("Component:"));
        componentField = new JComboBox<>(COMPONENT_TYPES);
        componentField.setEditable(true);
        rightPanel.add(componentField);

        rightPanel.add(new JLabel("Score:"));
        scoreField = new JTextField();
        rightPanel.add(scoreField);

        saveScoreButton = new JButton("Save Component Score");
        computeFinalBtn = new JButton("Set Final Grade");
        rightPanel.add(saveScoreButton);
        rightPanel.add(computeFinalBtn);

        rightPanel.add(new JLabel(""));
        rightPanel.add(new JLabel(""));

        center.add(rightPanel);

        add(center, BorderLayout.CENTER);


        addUpdateBtn.addActionListener(e -> addOrUpdateComponentWeight());
        removeBtn.addActionListener(e -> removeSelectedWeightRow());
        saveScoreButton.addActionListener(e -> saveScore());
        computeFinalBtn.addActionListener(e -> setFinalForEnrollment());

        loadSections();
    }

    private void setUiEnabled(boolean enabled) {
        sectionCombo.setEnabled(enabled);
        refreshSectionsBtn.setEnabled(enabled);
        weightTable.setEnabled(enabled);
        weightComponentField.setEnabled(enabled);
        weightPercentField.setEnabled(enabled);
        addUpdateBtn.setEnabled(enabled);
        removeBtn.setEnabled(enabled);
        enrollmentIdField.setEnabled(enabled);
        componentField.setEnabled(enabled);
        scoreField.setEnabled(enabled);
        saveScoreButton.setEnabled(enabled);
        computeFinalBtn.setEnabled(enabled);
        rosterTable.setEnabled(enabled);
        refreshRosterBtn.setEnabled(enabled);
        exportGradesBtn.setEnabled(enabled);
    }

    private void loadSections() {
        setUiEnabled(false);
        sectionCombo.removeAllItems();
        sectionSummaryLabel.setText("Loading...");

        SwingWorker<ApiResponse<List<Section>>, Void> worker = new SwingWorker<ApiResponse<List<Section>>, Void>() {
            @Override
            protected ApiResponse<List<Section>> doInBackground() {
                return instructorApi.mySections();
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<List<Section>> resp = get();
                    if (resp.isSuccess() && resp.getData() != null && !resp.getData().isEmpty()) {
                        for (Section s : resp.getData()) {
                            sectionCombo.addItem(s);
                        }
                        sectionSummaryLabel.setText(resp.getData().size() + " section(s) loaded.");
                    } else {
                        sectionSummaryLabel.setText(
                                resp != null && resp.getMessage() != null
                                        ? resp.getMessage()
                                        : "No sections found.");
                    }
                } catch (InterruptedException | ExecutionException e) {
                    sectionSummaryLabel.setText("Error loading sections: " + e.getMessage());
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void onSectionChanged() {
        String sectionId = getSelectedSectionId();
        clearWeightsTable();

        if (sectionId == null) {
            rosterModel.setRowCount(0);
            rosterStatusLabel.setText("Select a section to view students.");
            return;
        }

        Map<String, Double> weights = sectionWeights.get(sectionId);
        if (weights != null) {
            for (Map.Entry<String, Double> e : weights.entrySet()) {
                weightModel.addRow(new Object[] { e.getKey(), e.getValue() });
            }
        }

        updateTotalWeightLabel();
        loadRosterForSection(sectionId);
    }

    private String getSelectedSectionId() {
        Object sel = sectionCombo.getSelectedItem();
        if (!(sel instanceof Section)) {
            return null;
        }
        return ((Section) sel).getSectionId();
    }

    private void addOrUpdateComponentWeight() {
        String sectionId = getSelectedSectionId();
        if (sectionId == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a section first.",
                    "No Section",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String comp = (String) weightComponentField.getSelectedItem();
        if (comp != null)
            comp = comp.trim();
        else
            comp = "";

        String pctText = weightPercentField.getText().trim();
        if (comp.isEmpty() || pctText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Component and weight are required.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            double pct = Double.parseDouble(pctText);
            if (pct <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "Weight must be positive.",
                        "Validation Error",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            String name = comp.toUpperCase();
            boolean updated = false;
            for (int i = 0; i < weightModel.getRowCount(); i++) {
                String existing = String.valueOf(weightModel.getValueAt(i, 0));
                if (existing.equalsIgnoreCase(name)) {
                    weightModel.setValueAt(Double.valueOf(pct), i, 1);
                    updated = true;
                    break;
                }
            }
            if (!updated) {
                weightModel.addRow(new Object[] { name, Double.valueOf(pct) });
            }

            storeWeightsForSection(sectionId);
            updateTotalWeightLabel();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid weight format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void removeSelectedWeightRow() {
        int viewRow = weightTable.getSelectedRow();
        if (viewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Select a row to remove.",
                    "No Selection",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int modelRow = weightTable.convertRowIndexToModel(viewRow);
        weightModel.removeRow(modelRow);

        String sectionId = getSelectedSectionId();
        if (sectionId != null) {
            storeWeightsForSection(sectionId);
        }
        updateTotalWeightLabel();
    }

    private void storeWeightsForSection(String sectionId) {
        if (sectionId == null) {
            return;
        }
        sectionId = sectionId.trim();
        Map<String, Double> weights = new LinkedHashMap<String, Double>();
        for (int i = 0; i < weightModel.getRowCount(); i++) {
            String comp = String.valueOf(weightModel.getValueAt(i, 0));
            double pct = Double.parseDouble(String.valueOf(weightModel.getValueAt(i, 1)));
            weights.put(comp, pct);
        }
        sectionWeights.put(sectionId, weights);
    }

    private void clearWeightsTable() {
        weightModel.setRowCount(0);
    }

    private void updateTotalWeightLabel() {
        double total = 0.0;
        for (int i = 0; i < weightModel.getRowCount(); i++) {
            try {
                total += Double.parseDouble(String.valueOf(weightModel.getValueAt(i, 1)));
            } catch (NumberFormatException ignored) {
            }
        }
        totalWeightLabel.setText("Total: " + total + "%");
    }

    private void saveScore() {
        String enrollText = enrollmentIdField.getText().trim();
        String comp = (String) componentField.getSelectedItem();
        if (comp != null)
            comp = comp.trim();
        else
            comp = "";

        String scoreText = scoreField.getText().trim();

        if (enrollText.isEmpty() || comp.isEmpty() || scoreText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enrollment ID, component and score are all required.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        long enrollId;
        double score;
        try {
            enrollId = Long.parseLong(enrollText);
            score = Double.parseDouble(scoreText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid number format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        setUiEnabled(false);
        final String finalComp = comp;
        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<ApiResponse<Void>, Void>() {
            @Override
            protected ApiResponse<Void> doInBackground() {
                // match InstructorApi.enterScore(...)
                return instructorApi.enterScore(enrollId, finalComp, score);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    JOptionPane.showMessageDialog(
                            InstructorGradeEntryPanel.this,
                            resp.isSuccess() ? "Score saved successfully." : resp.getMessage(),
                            resp.isSuccess() ? "Success" : "Error",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            InstructorGradeEntryPanel.this,
                            "Save failed: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void loadRosterForSection(String sectionId) {
        rosterModel.setRowCount(0);
        if (sectionId == null || sectionId.trim().isEmpty()) {
            rosterStatusLabel.setText("Select a section to view students.");
            return;
        }

        rosterStatusLabel.setText("Loading students...");
        setUiEnabled(false);

        SwingWorker<ApiResponse<List<Enrollment>>, Void> worker = new SwingWorker<ApiResponse<List<Enrollment>>, Void>() {
            @Override
            protected ApiResponse<List<Enrollment>> doInBackground() {
                return instructorApi.sectionEnrollments(sectionId);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<List<Enrollment>> resp = get();
                    if (resp != null && resp.isSuccess() && resp.getData() != null) {
                        for (Enrollment enrollment : resp.getData()) {
                            rosterModel.addRow(new Object[] {
                                    enrollment.getEnrollmentId(),
                                    studentName(enrollment),
                                    studentRoll(enrollment),
                                    enrollment.getStatus()
                            });
                        }
                        rosterStatusLabel.setText(
                                rosterModel.getRowCount() > 0
                                        ? rosterModel.getRowCount() + " student(s) loaded."
                                        : "No active enrollments for this section.");
                    } else {
                        rosterStatusLabel.setText(resp != null
                                ? resp.getMessage()
                                : "Failed to load students.");
                    }
                } catch (Exception e) {
                    rosterStatusLabel.setText("Error loading students: " + e.getMessage());
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void populateEnrollmentFromSelection() {
        int row = rosterTable.getSelectedRow();
        if (row == -1) {
            return;
        }
        int modelRow = rosterTable.convertRowIndexToModel(row);
        Object value = rosterModel.getValueAt(modelRow, 0);
        if (value != null) {
            enrollmentIdField.setText(String.valueOf(value));
        }
    }

    private String studentRoll(Enrollment enrollment) {
        if (enrollment != null && enrollment.getStudent() != null) {
            String roll = enrollment.getStudent().getRollNo();
            if (roll != null && !roll.isBlank()) {
                return roll.trim();
            }
        }
        return "-";
    }

    private String studentName(Enrollment enrollment) {
        if (enrollment != null && enrollment.getStudent() != null) {
            String username = enrollment.getStudent().getUsername();
            if (username != null && !username.isBlank()) {
                return username.trim();
            }
        }
        return (enrollment != null) ? "Student #" + enrollment.getStudentId() : "Unknown Student";
    }

    private void setFinalForEnrollment() {
        String enrollText = enrollmentIdField.getText().trim();
        if (enrollText.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Enter an enrollment ID first.",
                    "Input Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        long enrollId;
        try {
            enrollId = Long.parseLong(enrollText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid enrollment ID format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Optional sanity check: weights
        double total = 0.0;
        for (int i = 0; i < weightModel.getRowCount(); i++) {
            try {
                total += Double.parseDouble(String.valueOf(weightModel.getValueAt(i, 1)));
            } catch (NumberFormatException ignored) {
            }
        }
        if (total != 100.0) {
            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Total weights = " + total + "%. Do you still want to set the final grade manually?",
                    "Weights Not 100%",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
            if (choice != JOptionPane.YES_OPTION) {
                return;
            }
        }

        String input = JOptionPane.showInputDialog(
                this,
                "Enter final numeric grade for enrollment " + enrollId + ":",
                "Set Final Grade",
                JOptionPane.PLAIN_MESSAGE);
        if (input == null || input.trim().isEmpty()) {
            return;
        }

        double finalScore;
        try {
            finalScore = Double.parseDouble(input.trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid final grade format.",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        setUiEnabled(false);
        SwingWorker<ApiResponse<Void>, Void> worker = new SwingWorker<ApiResponse<Void>, Void>() {
            @Override
            protected ApiResponse<Void> doInBackground() {
                // match InstructorApi.setFinalGrade(...)
                return instructorApi.setFinalGrade(enrollId, finalScore);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<Void> resp = get();
                    JOptionPane.showMessageDialog(
                            InstructorGradeEntryPanel.this,
                            resp.isSuccess() ? "Final grade saved." : resp.getMessage(),
                            resp.isSuccess() ? "Success" : "Error",
                            resp.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(
                            InstructorGradeEntryPanel.this,
                            "Operation failed: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private void exportGrades() {
        String sectionId = getSelectedSectionId();
        if (sectionId == null) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No Section",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (rosterModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "No students to export.", "Empty Roster", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Grades as CSV");
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        setUiEnabled(false);
        File finalFile = file;

        SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                // 1. Fetch all enrollments
                ApiResponse<List<Enrollment>> enrollResp = instructorApi.sectionEnrollments(sectionId);
                if (!enrollResp.isSuccess() || enrollResp.getData() == null) {
                    throw new IOException("Failed to fetch enrollments: " + enrollResp.getMessage());
                }
                List<Enrollment> enrollments = enrollResp.getData();

                List<Map<String, Object>> rows = new ArrayList<>();
                java.util.Set<String> allComponents = new java.util.TreeSet<>();

                for (Enrollment en : enrollments) {
                    Map<String, Object> row = new java.util.HashMap<>();
                    row.put("Enrollment ID", en.getEnrollmentId());
                    row.put("Roll No", studentRoll(en));
                    row.put("Name", studentName(en));

                    ApiResponse<List<Grade>> gradesResp = gradeApi.getGradesByEnrollment(en.getEnrollmentId());
                    if (gradesResp.isSuccess() && gradesResp.getData() != null) {
                        for (Grade g : gradesResp.getData()) {
                            if (g.getComponent() != null) {
                                String comp = g.getComponent().toUpperCase();
                                allComponents.add(comp);
                                row.put(comp, g.getScore());
                            }
                            if (g.getFinalGrade() != null) {
                                row.put("FINAL GRADE", g.getFinalGrade());
                            }
                        }
                    }
                    rows.add(row);
                }

                try (PrintWriter out = new PrintWriter(new FileWriter(finalFile))) {
                    out.print("Enrollment ID,Roll No,Name");
                    for (String comp : allComponents) {
                        out.print("," + comp);
                    }
                    out.println(",FINAL GRADE");

                    for (Map<String, Object> row : rows) {
                        out.print(row.get("Enrollment ID"));
                        out.print("," + escapeCsv((String) row.get("Roll No")));
                        out.print("," + escapeCsv((String) row.get("Name")));

                        for (String comp : allComponents) {
                            Object val = row.get(comp);
                            out.print("," + (val != null ? val : ""));
                        }
                        Object finalG = row.get("FINAL GRADE");
                        out.print("," + (finalG != null ? finalG : ""));
                        out.println();
                    }
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                    JOptionPane.showMessageDialog(InstructorGradeEntryPanel.this,
                            "Grades exported successfully to:\n" + finalFile.getAbsolutePath(),
                            "Export Success", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception e) {
                    JOptionPane.showMessageDialog(InstructorGradeEntryPanel.this,
                            "Export failed: " + e.getMessage(),
                            "Export Error", JOptionPane.ERROR_MESSAGE);
                } finally {
                    setUiEnabled(true);
                }
            }
        };
        worker.execute();
    }

    private String escapeCsv(String s) {
        if (s == null)
            return "";
        if (s.contains(",") || s.contains("\"") || s.contains("\n")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
}
