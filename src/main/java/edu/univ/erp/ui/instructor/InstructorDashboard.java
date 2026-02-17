package edu.univ.erp.ui.instructor;

import edu.univ.erp.ui.common.BaseFrame;

import javax.swing.*;
import java.awt.BorderLayout;

public class InstructorDashboard extends BaseFrame {

    public InstructorDashboard() {
        super("Instructor Dashboard");
        initUi();
    }

    private void initUi() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("My Sections", new InstructorSectionsPanel());
        tabs.addTab("Grade Entry", new InstructorGradeEntryPanel());
        tabs.addTab("Stats", new InstructorStatsPanel());

        edu.univ.erp.ui.common.NotificationPanel notificationPanel = new edu.univ.erp.ui.common.NotificationPanel();
        tabs.addTab("🔔 Notifications", null, notificationPanel, "View system notifications");

        getContentPane().add(tabs, BorderLayout.CENTER);
    }
}
