package com.harsh.windows;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Run builder using only plain JList behaviour:
 *  - Drag a level up or down inside "Current Run" to reorder it; the level
 *    itself moves as you drag.
 *  - Double-click a level in "Available Levels" to add a copy to the run.
 *  - Double-click a level in "Current Run" to remove it.
 *  - Selecting a level in either list shows its info at the bottom.
 */
public class SimpleReorderDemo extends JFrame {

    /** Stand-in for your LevelPackage. */
    static class Level {
        final String name;
        final String description;

        Level(String name, String description) {
            this.name = name;
            this.description = description;
        }

        Level(Level other) {
            this(other.name, other.description);
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private final DefaultListModel<Level> menuModel = new DefaultListModel<>();
    private final DefaultListModel<Level> runModel = new DefaultListModel<>();
    private final JList<Level> menuList = createList(menuModel);
    private final JList<Level> runList = createList(runModel);
    private final JTextArea info = new JTextArea(4, 20);

    public SimpleReorderDemo() {
        super("Run Builder");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(640, 480);
        setLocationRelativeTo(null);

        menuModel.addElement(new Level("Forest Ruins", "A crumbling temple hidden in an overgrown forest."));
        menuModel.addElement(new Level("Ice Caverns", "Frozen tunnels riddled with hidden traps."));
        menuModel.addElement(new Level("Desert Outpost", "A sun-scorched fortress guarding an ancient relic."));
        menuModel.addElement(new Level("Sky Fortress", "Floating islands battered by constant storms."));
        menuModel.addElement(new Level("Sunken City", "A flooded metropolis lost to the tides."));

        installReordering();
        installDoubleClicks();
        menuList.addListSelectionListener(e -> showInfo(menuList.getSelectedValue()));
        runList.addListSelectionListener(e -> showInfo(runList.getSelectedValue()));

        JPanel lists = new JPanel(new GridLayout(1, 2, 12, 0));
        lists.add(titled("Current Run", runList));
        lists.add(titled("Available Levels", menuList));

        JLabel hint = new JLabel("Drag to reorder  ·  Double-click to add or remove", SwingConstants.CENTER);
        info.setEditable(false);
        info.setLineWrap(true);
        info.setWrapStyleWord(true);

        JPanel bottom = new JPanel(new BorderLayout(0, 6));
        bottom.add(hint, BorderLayout.NORTH);
        bottom.add(new JScrollPane(info), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(0, 10));
        content.setBorder(new EmptyBorder(12, 12, 12, 12));
        content.add(lists, BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        setContentPane(content);
    }

    /** Dragging inside the run list moves the pressed level to the row under the mouse. */
    private void installReordering() {
        MouseAdapter reorder = new MouseAdapter() {
            private int from = -1;

            @Override
            public void mousePressed(MouseEvent e) {
                from = runList.locationToIndex(e.getPoint());
                if (from >= 0) {
                    runList.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                int to = runList.locationToIndex(e.getPoint());
                if (from < 0 || to < 0 || to == from) {
                    return;
                }
                runModel.add(to, runModel.remove(from));
                runList.setSelectedIndex(to);
                from = to;
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                from = -1;
                runList.setCursor(null);
            }
        };
        runList.addMouseListener(reorder);
        runList.addMouseMotionListener(reorder);
    }

    /** Double-click a catalog level to add a copy; double-click a run entry to remove it. */
    private void installDoubleClicks() {
        menuList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = rowAt(menuList, e.getPoint());
                if (e.getClickCount() == 2 && i >= 0) {
                    runModel.addElement(new Level(menuModel.get(i)));
                }
            }
        });
        runList.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int i = rowAt(runList, e.getPoint());
                if (e.getClickCount() == 2 && i >= 0) {
                    runModel.remove(i);
                }
            }
        });
    }

    /** The row actually under the point, or -1 if the point is in the empty space below the rows. */
    private static int rowAt(JList<Level> list, Point p) {
        int i = list.locationToIndex(p);
        return (i >= 0 && list.getCellBounds(i, i).contains(p)) ? i : -1;
    }

    private void showInfo(Level level) {
        if (level != null) {
            info.setText(level.name + "\n" + level.description);
        }
    }

    private static JList<Level> createList(DefaultListModel<Level> model) {
        JList<Level> list = new JList<>(model);
        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.setCellRenderer(new ButtonRenderer());
        return list;
    }

    private static JPanel titled(String title, JList<Level> list) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(list), BorderLayout.CENTER);
        return panel;
    }

    /** Draws each row like a button. */
    static class ButtonRenderer extends JLabel implements ListCellRenderer<Level> {
        private static final Color SELECTED_BG = new Color(100, 149, 237);
        private static final Color NORMAL_BG = new Color(235, 235, 235);
        private static final Border CELL_BORDER = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(180, 180, 180)),
                new EmptyBorder(10, 14, 10, 14));

        ButtonRenderer() {
            setOpaque(true);
            setHorizontalAlignment(CENTER);
            setFont(getFont().deriveFont(Font.BOLD, 13f));
            setBorder(CELL_BORDER);
        }

        @Override
        public Component getListCellRendererComponent(JList<? extends Level> list, Level value,
                                                      int index, boolean isSelected, boolean cellHasFocus) {
            setText(value.name);
            setBackground(isSelected ? SELECTED_BG : NORMAL_BG);
            setForeground(isSelected ? Color.WHITE : Color.BLACK);
            return this;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SimpleReorderDemo().setVisible(true));
    }
}