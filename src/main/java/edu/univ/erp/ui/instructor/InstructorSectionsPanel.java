package edu.univ.erp.ui.instructor;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.instructor.InstructorApi;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class InstructorSectionsPanel extends JPanel {

    private final InstructorApi instructorApi = new InstructorApi();

    private JTable sectionsTable;
    private DefaultTableModel sectionsTableModel;
    private JLabel summaryLabel;
    private JButton viewDetailsButton;
    private JButton refreshButton;

    public InstructorSectionsPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        initHeader();
        sectionsTableModel = createTableModel();
        sectionsTable = createTable();
        add(new JScrollPane(sectionsTable), BorderLayout.CENTER);
        add(createFooter(), BorderLayout.SOUTH);

        loadSections();
    }

    private void initHeader() {
        JPanel headerPanel = new JPanel(new BorderLayout());

        JLabel headerTitle = new JLabel("My Sections");
        headerTitle.setFont(headerTitle.getFont().deriveFont(Font.BOLD, 16f));

        JLabel headerDesc = new JLabel(
                "<html>Sections currently assigned to you this academic term.</html>"
        );
        headerDesc.setFont(headerDesc.getFont().deriveFont(Font.PLAIN, 11f));

        headerPanel.add(headerTitle, BorderLayout.NORTH);
        headerPanel.add(headerDesc, BorderLayout.SOUTH);
        add(headerPanel, BorderLayout.NORTH);
    }

    private DefaultTableModel createTableModel() {
        return new DefaultTableModel(
                new Object[]{
                        "Section ID",
                        "Course Code",
                        "Course Title",
                        "Credits",
                        "Day / Time",
                        "Room",
                        "Capacity"
                },
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JTable createTable() {
        JTable table = new JTable(sectionsTableModel);
        table.setFillsViewportHeight(true);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(sectionsTableModel);
        table.setRowSorter(sorter);

        table.getColumnModel().getColumn(0).setPreferredWidth(80);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setPreferredWidth(160);
        table.getColumnModel().getColumn(5).setPreferredWidth(80);
        table.getColumnModel().getColumn(6).setPreferredWidth(70);

        table.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 2 && table.getSelectedRow() != -1) {
                    openSelectedSectionDetails();
                }
            }
        });

        return table;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout(5, 5));

        summaryLabel = new JLabel(" ");
        summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.PLAIN, 11f));
        footer.add(summaryLabel, BorderLayout.CENTER);

        refreshButton = new JButton("Refresh");
        viewDetailsButton = new JButton("View Details");

        refreshButton.addActionListener(e -> loadSections());
        viewDetailsButton.addActionListener(e -> openSelectedSectionDetails());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        btnPanel.add(viewDetailsButton);
        btnPanel.add(refreshButton);

        footer.add(btnPanel, BorderLayout.EAST);

        return footer;
    }

    private void updateUiEnabled(boolean flag) {
        sectionsTable.setEnabled(flag);
        viewDetailsButton.setEnabled(flag);
        refreshButton.setEnabled(flag);
    }

    private void loadSections() {
        updateUiEnabled(false);
        sectionsTableModel.setRowCount(0);
        summaryLabel.setText("Loading assigned sections...");

        SwingWorker<ApiResponse<List<Section>>, Void> worker =
                new SwingWorker<ApiResponse<List<Section>>, Void>() {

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
                                        InstructorSectionsPanel.this,
                                        response.getMessage(),
                                        "Load Error",
                                        JOptionPane.ERROR_MESSAGE
                                );
                                return;
                            }

                            List<Section> sections = response.getData();

                            if (sections == null || sections.isEmpty()) {
                                summaryLabel.setText("No sections assigned to you.");
                                return;
                            }

                            for (Section s : sections) {
                                sectionsTableModel.addRow(new Object[]{
                                        s.getSectionId(),
                                        safe(s.getCourseCode()),
                                        "N/A",
                                        "N/A",
                                        safe(s.getDayTime()),
                                        safe(s.getRoom()),
                                        s.getCapacity()
                                });
                            }

                            summaryLabel.setText(sections.size() + " section(s) loaded.");

                        } catch (InterruptedException | ExecutionException e) {
                            summaryLabel.setText("Error loading data.");
                            JOptionPane.showMessageDialog(
                                    InstructorSectionsPanel.this,
                                    "Unexpected error: " + e.getMessage(),
                                    "Error",
                                    JOptionPane.ERROR_MESSAGE
                            );
                        } finally {
                            updateUiEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void openSelectedSectionDetails() {
        int selectedViewRow = sectionsTable.getSelectedRow();
        if (selectedViewRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select a section first.",
                    "No Selection",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int modelRow = sectionsTable.convertRowIndexToModel(selectedViewRow);

        String sectionId = String.valueOf(sectionsTableModel.getValueAt(modelRow, 0));
        String courseCode = safe((String) sectionsTableModel.getValueAt(modelRow, 1));
        String title = safe((String) sectionsTableModel.getValueAt(modelRow, 2));
        String credits = safe((String) sectionsTableModel.getValueAt(modelRow, 3));
        String dayTime = safe((String) sectionsTableModel.getValueAt(modelRow, 4));
        String room = safe((String) sectionsTableModel.getValueAt(modelRow, 5));
        String capacity = String.valueOf(sectionsTableModel.getValueAt(modelRow, 6));

        StringBuilder details = new StringBuilder();
        details.append("Section ID: ").append(sectionId)
                .append("\nCourse Code: ").append(courseCode)
                .append("\nTitle: ").append(title)
                .append("\nCredits: ").append(credits)
                .append("\nSchedule: ").append(dayTime)
                .append("\nRoom: ").append(room)
                .append("\nCapacity: ").append(capacity);

        JOptionPane.showMessageDialog(
                this,
                details.toString(),
                "Section Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    private String safe(String val) {
        return (val == null || val.isBlank()) ? "N/A" : val;
    }
}
