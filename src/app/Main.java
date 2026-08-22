package app;

import javax.swing.SwingUtilities;

import ui.MainFrame;
import ui.UiTheme;

/**
 * Entry point: applies the theme, then hands off to the main window.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                UiTheme.init();
                new MainFrame().setVisible(true);
            }
        });
    }
}
