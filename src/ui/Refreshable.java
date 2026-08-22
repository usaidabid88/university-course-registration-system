package ui;

/**
 * Implemented by every content panel that should reload its data
 * whenever it becomes visible again.
 */
public interface Refreshable {
    void refresh();
}
