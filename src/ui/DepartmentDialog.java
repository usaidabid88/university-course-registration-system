package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import model.Department;

/**
 * Modal dialog for creating or editing a department.
 * Pass null as {@code existing} for add mode.
 */
public class DepartmentDialog extends JDialog {
    private final Department existing;

    private boolean succeeded = false;
    private String departmentName;

    private JTextField nameField;

    public DepartmentDialog(Window owner, Department existing) {
        super(owner, existing == null ? "Add Department" : "Edit Department", ModalityType.APPLICATION_MODAL);
        this.existing = existing;
        buildUi();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public String getDepartmentName() {
        return departmentName;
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

        nameField = new JTextField(22);
        if (existing != null) {
            nameField.setText(existing.getDepartmentName());
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Department Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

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
        String enteredName = nameField.getText().trim();
        if (enteredName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Department name cannot be empty.",
                "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (existing != null && enteredName.equals(existing.getDepartmentName())) {
            // Nothing changed; just close without a pointless update query.
            dispose();
            return;
        }
        departmentName = enteredName;
        succeeded = true;
        dispose();
    }
}
