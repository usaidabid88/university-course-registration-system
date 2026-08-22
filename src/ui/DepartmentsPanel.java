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

/**
 * Admin view: list departments in a table, add/edit via a dialog,
 * delete with confirmation.
 */
public class DepartmentsPanel extends JPanel implements Refreshable {
    private final MainFrame frame;

    private DefaultTableModel tableModel;
    private JTable table;
    private List<Department> departments;

    public DepartmentsPanel(MainFrame frame) {
        super(new BorderLayout(0, 12));
        this.frame = frame;
        buildUi();
    }

    private void buildUi() {
        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        toolbar.setOpaque(false);

        JButton addButton = UiTheme.primaryButton("Add Department");
        addButton.addActionListener(e -> addDepartment());

        JButton editButton = UiTheme.subtleButton("Edit");
        editButton.addActionListener(e -> editSelected());

        JButton deleteButton = UiTheme.dangerButton("Delete");
        deleteButton.addActionListener(e -> deleteSelected());

        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        add(toolbar, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Department Name"}, 0) {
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

    private Department selectedDepartment() {
        int viewRow = table.getSelectedRow();
        if (viewRow == -1) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        int departmentId = (Integer) tableModel.getValueAt(modelRow, 0);
        for (Department department : departments) {
            if (department.getDepartmentId() == departmentId) {
                return department;
            }
        }
        return null;
    }

    private void addDepartment() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        DepartmentDialog dialog = new DepartmentDialog(owner, null);
        dialog.setVisible(true);
        if (!dialog.isSucceeded()) {
            return;
        }

        boolean success = frame.db().addDepartment(dialog.getDepartmentName());
        if (success) {
            frame.setStatus("Department added successfully.", false);
        } else {
            frame.setStatus("Failed to add department. The name may already exist.", true);
        }
        refresh();
    }

    private void editSelected() {
        Department selected = selectedDepartment();
        if (selected == null) {
            frame.setStatus("Select a department row to edit first.", true);
            return;
        }

        Window owner = SwingUtilities.getWindowAncestor(this);
        DepartmentDialog dialog = new DepartmentDialog(owner, selected);
        dialog.setVisible(true);
        if (!dialog.isSucceeded()) {
            return;
        }

        boolean success = frame.db().updateDepartment(selected.getDepartmentId(), dialog.getDepartmentName());
        if (success) {
            frame.setStatus("Department updated successfully.", false);
        } else {
            frame.setStatus("Failed to update department. The name may already exist.", true);
        }
        refresh();
    }

    private void deleteSelected() {
        Department selected = selectedDepartment();
        if (selected == null) {
            frame.setStatus("Select a department row to delete first.", true);
            return;
        }

        int choice = JOptionPane.showConfirmDialog(this,
            "Delete department \"" + selected.getDepartmentName() + "\"?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE);
        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        boolean success = frame.db().deleteDepartment(selected.getDepartmentId());
        if (success) {
            frame.setStatus("Department deleted. Linked students/courses keep their records.", false);
        } else {
            frame.setStatus("Failed to delete department.", true);
        }
        refresh();
    }

    @Override
    public void refresh() {
        departments = frame.db().getAllDepartments();
        tableModel.setRowCount(0);
        for (Department department : departments) {
            tableModel.addRow(new Object[]{
                department.getDepartmentId(),
                department.getDepartmentName()
            });
        }
    }
}
