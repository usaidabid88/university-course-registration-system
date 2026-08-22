package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.Course;
import model.Department;

/**
 * Modal dialog for creating or editing a course.
 */
public class CourseDialog extends JDialog {
    private final Course existing;
    private final List<Department> departments;

    private boolean succeeded = false;

    private JTextField codeField;
    private JTextField nameField;
    private JComboBox<Department> departmentCombo;

    public CourseDialog(Window owner, Course existing, List<Department> departments) {
        super(owner, existing == null ? "Add Course" : "Edit Course", ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        this.departments = departments;
        buildUi();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public String getCourseCode() {
        return codeField.getText().trim();
    }

    public String getCourseName() {
        return nameField.getText().trim();
    }

    /** Null when "No department" is selected. */
    public Integer getDepartmentId() {
        Department selected = (Department) departmentCombo.getSelectedItem();
        if (selected == null || selected.getDepartmentId() == -1) {
            return null;
        }
        return selected.getDepartmentId();
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.CARD_BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UiTheme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;

        codeField = new JTextField(22);
        nameField = new JTextField(22);

        departmentCombo = new JComboBox<Department>();
        departmentCombo.addItem(new Department(-1, "No department"));
        for (Department department : departments) {
            departmentCombo.addItem(department);
        }
        departmentCombo.setSelectedIndex(0);

        if (existing != null) {
            codeField.setText(existing.getCourseCode());
            nameField.setText(existing.getCourseName());
            if (existing.getDepartmentId() != null) {
                for (int i = 0; i < departmentCombo.getItemCount(); i++) {
                    Department item = departmentCombo.getItemAt(i);
                    if (item.getDepartmentId() == existing.getDepartmentId()) {
                        departmentCombo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Course Code:"), gbc);
        gbc.gridx = 1;
        formPanel.add(codeField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Course Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        formPanel.add(departmentCombo, gbc);

        root.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setBackground(UiTheme.CARD_BG);

        JButton cancelButton = UiTheme.subtleButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        JButton saveButton = UiTheme.primaryButton(existing == null ? "Add" : "Save Changes");
        saveButton.addActionListener(e -> save());

        buttonPanel.add(cancelButton);
        buttonPanel.add(saveButton);
        root.add(buttonPanel, BorderLayout.SOUTH);

        add(root);
        getRootPane().setDefaultButton(saveButton);
    }

    private void save() {
        if (getCourseCode().isEmpty() || getCourseName().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course code and name are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        succeeded = true;
        dispose();
    }
}
