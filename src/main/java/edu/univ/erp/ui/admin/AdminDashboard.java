package edu.univ.erp.ui.admin;

import edu.univ.erp.ui.common.BaseFrame;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends BaseFrame {

    public AdminDashboard() {
        super("Admin Dashboard");
        initUi();
    }

    private void initUi() {
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Users", new AdminUsersPanel());
        tabs.addTab("Courses", new AdminCoursesPanel());
        tabs.addTab("Sections", new AdminSectionsPanel());
        tabs.addTab("Assign Instructor", new AdminAssignInstructorPanel());
        tabs.addTab("Maintenance", new AdminMaintenancePanel());

        getContentPane().add(tabs, BorderLayout.CENTER);
    }
}
