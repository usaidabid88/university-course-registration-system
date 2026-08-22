package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JToggleButton;
import javax.swing.SwingConstants;

import db.DatabaseOperations;

/**
 * Application window: header bar, sidebar navigation, card-based content
 * area and a status bar. Also owns the login state for the admin and
 * student portals and gates navigation accordingly.
 */
public class MainFrame extends JFrame {
    public static final String CARD_DASHBOARD = "Dashboard";
    public static final String CARD_STUDENTS = "Students";
    public static final String CARD_COURSES = "Courses";
    public static final String CARD_DEPARTMENTS = "Departments";
    public static final String CARD_MY_COURSES = "My Courses";

    private static final String[] NAV_CARDS = {
        CARD_DASHBOARD, CARD_STUDENTS, CARD_COURSES, CARD_DEPARTMENTS, CARD_MY_COURSES
    };

    private final DatabaseOperations databaseOperations = new DatabaseOperations();

    private CardLayout cardLayout;
    private JPanel contentHost;
    private final Map<String, JComponent> cards = new LinkedHashMap<String, JComponent>();
    private final Map<String, JToggleButton> navButtons = new LinkedHashMap<String, JToggleButton>();
    private final ButtonGroup navGroup = new ButtonGroup();

    private JLabel userStatusLabel;
    private JLabel statusLabel;
    private String currentCard = CARD_DASHBOARD;

    private boolean adminLoggedIn = false;
    private String loggedInStudentName;
    private int loggedInStudentId = -1;

    public MainFrame() {
        super("University Course Registration System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1150, 720);
        setMinimumSize(new Dimension(1000, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(buildHeader(), BorderLayout.NORTH);
        add(buildSidebar(), BorderLayout.WEST);
        add(buildContent(), BorderLayout.CENTER);
        add(buildStatusBar(), BorderLayout.SOUTH);

        showCard(CARD_DASHBOARD);
    }

    // ------------------------------------------------------------------
    // UI construction
    // ------------------------------------------------------------------

    private JComponent buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.CARD_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
            BorderFactory.createEmptyBorder(12, 18, 12, 18)
        ));

        JLabel titleLabel = new JLabel("University Course Registration System");
        titleLabel.setFont(UiTheme.FONT_TITLE);
        titleLabel.setForeground(UiTheme.ACCENT);

        userStatusLabel = new JLabel("Not signed in");
        userStatusLabel.setFont(UiTheme.FONT_BASE);

        JButton logoutButton = UiTheme.subtleButton("Logout");
        logoutButton.addActionListener(e -> handleLogout());

        JPanel rightSide = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        rightSide.setOpaque(false);
        rightSide.add(userStatusLabel);
        rightSide.add(logoutButton);

        header.add(titleLabel, BorderLayout.WEST);
        header.add(rightSide, BorderLayout.EAST);
        return header;
    }

    private JComponent buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(UiTheme.ACCENT_DARK);
        sidebar.setPreferredSize(new Dimension(215, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 14, 20, 14));

        JLabel brandLabel = new JLabel("Course Registration");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        brandLabel.setForeground(Color.WHITE);
        brandLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel brandSubLabel = new JLabel("University Portal");
        brandSubLabel.setFont(UiTheme.FONT_SMALL);
        brandSubLabel.setForeground(new Color(170, 195, 220));
        brandSubLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brandLabel);
        sidebar.add(brandSubLabel);
        sidebar.add(Box.createVerticalStrut(18));

        for (String cardName : NAV_CARDS) {
            JToggleButton navButton = createNavButton(cardName);
            navButtons.put(cardName, navButton);
            navGroup.add(navButton);
            sidebar.add(navButton);
            sidebar.add(Box.createVerticalStrut(4));
        }
        return sidebar;
    }

    private JToggleButton createNavButton(String label) {
        JToggleButton button = new JToggleButton(label);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(UiTheme.FONT_BASE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        styleNavButton(button, false);

        button.addItemListener(e -> {
            styleNavButton(button, button.isSelected());
            if (button.isSelected()) {
                requestCard(label);
            }
        });
        return button;
    }

    private void styleNavButton(JToggleButton button, boolean selected) {
        if (selected) {
            button.setBackground(UiTheme.ACCENT_HOVER);
            button.setForeground(Color.WHITE);
            button.setFont(UiTheme.FONT_BOLD);
        } else {
            button.setBackground(UiTheme.ACCENT_DARK);
            button.setForeground(UiTheme.SIDEBAR_TEXT);
            button.setFont(UiTheme.FONT_BASE);
        }
        button.setOpaque(true);
    }

    private JComponent buildContent() {
        cardLayout = new CardLayout();
        contentHost = new JPanel(cardLayout);
        contentHost.setBackground(UiTheme.PAGE_BG);

        cards.put(CARD_DASHBOARD, new DashboardPanel(this));
        cards.put(CARD_STUDENTS, new StudentsPanel(this));
        cards.put(CARD_COURSES, new CoursesPanel(this));
        cards.put(CARD_DEPARTMENTS, new DepartmentsPanel(this));
        cards.put(CARD_MY_COURSES, new StudentPortalPanel(this));

        for (String cardName : NAV_CARDS) {
            JPanel page = new JPanel(new BorderLayout());
            page.setBackground(UiTheme.PAGE_BG);
            page.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
            page.add(cards.get(cardName), BorderLayout.CENTER);
            contentHost.add(page, cardName);
        }
        return contentHost;
    }

    private JComponent buildStatusBar() {
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBackground(UiTheme.CARD_BG);
        statusBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
            BorderFactory.createEmptyBorder(8, 18, 8, 18)
        ));
        statusLabel = new JLabel("Ready.");
        statusLabel.setFont(UiTheme.FONT_SMALL);
        statusLabel.setForeground(UiTheme.TEXT_MUTED);
        statusBar.add(statusLabel, BorderLayout.WEST);
        return statusBar;
    }

    // ------------------------------------------------------------------
    // Navigation and login gating
    // ------------------------------------------------------------------

    private void requestCard(String name) {
        if (name.equals(currentCard)) {
            return;
        }
        if (!ensureAccess(name)) {
            JToggleButton previous = navButtons.get(currentCard);
            if (previous != null) {
                previous.setSelected(true);
            }
            return;
        }
        showCard(name);
    }

    private boolean ensureAccess(String name) {
        if (CARD_MY_COURSES.equals(name)) {
            if (isStudentLoggedIn()) {
                return true;
            }
            LoginDialog dialog = new LoginDialog(this, databaseOperations, LoginDialog.MODE_STUDENT);
            dialog.setVisible(true);
            if (dialog.isSucceeded()) {
                loggedInStudentId = dialog.getStudentId();
                loggedInStudentName = dialog.getUsername();
                setStatus("Student sign-in successful. Welcome, " + loggedInStudentName + ".", false);
                return true;
            }
            setStatus("Student sign-in cancelled.", true);
            return false;
        }

        if (CARD_STUDENTS.equals(name) || CARD_COURSES.equals(name) || CARD_DEPARTMENTS.equals(name)) {
            if (adminLoggedIn) {
                return true;
            }
            LoginDialog dialog = new LoginDialog(this, databaseOperations, LoginDialog.MODE_ADMIN);
            dialog.setVisible(true);
            if (dialog.isSucceeded()) {
                adminLoggedIn = true;
                setStatus("Admin sign-in successful.", false);
                return true;
            }
            setStatus("Admin sign-in cancelled.", true);
            return false;
        }

        return true;
    }

    private void showCard(String name) {
        currentCard = name;
        cardLayout.show(contentHost, name);

        JToggleButton button = navButtons.get(name);
        if (button != null && !button.isSelected()) {
            button.setSelected(true);
        }

        JComponent card = cards.get(name);
        if (card instanceof Refreshable) {
            ((Refreshable) card).refresh();
        }
        updateUserStatus();
    }

    private void handleLogout() {
        if (isStudentLoggedIn()) {
            loggedInStudentId = -1;
            loggedInStudentName = null;
            setStatus("Student session ended.", false);
            showCard(CARD_DASHBOARD);
        } else if (adminLoggedIn) {
            adminLoggedIn = false;
            setStatus("Admin session ended.", false);
            showCard(CARD_DASHBOARD);
        } else {
            setStatus("No active session to log out from.", true);
        }
        updateUserStatus();
    }

    private void updateUserStatus() {
        if (adminLoggedIn) {
            userStatusLabel.setText("Signed in as Administrator");
            userStatusLabel.setForeground(UiTheme.SUCCESS);
        } else if (isStudentLoggedIn()) {
            userStatusLabel.setText("Signed in as " + loggedInStudentName
                + " (Student ID " + loggedInStudentId + ")");
            userStatusLabel.setForeground(UiTheme.SUCCESS);
        } else {
            userStatusLabel.setText("Not signed in");
            userStatusLabel.setForeground(UiTheme.TEXT_MUTED);
        }
    }

    // ------------------------------------------------------------------
    // API used by the content panels
    // ------------------------------------------------------------------

    public DatabaseOperations db() {
        return databaseOperations;
    }

    public boolean isAdminLoggedIn() {
        return adminLoggedIn;
    }

    public boolean isStudentLoggedIn() {
        return loggedInStudentId != -1;
    }

    public int getLoggedInStudentId() {
        return loggedInStudentId;
    }

    public String getLoggedInStudentName() {
        return loggedInStudentName;
    }

    public void setStatus(String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setForeground(isError ? UiTheme.DANGER : UiTheme.SUCCESS);
    }
}
