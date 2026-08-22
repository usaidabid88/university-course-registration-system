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
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import model.Department;
import model.Student;

/**
 * Modal dialog for creating or editing a student.
 * Add mode also collects the login account (username/password);
 * edit mode changes only the student record itself.
 */
public class StudentDialog extends JDialog {
    private final Student existing;
    private final List<Department> departments;

    private boolean succeeded = false;

    private JTextField fullNameField;
    private JTextField emailField;
    private JComboBox<Department> departmentCombo;
    private JTextField usernameField;
    private JPasswordField passwordField;

    public StudentDialog(Window owner, Student existing, List<Department> departments) {
        super(owner, existing == null ? "Add Student" : "Edit Student", ModalityType.APPLICATION_MODAL);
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

    /** Values chosen in the dialog; valid once {@link #isSucceeded()} is true. */
    public String getFullName() {
        return fullNameField.getText().trim();
    }

    public String getEmail() {
        return emailField.getText().trim();
    }

    /** Null when "No department" is selected. */
    public Integer getDepartmentId() {
        Department selected = (Department) departmentCombo.getSelectedItem();
        if (selected == null || selected.getDepartmentId() == -1) {
            return null;
        }
        return selected.getDepartmentId();
    }

    public String getUsername() {
        return usernameField.getText().trim();
    }

    public String getPassword() {
        return String.valueOf(passwordField.getPassword()).trim();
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

        fullNameField = new JTextField(22);
        emailField = new JTextField(22);

        departmentCombo = new JComboBox<Department>();
        departmentCombo.addItem(new Department(-1, "No department"));
        for (Department department : departments) {
            departmentCombo.addItem(department);
        }
        departmentCombo.setSelectedIndex(0);

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(fullNameField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        row++;
        gbc.gridx = 0;
        gbc.gridy = row;
        formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1;
        formPanel.add(departmentCombo, gbc);

        if (existing == null) {
            usernameField = new JTextField(22);
            passwordField = new JPasswordField(22);

            row++;
            gbc.gridx = 0;
            gbc.gridy = row;
            formPanel.add(new JLabel("Username:"), gbc);
            gbc.gridx = 1;
            formPanel.add(usernameField, gbc);

            row++;
            gbc.gridx = 0;
            gbc.gridy = row;
            formPanel.add(new JLabel("Password:"), gbc);
            gbc.gridx = 1;
            formPanel.add(passwordField, gbc);
        } else {
            fullNameField.setText(existing.getFullName());
            emailField.setText(existing.getEmail());
            selectExistingDepartment();
        }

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

    private void selectExistingDepartment() {
        if (existing.getDepartmentId() == null) {
            return;
        }
        for (int i = 0; i < departmentCombo.getItemCount(); i++) {
            Department item = departmentCombo.getItemAt(i);
            if (item.getDepartmentId() == existing.getDepartmentId()) {
                departmentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void save() {
        if (getFullName().isEmpty() || getEmail().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Full name and email are required.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!getEmail().contains("@") || !getEmail().contains(".")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (existing == null && (getUsername().isEmpty() || getPassword().isEmpty())) {
            JOptionPane.showMessageDialog(this, "Username and password are required for the login account.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        succeeded = true;
        dispose();
    }
}
