package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

import model.Department;
import model.Student;

/**
 * Admin view: students with their department names, add/edit/delete.
 */
public class StudentsPanel extends JPanel implements Refreshable {
    private final MainFrame frame;

    private DefaultTableModel tableModel;
    private JTable table;
    private List<Student> students;

    public StudentsPanel(MainFrame frame) {
        super(new BorderLayout(0, 12));
        this.frame = frame;
        buildUi();
    }

    private void buildUi() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        JButton addButton = UiTheme.primaryButton("Add Student");
        addButton.addActionListener(e -> addStudent());

        JButton editButton = UiTheme.subtleButton("Edit");
        editButton.addActionListener(e -> editSelected());

        JButton deleteButton = UiTheme.dangerButton("Delete");
        deleteButton.addActionListener(e -> deleteSelected());

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Full Name", "Email", "Department"}, 0) {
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

    private Student selectedStudent() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int studentId = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Student student : students) {
            if (student.getStudentId() == studentId) {
                return student;
            }
        }
        return null;
    }

    private void addStudent() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        List<Department> departments = frame.db().getAllDepartments();

        StudentDialog dialog = new StudentDialog(owner, null, departments);
        dialog.setVisible(true);
        if (!dialog.isSucceeded()) {
            return;
        }

        Student student = new Student(0, dialog.getFullName(), dialog.getEmail(), dialog.getDepartmentId());
        boolean success = frame.db().addStudent(student, dialog.getUsername(), dialog.getPassword());
        if (success) {
            frame.setStatus("Student added successfully.", false);
        } else {
            frame.setStatus("Failed to add student. Email or username may already exist.", true);
        }
        refresh();
    }

    private void editSelected() {
        Student selected = selectedStudent();
        if (selected == null) {
            frame.setStatus("Select a student row to edit first.", true);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        List<Department> departments = frame.db().getAllDepartments();

        StudentDialog dialog = new StudentDialog(owner, selected, departments);
        dialog.setVisible(true);
        if (!dialog.isSucceeded()) {
            return;
        }

        selected.setFullName(dialog.getFullName());
        selected.setEmail(dialog.getEmail());
        selected.setDepartmentId(dialog.getDepartmentId());

        boolean success = frame.db().updateStudent(selected);
        if (success) {
            frame.setStatus("Student updated successfully.", false);
        } else {
            frame.setStatus("Failed to update student. The email may already exist.", true);
        }
        refresh();
    }

    private void deleteSelected() {
        Student selected = selectedStudent();
        if (selected == null) {
            frame.setStatus("Select a student row to delete first.", true);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Delete \"" + selected.getFullName() + "\"?\n\n"
                + "Their login account and enrollments will also be removed.",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = frame.db().deleteStudent(selected.getStudentId());
        if (success) {
            frame.setStatus("Student deleted along with login account and enrollments.", false);
        } else {
            frame.setStatus("Failed to delete student.", true);
        }
        refresh();
    }

    @Override
    public void refresh() {
        students = frame.db().getAllStudents();
        tableModel.setRowCount(0);
        for (Student student : students) {
            String departmentDisplay = student.getDepartmentName() != null
                ? student.getDepartmentName()
                : "-";
            tableModel.addRow(new Object[]{
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                departmentDisplay
            });
        }
    }
}
