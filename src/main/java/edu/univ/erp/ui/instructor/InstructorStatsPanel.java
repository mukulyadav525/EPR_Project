package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.instructor.InstructorApi;
import edu.univ.erp.domain.Section;
import edu.univ.erp.domain.SectionStats;

import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.IOException;

public class InstructorStatsPanel extends JPanel {

    private final InstructorApi instructorApi = new InstructorApi();

    private final JComboBox<Section> sectionComboBox;
    private final JLabel summaryLabel;
    private final JLabel avgLabel;
    private final JLabel countLabel;
    private final JButton refreshSectionsButton;
    private final JButton exportStatsButton;

    public InstructorStatsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Class Statistics");
        titleLabel.setFont(titleLabel.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        headerPanel.add(titleLabel, BorderLayout.NORTH);

        JLabel hintLabel = new JLabel(
                "<html><i>Select one of your sections to view summary and grade distribution.</i></html>");
        hintLabel.setFont(hintLabel.getFont().deriveFont(java.awt.Font.PLAIN, 11f));
        headerPanel.add(hintLabel, BorderLayout.SOUTH);

        add(headerPanel, BorderLayout.NORTH);

        JPanel controlsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        controlsPanel.add(new JLabel("Section:"));

        sectionComboBox = new JComboBox<Section>();
        sectionComboBox.addActionListener(e -> loadStatsForSelectedSection());

        sectionComboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Section) {
                    Section s = (Section) value;
                    String text = s.getCourseCode();
                    if (s.getSemester() != null && !s.getSemester().isBlank()) {
                        text += " (" + s.getSemester() + " " + s.getYear() + ")";
                    }
                    setText(text);
                }
                return this;
            }
        });

        controlsPanel.add(sectionComboBox);

        refreshSectionsButton = new JButton("Refresh Sections");
        refreshSectionsButton.addActionListener(e -> loadSections());
        controlsPanel.add(refreshSectionsButton);

        exportStatsButton = new JButton("Export Stats");
        exportStatsButton.addActionListener(e -> exportStats());
        controlsPanel.add(exportStatsButton);

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(java.awt.Font.PLAIN, 11f));

        JPanel topWrapper = new JPanel(new BorderLayout());
        topWrapper.add(controlsPanel, BorderLayout.WEST);
        topWrapper.add(summaryLabel, BorderLayout.SOUTH);
        add(topWrapper, BorderLayout.BEFORE_FIRST_LINE);

        JPanel centerPanel = new JPanel(new BorderLayout(8, 8));

        JPanel summaryPanel = new JPanel(new GridLayout(0, 2, 6, 4));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Summary"));

        avgLabel = new JLabel("-");
        countLabel = new JLabel("-");

        summaryPanel.add(new JLabel("Class Average:"));
        summaryPanel.add(avgLabel);
        summaryPanel.add(new JLabel("Enrolled Students:"));
        summaryPanel.add(countLabel);

        centerPanel.add(summaryPanel, BorderLayout.NORTH);

        add(centerPanel, BorderLayout.CENTER);

        loadSections();
    }

    private void updateUiEnabled(boolean enabled) {
        sectionComboBox.setEnabled(enabled);
        refreshSectionsButton.setEnabled(enabled);
        exportStatsButton.setEnabled(enabled);
    }

    private void loadSections() {
        updateUiEnabled(false);
        summaryLabel.setText("Loading sections...");
        sectionComboBox.removeAllItems();
        clearStats();

        SwingWorker<ApiResponse<List<Section>>, Void> worker = new SwingWorker<ApiResponse<List<Section>>, Void>() {
            @Override
            protected ApiResponse<List<Section>> doInBackground() {
                return instructorApi.mySections();
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<List<Section>> response = get();
                    if (!response.isSuccess()) {
                        summaryLabel.setText("Unable to load sections.");
                        JOptionPane.showMessageDialog(
                                InstructorStatsPanel.this,
                                response.getMessage(),
                                "Error Loading Sections",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    List<Section> sections = response.getData();
                    if (sections == null || sections.isEmpty()) {
                        summaryLabel.setText("No sections assigned to you.");
                        return;
                    }

                    for (Section s : sections) {
                        sectionComboBox.addItem(s);
                    }
                    summaryLabel.setText(sections.size() + " section(s) available.");

                    if (sectionComboBox.getItemCount() > 0) {
                        sectionComboBox.setSelectedIndex(0);
                    }

                } catch (InterruptedException | ExecutionException e) {
                    summaryLabel.setText("Error loading sections.");
                    JOptionPane.showMessageDialog(
                            InstructorStatsPanel.this,
                            "Failed to load sections: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    updateUiEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void loadStatsForSelectedSection() {
        Object selected = sectionComboBox.getSelectedItem();
        if (!(selected instanceof Section)) {
            clearStats();
            return;
        }

        Section section = (Section) selected;
        String sectionId = section.getSectionId();
        if (sectionId == null || sectionId.trim().isEmpty()) {
            clearStats();
            return;
        }
        final String targetSectionId = sectionId.trim();

        updateUiEnabled(false);
        clearStats();
        summaryLabel.setText("Loading statistics for section " + targetSectionId + "...");

        SwingWorker<ApiResponse<SectionStats>, Void> worker = new SwingWorker<ApiResponse<SectionStats>, Void>() {
            @Override
            protected ApiResponse<SectionStats> doInBackground() {
                return instructorApi.sectionStats(targetSectionId);
            }

            @Override
            protected void done() {
                try {
                    ApiResponse<SectionStats> response = get();

                    if (!response.isSuccess()) {
                        summaryLabel.setText("Unable to load statistics.");
                        JOptionPane.showMessageDialog(
                                InstructorStatsPanel.this,
                                response.getMessage(),
                                "Error Loading Statistics",
                                JOptionPane.ERROR_MESSAGE);
                        return;
                    }

                    SectionStats stats = response.getData();
                    if (stats == null) {
                        summaryLabel.setText("No statistics available for this section.");
                        return;
                    }

                    avgLabel.setText(formatDouble(stats.getAverage()));
                    countLabel.setText(String.valueOf(stats.getStudentCount()));

                    summaryLabel.setText("Statistics loaded for section " + targetSectionId + ".");

                } catch (InterruptedException | ExecutionException e) {
                    summaryLabel.setText("Error loading statistics.");
                    JOptionPane.showMessageDialog(
                            InstructorStatsPanel.this,
                            "Failed to load statistics: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    updateUiEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void clearStats() {
        avgLabel.setText("-");
        countLabel.setText("-");
    }

    private String formatDouble(double value) {
        if (Double.isNaN(value)) {
            return "-";
        }
        return String.format("%.2f", value);
    }

    private void exportStats() {
        Object selected = sectionComboBox.getSelectedItem();
        if (!(selected instanceof Section)) {
            JOptionPane.showMessageDialog(this, "Please select a section first.", "No Section",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        Section section = (Section) selected;

        if (avgLabel.getText().equals("-")) {
            JOptionPane.showMessageDialog(this, "No statistics loaded to export.", "No Data",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save Statistics as CSV");
        int result = chooser.showSaveDialog(this);
        if (result != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getParentFile(), file.getName() + ".csv");
        }

        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            out.println("Section Statistics Export");
            out.println("Course," + escapeCsv(section.getCourseCode()));
            out.println("Semester," + escapeCsv(section.getSemester() + " " + section.getYear()));
            out.println();

            out.println("Summary");
            out.println("Metric,Value");
            out.println("Class Average," + avgLabel.getText());
            out.println("Enrolled Students," + countLabel.getText());

            JOptionPane.showMessageDialog(this,
                    "Statistics exported to:\n" + file.getAbsolutePath(),
                    "Export Success", JOptionPane.INFORMATION_MESSAGE);

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                    "Failed to export statistics:\n" + ex.getMessage(),
                    "Export Error", JOptionPane.ERROR_MESSAGE);
        }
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
