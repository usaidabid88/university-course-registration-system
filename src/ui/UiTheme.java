package ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.JTableHeader;

/**
 * Central place for the application look: colors, fonts and small factories
 * that keep every panel visually consistent.
 *
 * Uses the FlatLaf light theme when the jar is on the classpath, and falls
 * back to the built-in Nimbus theme otherwise so the app always starts.
 */
public final class UiTheme {
    // Palette — "light professional" with a deep academic blue accent.
    public static final Color ACCENT       = new Color(31, 78, 121);     // #1F4E79
    public static final Color ACCENT_DARK  = new Color(23, 58, 92);
    public static final Color ACCENT_HOVER = new Color(46, 96, 145);
    public static final Color ACCENT_LIGHT = new Color(214, 227, 240);
    public static final Color SIDEBAR_TEXT = new Color(233, 240, 247);
    public static final Color PAGE_BG      = new Color(244, 246, 249);
    public static final Color CARD_BG      = Color.WHITE;
    public static final Color CARD_BORDER  = new Color(225, 229, 235);
    public static final Color TEXT_DARK    = new Color(40, 44, 52);
    public static final Color TEXT_MUTED   = new Color(110, 118, 130);
    public static final Color SUCCESS      = new Color(27, 122, 62);
    public static final Color DANGER       = new Color(186, 44, 44);

    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_BASE    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 12);

    private UiTheme() {
    }

    public static void init() {
        try {
            UIManager.setLookAndFeel(new com.formdev.flatlaf.FlatLightLaf());
        } catch (Throwable flatLafUnavailable) {
            tryNimbusFallback();
        }
        applyThemeDefaults();
    }

    private static void tryNimbusFallback() {
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
        } catch (Exception ignored) {
            // Keep the default look and feel; the app still works.
        }
    }

    private static void applyThemeDefaults() {
        UIManager.put("Component.accentColor", ACCENT);
        UIManager.put("Table.alternateRowColor", new Color(248, 250, 252));
        UIManager.put("ScrollPane.borderColor", CARD_BORDER);
    }

    /** Solid accent-colored button for the main action of a form/toolbar. */
    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(ACCENT);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BOLD);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Red button reserved for destructive actions (delete/drop). */
    public static JButton dangerButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(DANGER);
        button.setForeground(Color.WHITE);
        button.setFont(FONT_BOLD);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /** Outlined neutral button for secondary actions. */
    public static JButton subtleButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(CARD_BG);
        button.setForeground(TEXT_DARK);
        button.setFont(FONT_BASE);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createLineBorder(CARD_BORDER));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    public static JLabel headingLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_HEADING);
        label.setForeground(TEXT_DARK);
        return label;
    }

    public static JLabel mutedLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT_SMALL);
        label.setForeground(TEXT_MUTED);
        return label;
    }

    /** White rounded-content card used as a container for panels/stat tiles. */
    public static JPanel card() {
        JPanel cardPanel = new JPanel();
        cardPanel.setBackground(CARD_BG);
        cardPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(CARD_BORDER),
            BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));
        return cardPanel;
    }

    /** Consistent table styling: readable rows, blue header, no harsh grid. */
    public static void styleTable(JTable table) {
        table.setRowHeight(26);
        table.setFont(FONT_BASE);
        table.setSelectionBackground(ACCENT_LIGHT);
        table.setSelectionForeground(TEXT_DARK);
        table.setShowHorizontalLines(true);
        table.setGridColor(PAGE_BG);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setBackground(ACCENT);
        header.setForeground(Color.WHITE);
        header.setFont(FONT_BOLD);
    }
}
