package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import model.Course;

/**
 * Student view: enroll via a course dropdown, drop a selected enrollment,
 * search courses, and see enrolled courses at a glance.
 */
public class StudentPortalPanel extends JPanel implements Refreshable {
    private final MainFrame frame;

    private JComboBox<Course> courseCombo;
    private JButton enrollButton;
    private JButton dropButton;
    private JTextField searchField;

    private DefaultTableModel myCoursesModel;
    private DefaultTableModel searchModel;
    private JTable myCoursesTable;

    private List<Course> myCourses = new ArrayList<Course>();

    public StudentPortalPanel(MainFrame frame) {
        super(new BorderLayout(0, 12));
        this.frame = frame;
        buildUi();
    }

    private void buildUi() {
        JPanel enrollRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        enrollRow.setOpaque(false);

        courseCombo = new JComboBox<Course>();
        enrollButton = UiTheme.primaryButton("Enroll in Selected Course");
        enrollButton.addActionListener(e -> enrollInSelected());
        dropButton = UiTheme.dangerButton("Drop Selected");
        dropButton.addActionListener(e -> dropSelected());

        enrollRow.add(new JLabel("Available courses:"));
        enrollRow.add(courseCombo);
        enrollRow.add(enrollButton);
        enrollRow.add(dropButton);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        searchField = new JTextField(24);
        JButton searchButton = UiTheme.subtleButton("Search Courses");
        searchButton.addActionListener(e -> runSearch());

        searchRow.add(new JLabel("Search by code or name:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);

        JPanel controlsPanel = new JPanel();
        controlsPanel.setOpaque(false);
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.add(enrollRow);
        controlsPanel.add(Box.createVerticalStrut(6));
        controlsPanel.add(searchRow);
        add(controlsPanel, BorderLayout.NORTH);

        myCoursesModel = new DefaultTableModel(new Object[]{"ID", "Code", "Course Name", "Department"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        myCoursesTable = new JTable(myCoursesModel);
        myCoursesTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(myCoursesTable);
        JScrollPane myCoursesScroll = new JScrollPane(myCoursesTable);
        myCoursesScroll.setBorder(BorderFactory.createTitledBorder("My Enrolled Courses"));

        searchModel = new DefaultTableModel(new Object[]{"ID", "Code", "Course Name", "Department"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable searchTable = new JTable(searchModel);
        searchTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(searchTable);
        JScrollPane searchScroll = new JScrollPane(searchTable);
        searchScroll.setBorder(BorderFactory.createTitledBorder("Search Results"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, myCoursesScroll, searchScroll);
        splitPane.setResizeWeight(0.55);
        splitPane.setDividerSize(6);
        splitPane.setBorder(null);
        add(splitPane, BorderLayout.CENTER);
    }

    private Course selectedMyCourse() {
        int viewRow = myCoursesTable.getSelectedRow();
        if (viewRow == -1) {
            return null;
        }
        int modelRow = myCoursesTable.convertRowIndexToModel(viewRow);
        int courseId = (Integer) myCoursesModel.getValueAt(modelRow, 0);
        for (Course course : myCourses) {
            if (course.getCourseId() == courseId) {
                return course;
            }
        }
        return null;
    }

    private void enrollInSelected() {
        if (!frame.isStudentLoggedIn()) {
            frame.setStatus("Sign in as a student first.", true);
            return;
        }

        Course selected = (Course) courseCombo.getSelectedItem();
        if (selected == null) {
            frame.setStatus("There is no course available to enroll in.", true);
            return;
        }

        String result = frame.db().enrollStudentInCourse(frame.getLoggedInStudentId(), selected.getCourseId());
        boolean success = "Enrollment successful.".equals(result);
        frame.setStatus(result + " (" + selected.getCourseCode() + ")", !success);
        refresh();
    }

    private void dropSelected() {
        if (!frame.isStudentLoggedIn()) {
            frame.setStatus("Sign in as a student first.", true);
            return;
        }

        Course selected = selectedMyCourse();
        if (selected == null) {
            frame.setStatus("Select an enrolled course row to drop first.", true);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Drop \"" + selected.getCourseCode() + " - " + selected.getCourseName() + "\"?",
            "Confirm Drop",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = frame.db().dropEnrollment(frame.getLoggedInStudentId(), selected.getCourseId());
        if (success) {
            frame.setStatus("Dropped " + selected.getCourseCode() + " successfully.", false);
        } else {
            frame.setStatus("Failed to drop the course.", true);
        }
        refresh();
    }

    private void runSearch() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            frame.setStatus("Type a keyword to search courses.", true);
            return;
        }

        List<Course> results = frame.db().searchCourses(keyword);
        fillCourseTable(searchModel, results);
        frame.setStatus(results.size() + " course(s) matched \"" + keyword + "\".", false);
    }

    private static void fillCourseTable(DefaultTableModel model, List<Course> courses) {
        model.setRowCount(0);
        for (Course course : courses) {
            String departmentDisplay = course.getDepartmentName() != null
                ? course.getDepartmentName()
                : "-";
            model.addRow(new Object[]{
                course.getCourseId(),
                course.getCourseCode(),
                course.getCourseName(),
                departmentDisplay
            });
        }
    }

    @Override
    public void refresh() {
        boolean loggedIn = frame.isStudentLoggedIn();
        courseCombo.setEnabled(loggedIn);
        enrollButton.setEnabled(loggedIn);
        dropButton.setEnabled(loggedIn);
        searchField.setEnabled(loggedIn);

        if (!loggedIn) {
            myCoursesModel.setRowCount(0);
            searchModel.setRowCount(0);
            return;
        }

        // Reload enrollments and offer only courses not already taken.
        myCourses = frame.db().getEnrolledCoursesByStudent(frame.getLoggedInStudentId());
        fillCourseTable(myCoursesModel, myCourses);

        List<Course> allCourses = frame.db().getAllCourses();
        List<Course> available = new ArrayList<Course>();
        for (Course course : allCourses) {
            boolean alreadyEnrolled = false;
            for (Course enrolled : myCourses) {
                if (enrolled.getCourseId() == course.getCourseId()) {
                    alreadyEnrolled = true;
                    break;
                }
            }
            if (!alreadyEnrolled) {
                available.add(course);
            }
        }

        courseCombo.removeAllItems();
        for (Course course : available) {
            courseCombo.addItem(course);
        }
    }
}
