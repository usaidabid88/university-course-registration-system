package ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * Landing view: welcome banner plus live record counts for the four tables.
 */
public class DashboardPanel extends JPanel implements Refreshable {
    private final MainFrame frame;

    private JLabel welcomeHeading;
    private JLabel welcomeSubLabel;

    private JLabel studentsValueLabel;
    private JLabel coursesValueLabel;
    private JLabel departmentsValueLabel;
    private JLabel enrollmentsValueLabel;

    public DashboardPanel(MainFrame frame) {
        super(new BorderLayout(0, 16));
        this.frame = frame;
        buildUi();
    }

    private void buildUi() {
        JPanel banner = UiTheme.card();
        banner.setLayout(new BorderLayout());

        welcomeHeading = new JLabel("Welcome");
        welcomeHeading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeHeading.setForeground(UiTheme.ACCENT);

        welcomeSubLabel = new JLabel("Manage departments, students, courses and enrollments.");
        welcomeSubLabel.setFont(UiTheme.FONT_BASE);
        welcomeSubLabel.setForeground(UiTheme.TEXT_MUTED);

        JPanel bannerTextPanel = new JPanel();
        bannerTextPanel.setOpaque(false);
        bannerTextPanel.setLayout(new BoxLayout(bannerTextPanel, BoxLayout.Y_AXIS));
        bannerTextPanel.add(welcomeHeading);
        bannerTextPanel.add(Box.createVerticalStrut(4));
        bannerTextPanel.add(welcomeSubLabel);
        banner.add(bannerTextPanel, BorderLayout.CENTER);
        add(banner, BorderLayout.NORTH);

        JPanel statsRow = new JPanel(new GridLayout(1, 4, 16, 0));
        statsRow.setOpaque(false);
        statsRow.add(createStatCard("Students", "Registered in the university"));
        statsRow.add(createStatCard("Courses", "Offered this session"));
        statsRow.add(createStatCard("Departments", "Academic units"));
        statsRow.add(createStatCard("Enrollments", "Active course registrations"));

        JPanel statsHost = new JPanel(new BorderLayout());
        statsHost.setOpaque(false);
        statsHost.add(statsRow, BorderLayout.NORTH);
        add(statsHost, BorderLayout.CENTER);
    }

    private JPanel createStatCard(String title, String caption) {
        JPanel card = UiTheme.card();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel valueLabel = new JLabel("0");
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        valueLabel.setForeground(UiTheme.ACCENT);
        valueLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(UiTheme.FONT_HEADING);
        titleLabel.setForeground(UiTheme.TEXT_DARK);
        titleLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        JLabel captionLabel = new JLabel(caption);
        captionLabel.setFont(UiTheme.FONT_SMALL);
        captionLabel.setForeground(UiTheme.TEXT_MUTED);
        captionLabel.setAlignmentX(java.awt.Component.LEFT_ALIGNMENT);

        // Keep the value labels reachable so refresh() can update them.
        if ("Students".equals(title)) {
            studentsValueLabel = valueLabel;
        } else if ("Courses".equals(title)) {
            coursesValueLabel = valueLabel;
        } else if ("Departments".equals(title)) {
            departmentsValueLabel = valueLabel;
        } else if ("Enrollments".equals(title)) {
            enrollmentsValueLabel = valueLabel;
        }

        card.add(valueLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(titleLabel);
        card.add(Box.createVerticalStrut(2));
        card.add(captionLabel);
        card.setPreferredSize(new Dimension(200, 120));
        return card;
    }

    @Override
    public void refresh() {
        studentsValueLabel.setText(String.valueOf(frame.db().getStudentCount()));
        coursesValueLabel.setText(String.valueOf(frame.db().getCourseCount()));
        departmentsValueLabel.setText(String.valueOf(frame.db().getDepartmentCount()));
        enrollmentsValueLabel.setText(String.valueOf(frame.db().getEnrollmentCount()));

        if (frame.isAdminLoggedIn()) {
            welcomeHeading.setText("Administrator Dashboard");
            welcomeSubLabel.setText("Use the sidebar to manage departments, students and courses.");
        } else if (frame.isStudentLoggedIn()) {
            welcomeHeading.setText("Welcome back, " + frame.getLoggedInStudentName());
            welcomeSubLabel.setText("Open My Courses from the sidebar to enroll or drop courses.");
        } else {
            welcomeHeading.setText("Welcome");
            welcomeSubLabel.setText("Sign in as admin or student to get started.");
        }
    }
}
