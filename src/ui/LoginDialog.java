package ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import db.DatabaseOperations;

/**
 * Modal login dialog shared by both portals.
 * MODE_ADMIN authenticates against the admins table,
 * MODE_STUDENT against the users table (returns the student id).
 */
public class LoginDialog extends JDialog {
    public static final int MODE_ADMIN = 0;
    public static final int MODE_STUDENT = 1;

    private final DatabaseOperations databaseOperations;
    private final int mode;

    private boolean succeeded = false;
    private String username;
    private int studentId = -1;

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginDialog(Window owner, DatabaseOperations databaseOperations, int mode) {
        super(owner, mode == MODE_ADMIN ? "Admin Login" : "Student Login", ModalityType.APPLICATION_MODAL);
        this.databaseOperations = databaseOperations;
        this.mode = mode;

        buildUi();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    public boolean isSucceeded() {
        return succeeded;
    }

    public String getUsername() {
        return username;
    }

    /** Only meaningful after a successful STUDENT-mode login. */
    public int getStudentId() {
        return studentId;
    }

    private void buildUi() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.CARD_BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 20));

        JLabel promptLabel = new JLabel(mode == MODE_ADMIN
            ? "Sign in to manage university records."
            : "Sign in with your student account.");
        promptLabel.setFont(UiTheme.FONT_BASE);
        promptLabel.setForeground(UiTheme.TEXT_MUTED);
        root.add(promptLabel, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UiTheme.CARD_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.anchor = GridBagConstraints.WEST;

        usernameField = new JTextField(18);
        passwordField = new JPasswordField(18);

        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        formPanel.add(usernameField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        root.add(formPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonPanel.setBackground(UiTheme.CARD_BG);

        javax.swing.JButton cancelButton = UiTheme.subtleButton("Cancel");
        cancelButton.addActionListener(e -> dispose());

        javax.swing.JButton signInButton = UiTheme.primaryButton("Sign In");
        signInButton.addActionListener(e -> attemptLogin());

        buttonPanel.add(cancelButton);
        buttonPanel.add(signInButton);
        root.add(buttonPanel, BorderLayout.SOUTH);

        add(root);
        getRootPane().setDefaultButton(signInButton);
    }

    private void attemptLogin() {
        String enteredUsername = usernameField.getText().trim();
        String enteredPassword = String.valueOf(passwordField.getPassword()).trim();

        if (enteredUsername.isEmpty() || enteredPassword.isEmpty()) {
            showError("Please enter both username and password.");
            return;
        }

        if (mode == MODE_ADMIN) {
            if (databaseOperations.authenticateAdmin(enteredUsername, enteredPassword) != -1) {
                succeedWith(enteredUsername);
            } else {
                showError("Invalid admin username or password.");
            }
        } else {
            int matchedStudentId = databaseOperations.authenticateStudent(enteredUsername, enteredPassword);
            if (matchedStudentId != -1) {
                this.studentId = matchedStudentId;
                succeedWith(enteredUsername);
            } else {
                showError("Invalid student username or password.");
            }
        }
    }

    private void succeedWith(String authenticatedUsername) {
        succeeded = true;
        username = authenticatedUsername;
        dispose();
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Login Failed", JOptionPane.WARNING_MESSAGE);
    }
}
