package edu.univ.erp.ui.student;

import edu.univ.erp.auth.SessionContext;
import edu.univ.erp.domain.UserAccount;
import edu.univ.erp.ui.common.BaseFrame;

import javax.swing.*;
import java.awt.*;

public class StudentDashboard extends BaseFrame {

    public StudentDashboard() {
        super("Student Dashboard");
        initUi();
    }

    private void initUi() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 720);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 14));

        StudentCatalogPanel catalogPanel = new StudentCatalogPanel();
        tabs.addTab("Catalog", null, catalogPanel, "Browse available course sections");

        StudentRegistrationsPanel regPanel = new StudentRegistrationsPanel();
        tabs.addTab("My Registrations", null, regPanel, "View and drop registered sections");

        StudentGradesPanel gradesPanel = new StudentGradesPanel();
        tabs.addTab("Grades", null, gradesPanel, "View course grades");

        edu.univ.erp.ui.common.NotificationPanel notificationPanel = new edu.univ.erp.ui.common.NotificationPanel();
        tabs.addTab("Notifications", null, notificationPanel, "View system notifications");

        UserAccount current = SessionContext.getCurrentUser();
        String welcomeText = (current != null && current.getUsername() != null && !current.getUsername().isBlank())
                ? "Welcome, " + current.getUsername() + "!"
                : "Welcome, Student!";
        JLabel welcomeLabel = new JLabel(welcomeText);
        welcomeLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        welcomeLabel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(welcomeLabel, BorderLayout.NORTH);
        centerPanel.add(tabs, BorderLayout.CENTER);

        getContentPane().add(centerPanel, BorderLayout.CENTER);
    }
}
