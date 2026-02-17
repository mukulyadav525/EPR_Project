package edu.univ.erp.ui.student;

import edu.univ.erp.api.common.ApiResponse;
import edu.univ.erp.api.grade.GradeApi;
import edu.univ.erp.api.student.StudentApi;
import edu.univ.erp.domain.Enrollment;
import edu.univ.erp.domain.Grade;
import edu.univ.erp.domain.Section;

import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class StudentGradesPanel extends JPanel {

    private final StudentApi studentApi = new StudentApi();
    private final GradeApi gradeApi = new GradeApi();

    private final JTable gradesTable;
    private final GradesTableModel tableModel;
    private final JLabel statusLabel;
    private final JButton exportButton;
    private final JButton refreshButton;

    public StudentGradesPanel() {
        setLayout(new BorderLayout());

        JLabel header = new JLabel("My Course Grades", SwingConstants.LEFT);
        header.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        header.setFont(header.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        add(header, BorderLayout.NORTH);

        tableModel = new GradesTableModel(new ArrayList<StudentCourseGrade>());
        gradesTable = new JTable(tableModel);
        gradesTable.setFillsViewportHeight(true);
        gradesTable.setRowHeight(24);
        gradesTable.getTableHeader().setReorderingAllowed(false);
        gradesTable.setAutoCreateRowSorter(true);
        add(new JScrollPane(gradesTable), BorderLayout.CENTER);

        exportButton = new JButton("Export as CSV");
        exportButton.addActionListener(e -> exportToCsv());

        refreshButton = new JButton("Refresh Grades");
        refreshButton.addActionListener(e -> refreshGrades());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));
        buttonPanel.add(refreshButton);
        buttonPanel.add(exportButton);

        statusLabel = new JLabel(" ");
        statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 8, 8));

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(statusLabel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.EAST);
        add(southPanel, BorderLayout.SOUTH);

        refreshGrades();
    }

    private void setUiEnabled(boolean enabled) {
        refreshButton.setEnabled(enabled);
        exportButton.setEnabled(enabled);
        gradesTable.setEnabled(enabled);
        statusLabel.setText(enabled ? " " : "Loading grades, please wait...");
    }

    private void refreshGrades() {
        setUiEnabled(false);

        SwingWorker<List<StudentCourseGrade>, String> worker = new SwingWorker<List<StudentCourseGrade>, String>() {

            @Override
            protected List<StudentCourseGrade> doInBackground() {
                List<StudentCourseGrade> finalGradesList = new ArrayList<StudentCourseGrade>();

                ApiResponse<List<Enrollment>> enrollmentsResp = studentApi.myEnrollments();
                if (!enrollmentsResp.isSuccess()) {
                    publish("Error: " + enrollmentsResp.getMessage());
                    return finalGradesList;
                }

                List<Enrollment> enrollments = enrollmentsResp.getData();
                if (enrollments == null || enrollments.isEmpty()) {
                    publish("No registrations found.");
                    return finalGradesList;
                }

                for (Enrollment enrollment : enrollments) {
                    Section section = enrollment.getSection();
                    if (section == null) {
                        continue;
                    }

                    ApiResponse<List<Grade>> gradesResp = gradeApi.getGradesByEnrollment(enrollment.getEnrollmentId());

                    if (!gradesResp.isSuccess()) {
                        publish("Failed to load grades for " + section.getCourseCode() + ": "
                                + gradesResp.getMessage());
                        continue;
                    }

                    List<Grade> components = gradesResp.getData();
                    StudentCourseGrade courseGrade = transformGrades(
                            section.getCourseCode(),
                            section.getCourseTitle(),
                            components);
                    finalGradesList.add(courseGrade);
                }

                return finalGradesList;
            }

            @Override
            protected void process(List<String> chunks) {
                if (!chunks.isEmpty()) {
                    statusLabel.setText(chunks.get(chunks.size() - 1));
                }
            }

            @Override
            protected void done() {
                try {
                    List<StudentCourseGrade> result = get();
                    tableModel.setGrades(result);
                    if (result.isEmpty()) {
                        statusLabel.setText("No grade data available.");
                    } else {
                        statusLabel.setText(result.size() + " courses loaded.");
                    }
                } catch (InterruptedException | ExecutionException e) {
                    statusLabel.setText("A critical error occurred.");
                    JOptionPane.showMessageDialog(
                            StudentGradesPanel.this,
                            "Failed to load grades: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                } finally {
                    setUiEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private StudentCourseGrade transformGrades(String courseCode,
            String courseTitle,
            List<Grade> components) {
        double quiz = 0;
        double project = 0;
        double assignments = 0;
        double midSem = 0;
        double endSem = 0;
        Double explicitFinal = null;

        if (components != null) {
            for (Grade g : components) {
                if (g.getFinalGrade() != null) {
                    explicitFinal = g.getFinalGrade();
                }
                String comp = g.getComponent() != null
                        ? g.getComponent().toUpperCase()
                        : "";

                if ("QUIZ".equals(comp)) {
                    quiz = g.getScore();
                } else if ("PROJECT".equals(comp)) {
                    project = g.getScore();
                } else if ("ASSIGNMENTS".equals(comp)) {
                    assignments = g.getScore();
                } else if ("MID SEM".equals(comp) || "MID-SEM".equals(comp)) {
                    midSem = g.getScore();
                } else if ("END SEM".equals(comp) || "END-SEM".equals(comp)) {
                    endSem = g.getScore();
                }
            }
        }

        if (courseTitle == null) {
            courseTitle = "";
        }

        StudentCourseGrade scg = new StudentCourseGrade(
                courseCode,
                courseTitle,
                quiz,
                project,
                assignments,
                midSem,
                endSem);

        if (explicitFinal != null) {
            scg.setOverrideTotal(explicitFinal.doubleValue());
        }

        return scg;
    }

    private void exportToCsv() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(
                    this,
                    "There is no grade data to export.",
                    "Export Empty",
                    JOptionPane.WARNING_MESSAGE);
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

        try (PrintWriter out = new PrintWriter(new FileWriter(file))) {
            ApiResponse<edu.univ.erp.domain.Student> studentResp = studentApi.getStudentProfile();
            if (studentResp.isSuccess() && studentResp.getData() != null) {
                edu.univ.erp.domain.Student s = studentResp.getData();

                out.println("Roll No," + escapeCsv(s.getRollNo()));
                out.println("Program," + escapeCsv(s.getProgram()));
                out.println("Year," + s.getYear());
                out.println(); // Empty line
            }

            for (int c = 0; c < tableModel.getColumnCount(); c++) {
                if (c > 0)
                    out.print(",");
                out.print(escapeCsv(tableModel.getColumnName(c)));
            }
            out.println();

            for (int r = 0; r < tableModel.getRowCount(); r++) {
                for (int c = 0; c < tableModel.getColumnCount(); c++) {
                    if (c > 0)
                        out.print(",");
                    Object value = tableModel.getValueAt(r, c);
                    out.print(escapeCsv(value == null ? "" : value.toString()));
                }
                out.println();
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Grades exported to:\n" + file.getAbsolutePath(),
                    "Export Successful",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Failed to export CSV:\n" + ex.getMessage(),
                    "Export Error",
                    JOptionPane.ERROR_MESSAGE);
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

    private static class StudentCourseGrade {
        final String courseCode;
        final String courseTitle;
        final double quiz;
        final double project;
        final double assignments;
        final double midSem;
        final double endSem;

        private Double overrideTotal;

        StudentCourseGrade(String courseCode, String courseTitle,
                double quiz, double project, double assignments,
                double midSem, double endSem) {
            this.courseCode = courseCode;
            this.courseTitle = courseTitle;
            this.quiz = quiz;
            this.project = project;
            this.assignments = assignments;
            this.midSem = midSem;
            this.endSem = endSem;
        }

        void setOverrideTotal(double total) {
            this.overrideTotal = Double.valueOf(total);
        }

        double getTotal() {
            if (overrideTotal != null) {
                return overrideTotal.doubleValue();
            }
            return quiz + project + assignments + midSem + endSem;
        }

        String getLetterGrade() {
            double t = getTotal();
            if (t >= 90)
                return "A+";
            if (t >= 80)
                return "A";
            if (t >= 70)
                return "A-";
            if (t >= 60)
                return "B";
            if (t >= 50)
                return "B-";
            if (t >= 40)
                return "C";
            if (t >= 30)
                return "D";
            return "F";
        }
    }

    private static class GradesTableModel extends AbstractTableModel {

        private final String[] columns = {
                "Course Code", "Course Title", "Quiz", "Project",
                "Assignments", "Mid Sem", "End Sem", "Total", "Grade"
        };

        private List<StudentCourseGrade> data;

        GradesTableModel(List<StudentCourseGrade> data) {
            this.data = data;
        }

        void setGrades(List<StudentCourseGrade> newData) {
            this.data = newData;
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return data == null ? 0 : data.size();
        }

        @Override
        public int getColumnCount() {
            return columns.length;
        }

        @Override
        public String getColumnName(int c) {
            return columns[c];
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            switch (columnIndex) {
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                case 7:
                    return Double.class;
                default:
                    return String.class;
            }
        }

        @Override
        public Object getValueAt(int rowIndex, int columnIndex) {
            StudentCourseGrade g = data.get(rowIndex);
            switch (columnIndex) {
                case 0:
                    return g.courseCode;
                case 1:
                    return g.courseTitle;
                case 2:
                    return g.quiz;
                case 3:
                    return g.project;
                case 4:
                    return g.assignments;
                case 5:
                    return g.midSem;
                case 6:
                    return g.endSem;
                case 7:
                    return g.getTotal();
                case 8:
                    return g.getLetterGrade();
                default:
                    return "";
            }
        }
    }
}
