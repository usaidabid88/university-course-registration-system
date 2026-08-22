package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import model.Course;

/**
 * Admin view: courses with department names, add/edit/delete and keyword search.
 */
public class CoursesPanel extends JPanel implements Refreshable {
    private final MainFrame frame;

    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public CoursesPanel(MainFrame frame) {
        super(new BorderLayout(0, 12));
        this.frame = frame;
        buildUi();
    }

    private void buildUi() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        JButton addButton = UiTheme.primaryButton("Add Course");
        addButton.addActionListener(e -> addCourse());

        JButton editButton = UiTheme.subtleButton("Edit");
        editButton.addActionListener(e -> editSelected());

        JButton deleteButton = UiTheme.dangerButton("Delete");
        deleteButton.addActionListener(e -> deleteSelected());

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchField = new JTextField(24);
        JButton searchButton = UiTheme.subtleButton("Search");
        searchButton.addActionListener(e -> runSearch());
        JButton clearButton = UiTheme.subtleButton("Clear Search");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            refresh();
        });
        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(clearButton);

        JPanel northPanel = new JPanel();
        northPanel.setOpaque(false);
        northPanel.setLayout(new javax.swing.BoxLayout(northPanel, javax.swing.BoxLayout.Y_AXIS));
        northPanel.add(toolbar);
        northPanel.add(searchPanel);
        add(northPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Code", "Course Name", "Department"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        UiTheme.styleTable(table);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    editSelected();
                }
            }
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    private Course selectedCourse() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int courseId = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Course course : currentRows()) {
            if (course.getCourseId() == courseId) {
                return course;
            }
        }
        return null;
    }

    /** The rows currently shown: either search results or the full list. */
    private List<Course> currentRows() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            return frame.db().getAllCourses();
        }
        return frame.db().searchCourses(keyword);
    }

    private void reloadTable() {
        tableModel.setRowCount(0);
        for (Course course : currentRows()) {
            String departmentDisplay = course.getDepartmentName() != null
                ? course.getDepartmentName()
                : "-";
            tableModel.addRow(new Object[]{
                course.getCourseId(),
                course.getCourseCode(),
                course.getCourseName(),
                departmentDisplay
            });
        }
    }

    private void runSearch() {
        if (searchField.getText().trim().isEmpty()) {
            frame.setStatus("Type a keyword to search, or use Clear Search.", true);
            return;
        }
        reloadTable();
        frame.setStatus(tableModel.getRowCount() + " course(s) matched the search.", false);
    }

    private void addCourse() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        CourseDialog dialog = new CourseDialog(owner, null, frame.db().getAllDepartments());
        dialog.setVisible(true);
        if (!dialog.isSucceeded()) {
            return;
        }

        Course course = new Course(0, dialog.getCourseCode(), dialog.getCourseName(), dialog.getDepartmentId());
        boolean success = frame.db().addCourse(course);
        if (success) {
            frame.setStatus("Course added successfully.", false);
        } else {
            frame.setStatus("Failed to add course. The course code may already exist.", true);
        }
        refresh();
    }

    private void editSelected() {
        Course selected = selectedCourse();
        if (selected == null) {
            frame.setStatus("Select a course row to edit first.", true);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        CourseDialog dialog = new CourseDialog(owner, selected, frame.db().getAllDepartments());
        dialog.setVisible(true);
        if (!dialog.isSucceeded()) {
            return;
        }

        selected.setCourseCode(dialog.getCourseCode());
        selected.setCourseName(dialog.getCourseName());
        selected.setDepartmentId(dialog.getDepartmentId());

        boolean success = frame.db().updateCourse(selected);
        if (success) {
            frame.setStatus("Course updated successfully.", false);
        } else {
            frame.setStatus("Failed to update course. The code may already exist.", true);
        }
        refresh();
    }

    private void deleteSelected() {
        Course selected = selectedCourse();
        if (selected == null) {
            frame.setStatus("Select a course row to delete first.", true);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Delete \"" + selected.getCourseCode() + " - " + selected.getCourseName() + "\"?\n\n"
                + "All enrollments in this course will also be removed.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = frame.db().deleteCourse(selected.getCourseId());
        if (success) {
            frame.setStatus("Course deleted along with its enrollments.", false);
        } else {
            frame.setStatus("Failed to delete course.", true);
        }
        refresh();
    }

    @Override
    public void refresh() {
        // Keep any active search term when refreshing.
        reloadTable();
    }
}
