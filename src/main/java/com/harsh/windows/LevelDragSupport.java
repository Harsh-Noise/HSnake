package com.harsh.windows;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JList;
import javax.swing.JRootPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

/**
 * Click-and-drag between the Run Builder's two lists: the catalog
 * ("Available Levels") and the run ("Current Run").
 *
 * This class only handles the MOUSE. It never changes either list's data.
 * When a gesture ends it tells its {@link Listener} what happened, and the
 * panel decides what that means (see LevelBrowserPanel.handleDrop):
 *
 *   - dropped(from, fromIndex, to, toIndex): a row was dragged and released.
 *   - clicked(list, index): a row was pressed and released without moving.
 *
 * Feedback shown while dragging:
 *   - hand cursor;
 *   - the run list's background turns light orange while it is the drop
 *     target, and an orange edge marks the insertion point (the renderer
 *     draws the edge; this class tells it where via DROP_INDEX_KEY);
 *   - the catalog turns light red while a run entry is held over it,
 *     meaning "release to remove" (rows are tinted via REMOVE_HOVER_KEY).
 *
 * Why not Swing's built-in drag-and-drop (TransferHandler)? That hands the
 * cursor to the operating system, which on many Linux desktops shows a
 * "forbidden" icon for the whole drag. Doing it with plain mouse listeners
 * keeps the cursor under our control.
 *
 * Coordinates: positions are tracked in SCREEN coordinates and converted to
 * a list's own coordinates only when that list needs them (toListPoint).
 * This avoids juggling "which component is this point relative to?".
 */
final class LevelDragSupport extends MouseAdapter {

    /** Receives finished gestures. Implemented by LevelBrowserPanel. */
    interface Listener {
        /**
         * A row was dragged and released.
         *
         * @param from      list the row was dragged from
         * @param fromIndex row index in {@code from}
         * @param to        list it was released over, or null if over neither
         * @param toIndex   insertion index in the run list (0..size), or -1 if
         *                  {@code to} is not the run list
         */
        void dropped(JList<?> from, int fromIndex, JList<?> to, int toIndex);

        /** A row was pressed and released without dragging. */
        void clicked(JList<?> list, int index);
    }

    /**
     * Client property on the run list: Integer insertion index while a drag
     * is over it, otherwise absent. Read by LevelButtonRenderer.
     */
    static final String DROP_INDEX_KEY = "LevelDragSupport.dropIndex";

    /**
     * Client property on the catalog list: Boolean.TRUE while a run entry is
     * held over it (release = remove), otherwise absent. Read by the renderer.
     */
    static final String REMOVE_HOVER_KEY = "LevelDragSupport.removeHover";

    /** Pixels the mouse must move after pressing before it counts as a drag. */
    private static final int DRAG_THRESHOLD = 5;

    /** Edge scrolling starts when the mouse is this close to a list's top/bottom. */
    private static final int EDGE_MARGIN = 28;

    private static final Color DROP_TARGET_BG = new Color(255, 240, 220);   // light orange
    private static final Color REMOVE_TARGET_BG = new Color(250, 222, 222); // light red

    private final JList<?> catalogList;
    private final JList<?> runList;
    private final Listener listener;
    private final Color catalogNormalBg;
    private final Color runNormalBg;

    // ---- State of the current gesture (cleared by reset()) ----
    private JList<?> sourceList;     // list the press happened in (null = no gesture)
    private int sourceIndex = -1;    // row that was pressed
    private Point pressPoint;        // where it was pressed, in sourceList coordinates
    private boolean dragging;        // true once the mouse moved past DRAG_THRESHOLD
    private Point lastScreenPoint;   // latest mouse position, in screen coordinates
    private JList<?> targetList;     // list currently under the mouse (or null)
    private int dropIndex = -1;      // insertion index in the run list (or -1)
    private JRootPane cursorRoot;    // window root whose cursor we changed
    private Cursor savedRootCursor;  // its cursor before the drag (null = inherited)

    /** While dragging, scrolls the list under the mouse if it sits near an edge. */
    private final Timer edgeScroll = new Timer(30, e -> edgeScrollTick());

    LevelDragSupport(JList<?> catalogList, JList<?> runList, Listener listener) {
        this.catalogList = catalogList;
        this.runList = runList;
        this.listener = listener;
        this.catalogNormalBg = catalogList.getBackground();
        this.runNormalBg = runList.getBackground();
        install(catalogList);
        install(runList);
    }

    private void install(JList<?> list) {
        // JList autoscrolls by default. While it does, once the mouse leaves the
        // list a drag started in, Swing stops sending real drag events and
        // replays the last one every 100 ms -- the drag then looks laggy over
        // the other list. Turning it off fixes that; edgeScroll replaces it.
        list.setAutoscrolls(false);
        list.addMouseListener(this);
        list.addMouseMotionListener(this);
    }

    // =====================================================================
    // Mouse events: press -> (drag...) -> release
    // =====================================================================

    @Override
    public void mousePressed(MouseEvent e) {
        reset(); // clear anything left over from a previous gesture
        if (!SwingUtilities.isLeftMouseButton(e)) {
            return;
        }
        JList<?> list = (JList<?>) e.getSource();
        int index = indexAt(list, e.getPoint());
        if (index >= 0) { // only presses on an actual row start a gesture
            sourceList = list;
            sourceIndex = index;
            pressPoint = e.getPoint();
        }
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        if (sourceList == null) {
            return; // the press wasn't on a row
        }
        if (!dragging) {
            // Small wobbles during a click shouldn't start a drag.
            if (e.getPoint().distance(pressPoint) < DRAG_THRESHOLD) {
                return;
            }
            dragging = true;
            setDragCursor(true);
            edgeScroll.start();
        }
        // JList normally moves its selection to whatever row is under the
        // mouse while dragging; keep the dragged row highlighted instead.
        if (sourceList.getSelectedIndex() != sourceIndex) {
            sourceList.setSelectedIndex(sourceIndex);
        }
        updateDrag(e.getLocationOnScreen());
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (sourceList == null) {
            return;
        }
        // Copy what we need before reset() clears it.
        JList<?> from = sourceList;
        int fromIndex = sourceIndex;

        if (dragging) {
            updateDrag(e.getLocationOnScreen()); // final position
            JList<?> to = targetList;
            int toIndex = dropIndex;
            reset();
            listener.dropped(from, fromIndex, to, toIndex);
        } else if (indexAt(from, e.getPoint()) == fromIndex) {
            reset();
            listener.clicked(from, fromIndex);
        } else {
            reset(); // pressed one row, released on another without dragging
        }
    }

    // =====================================================================
    // Drag feedback
    // =====================================================================

    /** Recomputes the target list and insertion point, and updates the visuals. */
    private void updateDrag(Point screenPoint) {
        lastScreenPoint = screenPoint;
        targetList = listUnder(screenPoint);

        // Insertion line: only the run list accepts insertions.
        int newDropIndex = -1;
        if (targetList == runList) {
            newDropIndex = insertionIndex(runList, toListPoint(runList, screenPoint));
        }
        setDropIndex(newDropIndex);

        // "Release to remove": a run entry held over the catalog.
        setRemoveHover(targetList == catalogList && sourceList == runList);
    }

    /** Stores the insertion index on the run list and repaints it (only if it changed). */
    private void setDropIndex(int index) {
        if (index == dropIndex) {
            return;
        }
        dropIndex = index;
        runList.putClientProperty(DROP_INDEX_KEY, index < 0 ? null : index);
        // Background shows in the empty area below the rows, so dropping into an
        // empty list (or at the end) is still visibly highlighted.
        runList.setBackground(index < 0 ? runNormalBg : DROP_TARGET_BG);
        runList.repaint();
    }

    /** Turns the catalog's "release to remove" tint on or off (only if it changed). */
    private void setRemoveHover(boolean on) {
        boolean wasOn = Boolean.TRUE.equals(catalogList.getClientProperty(REMOVE_HOVER_KEY));
        if (on == wasOn) {
            return;
        }
        catalogList.putClientProperty(REMOVE_HOVER_KEY, on ? Boolean.TRUE : null);
        catalogList.setBackground(on ? REMOVE_TARGET_BG : catalogNormalBg);
        catalogList.repaint();
    }

    /**
     * Hand cursor while dragging. Setting it on the window's root pane makes
     * every component that doesn't choose its own cursor (panels, buttons, the
     * lists, the read-only info box) show it. A component that sets its own
     * cursor, such as an editable text field, would keep that one instead.
     */
    private void setDragCursor(boolean on) {
        if (on) {
            cursorRoot = SwingUtilities.getRootPane(catalogList);
            Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
            if (cursorRoot != null) {
                savedRootCursor = cursorRoot.isCursorSet() ? cursorRoot.getCursor() : null;
                cursorRoot.setCursor(hand);
            }
            // Also set directly on the lists, where the drag mostly happens.
            catalogList.setCursor(hand);
            runList.setCursor(hand);
        } else {
            if (cursorRoot != null) {
                cursorRoot.setCursor(savedRootCursor);
                cursorRoot = null;
            }
            catalogList.setCursor(null); // null = inherit the normal cursor again
            runList.setCursor(null);
        }
    }

    /** Called every 30 ms while dragging: scrolls the list under the mouse near its edges. */
    private void edgeScrollTick() {
        if (!dragging || targetList == null || lastScreenPoint == null) {
            return;
        }
        Rectangle view = targetList.getVisibleRect();
        Point p = toListPoint(targetList, lastScreenPoint);

        // Scroll speed grows the closer the mouse is to the edge: 2..14 px per tick.
        int dy = 0;
        if (p.y < view.y + EDGE_MARGIN) {
            dy = -Math.min(14, Math.max(2, (view.y + EDGE_MARGIN - p.y) / 2));
        } else if (p.y > view.y + view.height - EDGE_MARGIN) {
            dy = Math.min(14, Math.max(2, (p.y - (view.y + view.height - EDGE_MARGIN)) / 2));
        }
        if (dy == 0) {
            return;
        }
        targetList.scrollRectToVisible(new Rectangle(view.x, view.y + dy, view.width, view.height));
        if (targetList.getVisibleRect().y != view.y) {
            // The list moved under a still mouse, so the insertion point changed.
            updateDrag(lastScreenPoint);
        }
    }

    /** Ends the current gesture: stops scrolling, removes all feedback, clears state. */
    private void reset() {
        edgeScroll.stop();
        if (dragging) {
            setDragCursor(false);
        }
        setDropIndex(-1);
        setRemoveHover(false);
        dragging = false;
        sourceList = null;
        sourceIndex = -1;
        pressPoint = null;
        lastScreenPoint = null;
        targetList = null;
    }

    // =====================================================================
    // Geometry helpers
    // =====================================================================

    /** Converts a screen point into the given list's own coordinates. */
    private static Point toListPoint(JList<?> list, Point screenPoint) {
        Point p = new Point(screenPoint);
        SwingUtilities.convertPointFromScreen(p, list);
        return p;
    }

    /** The list whose visible area contains the screen point, or null. */
    private JList<?> listUnder(Point screenPoint) {
        if (runList.getVisibleRect().contains(toListPoint(runList, screenPoint))) {
            return runList;
        }
        if (catalogList.getVisibleRect().contains(toListPoint(catalogList, screenPoint))) {
            return catalogList;
        }
        return null;
    }

    /**
     * Row actually under the point (list coordinates), or -1.
     * (locationToIndex alone returns the NEAREST row, even below the last one.)
     */
    private static int indexAt(JList<?> list, Point p) {
        int i = list.locationToIndex(p);
        if (i < 0) {
            return -1;
        }
        Rectangle r = list.getCellBounds(i, i);
        return (r != null && r.contains(p)) ? i : -1;
    }

    /**
     * Where a drop at this point (list coordinates) would insert: before the
     * nearest row if the mouse is in its top half, after it if in its bottom half.
     * Returns 0..size.
     */
    private static int insertionIndex(JList<?> list, Point p) {
        if (list.getModel().getSize() == 0) {
            return 0;
        }
        int i = list.locationToIndex(p);
        Rectangle r = list.getCellBounds(i, i);
        return p.y > r.y + r.height / 2 ? i + 1 : i;
    }
}
