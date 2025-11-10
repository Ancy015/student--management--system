package project;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class MainFrameFixed extends JFrame {
    private enum Theme { LIGHT, DARK }
    private Theme theme = Theme.DARK;

    private final Color LIGHT_BG = new Color(245, 247, 250);
    private final Color LIGHT_PANEL = Color.WHITE;
    private final Color LIGHT_TEXT = new Color(18, 24, 30);

    // Dark navy palette (improved contrast)
    private final Color DARK_BG = new Color(0x0B, 0x13, 0x2B); // #0B132B
    private final Color DARK_PANEL = new Color(0x1C, 0x25, 0x41); // #1C2541
    private final Color DARK_TEXT = Color.WHITE;

    private final Path LOG_PATH = Paths.get(System.getProperty("user.dir"), "ui.log");

    private final JPanel root = new JPanel(new BorderLayout());
    private final JPanel center = new JPanel();
    private final JLabel titleLabel = new JLabel();
    private final JLabel statusBar = new JLabel("Ready");
    private final List<JDialog> openDialogs = new ArrayList<>();

    // expose theme toggle so we can style it in applyThemeInstant
    private JButton themeToggleButton;

    // keep buttons as fields for responsive sizing
    private SquareButton bAdd, bEdit, bView, bDelete, bSearch, bStats;

    public MainFrameFixed() {
        super("Smart Student Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);

        setContentPane(root);
        root.add(Box.createVerticalStrut(36), BorderLayout.NORTH);

        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 34));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        center.add(titleLabel);
        center.add(Box.createVerticalStrut(24));

        JPanel grid = new JPanel(new GridLayout(2, 3, 18, 18));
        grid.setOpaque(false);

        bAdd = new SquareButton("Add", new Color(38, 166, 91));
        bEdit = new SquareButton("Edit", new Color(92, 107, 192));
        bView = new SquareButton("View", new Color(0, 172, 152));
        bDelete = new SquareButton("Delete", new Color(244, 67, 54));
        bSearch = new SquareButton("Search", new Color(255, 202, 40));
        bStats = new SquareButton("Statistics", new Color(3, 169, 244));

    bAdd.addActionListener(e -> openAddStudentDialog());
    bEdit.addActionListener(e -> openEditDialog());
    bView.addActionListener(e -> openViewDialog());
    bDelete.addActionListener(e -> openDeleteDialog());
    bSearch.addActionListener(e -> openSearchDialog());
    bStats.addActionListener(e -> openStatsDialog());

        grid.add(bAdd); grid.add(bEdit); grid.add(bView);
    grid.add(bDelete); grid.add(bSearch); grid.add(bStats);

        JPanel wrap = new JPanel(new GridBagLayout()); wrap.setOpaque(false); wrap.add(grid);
        center.add(wrap);
        root.add(center, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout()); bottom.setOpaque(false);
        statusBar.setBorder(new EmptyBorder(8,12,8,12)); bottom.add(statusBar, BorderLayout.WEST);
    themeToggleButton = new JButton("Light / Dark"); themeToggleButton.setFocusable(false);
    themeToggleButton.addActionListener(e -> toggleThemeSmooth());
    themeToggleButton.setOpaque(true);
    themeToggleButton.setBorderPainted(false);
    JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 6)); right.setOpaque(false); right.add(themeToggleButton);
        bottom.add(right, BorderLayout.EAST);
        root.add(bottom, BorderLayout.SOUTH);

        // adjust sizes when frame is resized
        addComponentListener(new ComponentAdapter() { public void componentResized(ComponentEvent e) { adjustSquareSize(); } });

        startTyping("Smart Student Management System");
        applyThemeInstant();
        setVisible(true);
        writeLog("MainFrame visible - theme: " + theme.name());
    }

    private void setStatus(String msg) { statusBar.setText(msg); writeLog(msg); }

    private void startTyping(String text) {
        final String full = text; final int delay = 60; Timer timer = new Timer(delay, null); final int[] idx = {1};
        timer.addActionListener(e -> { if (idx[0] <= full.length()) { titleLabel.setText(full.substring(0, idx[0])); idx[0]++; } else { ((Timer)e.getSource()).stop(); } }); timer.start();
    }

    private void toggleThemeSmooth() {
        Theme target = (theme == Theme.DARK) ? Theme.LIGHT : Theme.DARK; final int steps = 18; final int delay = 14;
        Color start = (theme == Theme.DARK) ? DARK_BG : LIGHT_BG; Color end = (target == Theme.DARK) ? DARK_BG : LIGHT_BG;
        Timer t = new Timer(delay, null); final int[] step = {0}; t.addActionListener(e -> { step[0]++; float f = Math.min(1f, step[0] / (float) steps); Color cur = blend(start, end, f); root.setBackground(cur); center.setBackground(cur); if (f >= 1f) { t.stop(); theme = target; applyThemeInstant(); writeLog("Theme toggled to: " + theme.name()); } }); t.start();
    }

    private void applyThemeInstant() {
        if (theme == Theme.DARK) {
            root.setBackground(DARK_BG); center.setBackground(DARK_BG); titleLabel.setForeground(DARK_TEXT); statusBar.setBackground(DARK_PANEL); statusBar.setForeground(DARK_TEXT);
            // set UIManager defaults so JOptionPane and other system dialogs use dark colors
            try {
                UIManager.put("Panel.background", DARK_PANEL);
                UIManager.put("OptionPane.background", DARK_PANEL);
                UIManager.put("OptionPane.messageForeground", DARK_TEXT);
                UIManager.put("Button.background", DARK_PANEL);
                UIManager.put("Button.foreground", DARK_TEXT);
                UIManager.put("TextField.background", DARK_PANEL);
                UIManager.put("TextField.foreground", DARK_TEXT);
                UIManager.put("TextField.caretForeground", DARK_TEXT);
                UIManager.put("TextArea.background", DARK_PANEL);
                UIManager.put("TextArea.foreground", DARK_TEXT);
                UIManager.put("ComboBox.background", DARK_PANEL);
                UIManager.put("ComboBox.foreground", DARK_TEXT);
                UIManager.put("Table.background", DARK_PANEL);
                UIManager.put("Table.foreground", DARK_TEXT);
                UIManager.put("Table.selectionBackground", new Color(0x2E,0x5A,0xA8));
                UIManager.put("Table.selectionForeground", Color.WHITE);
            } catch (Throwable ignored) {}
        } else {
            root.setBackground(LIGHT_BG); center.setBackground(LIGHT_BG); titleLabel.setForeground(LIGHT_TEXT); statusBar.setBackground(LIGHT_PANEL); statusBar.setForeground(LIGHT_TEXT);
            try {
                UIManager.put("Panel.background", LIGHT_PANEL);
                UIManager.put("OptionPane.background", LIGHT_PANEL);
                UIManager.put("OptionPane.messageForeground", LIGHT_TEXT);
                UIManager.put("Button.background", LIGHT_PANEL);
                UIManager.put("Button.foreground", LIGHT_TEXT);
                UIManager.put("TextField.background", LIGHT_PANEL);
                UIManager.put("TextField.foreground", LIGHT_TEXT);
                UIManager.put("TextArea.background", LIGHT_PANEL);
                UIManager.put("TextArea.foreground", LIGHT_TEXT);
                UIManager.put("ComboBox.background", LIGHT_PANEL);
                UIManager.put("ComboBox.foreground", LIGHT_TEXT);
                UIManager.put("Table.background", LIGHT_PANEL);
                UIManager.put("Table.foreground", LIGHT_TEXT);
            } catch (Throwable ignored) {}
        }
        // style theme toggle explicitly so it looks good in dark mode
        try {
            if (themeToggleButton != null) {
                themeToggleButton.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
                themeToggleButton.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
            }
        } catch (Throwable ignored) {}
        // apply recursively to main containers so labels/fields update too
        applyThemeToContainer(root);
        // enforce strict dark-mode visuals when using DARK theme so text is always visible
        if (theme == Theme.DARK) {
            try { enforceDarkModeVisuals(root); } catch (Throwable ignored) {}
        }
        for (JDialog d : openDialogs) {
            applyThemeToDialog(d);
            applyThemeToContainer(d.getContentPane());
        }
        repaint();
    }

    // Ensure specific widgets use the exact high-contrast colors in dark mode
    private void enforceDarkModeVisuals(Container c) {
        Color panelBg = DARK_PANEL;
        Color frameBg = DARK_BG;
        Color text = DARK_TEXT;
        for (Component comp : c.getComponents()) {
            try {
                if (comp instanceof JLabel) {
                    comp.setForeground(text);
                    try { ((JLabel) comp).setFont(new Font("Segoe UI", Font.BOLD, ((JLabel) comp).getFont().getSize())); } catch (Throwable ignore) {}
                } else if (comp instanceof JTextField) {
                    JTextField tf = (JTextField) comp;
                    tf.setBackground(panelBg);
                    tf.setForeground(text);
                    tf.setCaretColor(text);
                    // use a stable selection background and ensure the selected text contrasts with it
                    Color selBg = new Color(0x4D,0x90,0xFF);
                    tf.setSelectionColor(selBg);
                    tf.setSelectedTextColor(contrastColor(selBg));
                    tf.setOpaque(true);
                    tf.setBorder(BorderFactory.createLineBorder(new Color(0x2A2A2A)));
                } else if (comp instanceof JTextArea) {
                    JTextArea ta = (JTextArea) comp;
                    ta.setBackground(panelBg);
                    ta.setForeground(text);
                    ta.setCaretColor(text);
                    Color selBg2 = new Color(0x4D,0x90,0xFF);
                    ta.setSelectionColor(selBg2);
                    ta.setSelectedTextColor(contrastColor(selBg2));
                    ta.setOpaque(true);
                } else if (comp instanceof JScrollPane) {
                    Component view = ((JScrollPane) comp).getViewport().getView();
                    if (view instanceof JTextArea) {
                        ((JTextArea) view).setBackground(panelBg);
                        ((JTextArea) view).setForeground(text);
                        try { 
                            ((JTextArea) view).setCaretColor(text); 
                            Color selBg3 = new Color(0x4D,0x90,0xFF);
                            ((JTextArea) view).setSelectionColor(selBg3);
                            ((JTextArea) view).setSelectedTextColor(contrastColor(selBg3));
                        } catch (Throwable ignore) {}
                    }
                    if (view instanceof JTable) {
                        JTable tbl = (JTable) view;
                        tbl.setBackground(panelBg);
                        tbl.setForeground(text);
                        tbl.setSelectionBackground(new Color(0x2E,0x5A,0xA8));
                        tbl.setSelectionForeground(Color.WHITE);
                    }
                } else if (comp instanceof JComboBox) {
                    JComboBox cb = (JComboBox) comp;
                    cb.setBackground(panelBg);
                    cb.setForeground(text);
                    try { Object ed = cb.getEditor().getEditorComponent(); if (ed instanceof JTextField) { ((JTextField) ed).setBackground(panelBg); ((JTextField) ed).setForeground(text); ((JTextField) ed).setCaretColor(text); } } catch (Throwable ignore) {}
                } else if (comp instanceof JButton) {
                    JButton b = (JButton) comp;
                    Color bg = b.getBackground();
                    if (bg == null) bg = frameBg;
                    b.setForeground(contrastColor(bg));
                    b.setOpaque(true);
                    b.setBorderPainted(false);
                } else if (comp instanceof JPanel) {
                    comp.setBackground(frameBg);
                }
                if (comp instanceof Container) enforceDarkModeVisuals((Container) comp);
            } catch (Throwable ignored) {}
        }
    }

    private void applyThemeToDialog(JDialog d) { if (theme == Theme.DARK) d.getContentPane().setBackground(DARK_PANEL); else d.getContentPane().setBackground(LIGHT_PANEL); d.repaint(); }

    // Walk component hierarchy and apply foreground/background based on current theme
    private void applyThemeToContainer(Container c) {
        Color panelBg = (theme == Theme.DARK) ? DARK_PANEL : LIGHT_PANEL;
        Color frameBg = (theme == Theme.DARK) ? DARK_BG : LIGHT_BG;
        Color text = (theme == Theme.DARK) ? DARK_TEXT : LIGHT_TEXT;
        for (Component comp : c.getComponents()) {
            try {
                if (comp instanceof JLabel) {
                    // slightly bolder labels for legibility
                    comp.setForeground(text);
                    try { ((JLabel) comp).setFont(new Font("Segoe UI", Font.BOLD, ((JLabel) comp).getFont().getSize())); } catch (Throwable ignore) {}
                } else if (comp instanceof JTextField) {
                    comp.setBackground(panelBg);
                    comp.setForeground(text);
                    try {
                        ((JTextField) comp).setCaretColor(text);
                        ((JTextField) comp).setSelectionColor(new Color(0x4D,0x90,0xFF));
                        ((JTextField) comp).setSelectedTextColor(text);
                    } catch (Throwable ignore) {}
                } else if (comp instanceof JTextArea) {
                    comp.setBackground(panelBg);
                    comp.setForeground(text);
                    try {
                        ((JTextArea) comp).setCaretColor(text);
                        ((JTextArea) comp).setSelectionColor(new Color(0x4D,0x90,0xFF));
                        ((JTextArea) comp).setSelectedTextColor(text);
                    } catch (Throwable ignore) {}
                } else if (comp instanceof JScrollPane) {
                    comp.setBackground(panelBg);
                    Component view = ((JScrollPane) comp).getViewport().getView();
                    if (view instanceof JTextArea) { view.setBackground(panelBg); view.setForeground(text); }
                    if (view instanceof JTable) { ((JTable)view).setBackground(panelBg); ((JTable)view).setForeground(text); ((JTable)view).getTableHeader().setBackground(panelBg); ((JTable)view).getTableHeader().setForeground(text); }
                } else if (comp instanceof JComboBox) {
                    comp.setBackground(panelBg);
                    comp.setForeground(text);
                    try {
                        // if combo has an editor (editable), style it too
                        if (comp instanceof JComboBox) {
                            Object ed = ((JComboBox) comp).getEditor().getEditorComponent();
                            if (ed instanceof JTextField) {
                                ((JTextField) ed).setBackground(panelBg);
                                ((JTextField) ed).setForeground(text);
                                try { ((JTextField) ed).setCaretColor(text); } catch (Throwable ignore) {}
                            }
                        }
                    } catch (Throwable ignore) {}
                } else if (comp instanceof JTable) {
                    ((JTable) comp).setBackground(panelBg);
                    ((JTable) comp).setForeground(text);
                    if (((JTable) comp).getTableHeader() != null) {
                        ((JTable) comp).getTableHeader().setBackground(panelBg);
                        ((JTable) comp).getTableHeader().setForeground(text);
                    }
                } else if (comp instanceof JPanel) {
                    // set panel background to frame background for container consistency
                    comp.setBackground(frameBg);
                } else if (comp instanceof JButton) {
                    // ensure all buttons have readable foreground based on their background color
                    try {
                        Color bg = comp.getBackground();
                        Color fg = contrastColor(bg == null ? frameBg : bg);
                        comp.setForeground(fg);
                        ((JButton) comp).setOpaque(true);
                        ((JButton) comp).setBorderPainted(false);
                    } catch (Throwable ignored) {}
                }
                if (comp instanceof Container) {
                    applyThemeToContainer((Container) comp);
                }
            } catch (Throwable ignored) { }
        }
        c.repaint();
    }

    // helper used by edit dialog (mirrors AddStudentDialog.labeledComponent)
    private void labeledComponent(JPanel p, String label, Component comp, GridBagConstraints gbc, int row) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.28;
    JLabel l = new JLabel(label + ":"); l.setFont(new Font("Segoe UI", Font.BOLD, 14));
    l.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
        p.add(l, gbc);
        gbc.gridx = 1; gbc.weightx = 0.72; gbc.gridwidth = 2;
        if (comp instanceof JTextField) {
            comp.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
            comp.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
            try {
                ((JTextField) comp).setCaretColor(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                Color selBg = new Color(0x4D,0x90,0xFF);
                ((JTextField) comp).setSelectionColor(selBg);
                ((JTextField) comp).setSelectedTextColor(contrastColor(selBg));
                ((JTextField) comp).setOpaque(true);
                ((JTextField) comp).setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(0x2A2A2A)), ((JTextField) comp).getBorder()));
            } catch (Throwable ignore) {}
        } else if (comp instanceof JScrollPane) {
            Component view = ((JScrollPane) comp).getViewport().getView();
            if (view instanceof JTextArea) {
                view.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
                view.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                try {
                    ((JTextArea) view).setCaretColor(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                    Color selBg2 = new Color(0x4D,0x90,0xFF);
                    ((JTextArea) view).setSelectionColor(selBg2);
                    ((JTextArea) view).setSelectedTextColor(contrastColor(selBg2));
                } catch (Throwable ignore) {}
            }
        } else if (comp instanceof JComboBox) {
            comp.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
            comp.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
        }
        p.add(comp, gbc);
        gbc.gridwidth = 1;
    }

    private static Color blend(Color a, Color b, float p) { float q = 1f - p; int r = (int)(a.getRed()*q + b.getRed()*p); int g = (int)(a.getGreen()*q + b.getGreen()*p); int bl = (int)(a.getBlue()*q + b.getBlue()*p); return new Color(r,g,bl); }

    private void writeLog(String msg) { try { Files.createDirectories(LOG_PATH.getParent()); try (PrintWriter out = new PrintWriter(new FileWriter(LOG_PATH.toFile(), true))) { out.println(msg); } } catch (IOException ignored) {} }

    private void adjustSquareSize() {
        int cols = 3, rows = 2; int gap = 18; Insets in = center.getInsets(); int availW = center.getWidth() - in.left - in.right; int availH = center.getHeight() - in.top - in.bottom - 160; // account for title
        if (availW <= 0 || availH <= 0) return;
        int cw = (availW - (cols - 1) * gap) / cols; int ch = (availH - (rows - 1) * gap) / rows; int s = Math.max(120, Math.min(cw, ch)); Dimension d = new Dimension(s, s);
    for (SquareButton b : new SquareButton[]{bAdd, bEdit, bView, bDelete, bSearch, bStats}) { if (b != null) { b.setPreferredSize(d); b.setMinimumSize(d); b.setMaximumSize(d); b.revalidate(); } }
        center.revalidate();
    }

    private void openAddStudentDialog() { AddStudentDialog dlg = new AddStudentDialog(this); openDialogs.add(dlg); applyThemeToDialog(dlg); dlg.setVisible(true); openDialogs.remove(dlg); }

    // --- New action dialogs: View / Search / Edit / Delete / Stats ---
    private void openViewDialog() {
        List<Student> students = FileHandler.loadStudents();
    String[] cols = new String[]{"RollNo","Name","DOB","Gender","Address","Dept","Year","Marks","Phone","Father Name","Mother Name","Guardian","Admission","Email"};
        Object[][] data = new Object[students.size()][];
        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);
            data[i] = new Object[]{s.getRollNumber(), s.getName(), s.getDob(), s.getGender(), s.getAddress(), s.getDepartment() == null ? "" : s.getDepartment().name(), s.getYearOfStudy(), s.getMarks(), s.getPhone(), s.getFatherName(), s.getMotherName(), s.getGuardianContact(), s.getAdmissionYear(), s.getEmail()};
        }
        JTable table = new JTable(data, cols);
        // ensure table cells and header use theme colors
        Color panelBg = (theme == Theme.DARK) ? DARK_PANEL : LIGHT_PANEL;
        Color text = (theme == Theme.DARK) ? DARK_TEXT : LIGHT_TEXT;
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, col);
                c.setBackground(panelBg);
                c.setForeground(text);
                return c;
            }
        });
        // selection colors for readability
        table.setSelectionBackground(new Color(0x2E,0x5A,0xA8));
        table.setSelectionForeground(Color.WHITE);
        table.setGridColor(new Color(0x2A,0x2A,0x2A));
        if (table.getTableHeader() != null) {
            table.getTableHeader().setBackground(panelBg);
            table.getTableHeader().setForeground(text);
        }
        table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        // widen columns for readability
        for (int c = 0; c < cols.length; c++) {
            int w = 120;
            if (cols[c].equalsIgnoreCase("Address")) w = 300;
            if (cols[c].equalsIgnoreCase("Name")) w = 180;
            table.getColumnModel().getColumn(c).setPreferredWidth(w);
        }
        table.setFillsViewportHeight(true);
        table.setRowHeight(26);
        JDialog d = new JDialog(this, "View Students", true);
        d.setLayout(new BorderLayout());
        // make dialog fill most of the parent frame (effectively fullscreen within the app window)
        Dimension parentSize = this.getSize(); d.setSize(Math.max(800, parentSize.width - 40), Math.max(480, parentSize.height - 80)); d.setLocationRelativeTo(this);
        JScrollPane sp = new JScrollPane(table);
        d.add(sp, BorderLayout.CENTER);

        // double-click row to edit
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.rowAtPoint(e.getPoint());
                    if (row >= 0) {
                        String roll = String.valueOf(table.getValueAt(row, 0));
                        // find student by roll
                        Student selected = null;
                        for (Student s : students) if (s.getRollNumber().equalsIgnoreCase(roll)) { selected = s; break; }
                        if (selected != null) {
                            d.dispose(); // close view dialog
                            openEditDialogForStudent(selected, students);
                        }
                    }
                }
            }
        });

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER)); JButton close = createAccentButton("Close", new Color(100, 100, 100)); close.addActionListener(e -> d.dispose()); bottom.add(close);
        d.add(bottom, BorderLayout.SOUTH);
        applyThemeToDialog(d); applyThemeToContainer(d.getContentPane()); d.setVisible(true);
    }

    private void openSearchDialog() {
        JDialog d = new JDialog(this, "Search Student", true);
        d.setSize(420,160); d.setLocationRelativeTo(this);
        JPanel p = new JPanel(new GridBagLayout()); GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(6,6,6,6); gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx=0; gbc.gridy=0; p.add(new JLabel("Roll Number:"), gbc);
        JTextField tf = new JTextField(); gbc.gridx=1; gbc.weightx=1.0; p.add(tf, gbc);
        JButton bSearchNow = createAccentButton("Search", new Color(3,169,244)); bSearchNow.addActionListener(e -> {
            String r = tf.getText().trim(); if (r.isEmpty()) {
                JLabel msg = new JLabel("Enter roll number"); msg.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                JOptionPane.showMessageDialog(d, msg, "Validation", JOptionPane.WARNING_MESSAGE); return; }
            List<Student> students = FileHandler.loadStudents(); Student found = null; for (Student s: students) if (s.getRollNumber().equalsIgnoreCase(r)) { found = s; break; }
            if (found==null) {
                JLabel msg = new JLabel("Student not found"); msg.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                JOptionPane.showMessageDialog(d, msg, "Search", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JLabel msg = new JLabel("<html>Found: " + found.getName() + " ("+found.getDepartment()+")<br/>Email: " + found.getEmail() + "</html>");
                msg.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                JOptionPane.showMessageDialog(d, msg, "Search", JOptionPane.INFORMATION_MESSAGE);
            }
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER)); bottom.add(bSearchNow);
        d.add(p, BorderLayout.CENTER); d.add(bottom, BorderLayout.SOUTH); applyThemeToDialog(d); d.setVisible(true);
    }

    private void openEditDialog() {
        // custom input dialog so we can style the label/textfield for dark mode
        JPanel panel = new JPanel(new BorderLayout(6,6));
        panel.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
        JLabel lbl = new JLabel("Enter Roll Number to edit:"); lbl.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
        JTextField input = new JTextField(); input.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL); input.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
        try { input.setCaretColor(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT); } catch (Throwable ignore) {}
        panel.add(lbl, BorderLayout.NORTH); panel.add(input, BorderLayout.CENTER);
        int res = JOptionPane.showConfirmDialog(this, panel, "Edit", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        String roll = input.getText(); if (roll==null || roll.trim().isEmpty()) return; roll = roll.trim();
        List<Student> students = FileHandler.loadStudents(); Student target = null; for (Student s: students) if (s.getRollNumber().equalsIgnoreCase(roll)) { target = s; break; }
        if (target==null) { JOptionPane.showMessageDialog(this, "Student not found", "Edit", JOptionPane.INFORMATION_MESSAGE); return; }
        openEditDialogForStudent(target, students);
    }

    private void openEditDialogForStudent(Student target, List<Student> students) {
        JDialog d = new JDialog(this, "Edit Student - " + target.getRollNumber(), true); d.setSize(760,640); d.setLocationRelativeTo(this); d.setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout()); form.setBorder(new EmptyBorder(10,14,10,14)); GridBagConstraints gbc = new GridBagConstraints(); gbc.insets = new Insets(6,6,6,6); gbc.fill = GridBagConstraints.HORIZONTAL;
        int r = 0; JTextField tfRoll = new JTextField(target.getRollNumber()); tfRoll.setEnabled(false); labeledComponent(form, "Roll Number", tfRoll, gbc, r++);
        JTextField tfName = new JTextField(target.getName()); labeledComponent(form, "Full Name", tfName, gbc, r++);
        JTextField tfEmail = new JTextField(target.getEmail()); labeledComponent(form, "Email", tfEmail, gbc, r++);
        JTextField tfMarks = new JTextField(String.valueOf(target.getMarks())); labeledComponent(form, "Marks", tfMarks, gbc, r++);
        JComboBox<Department> cbDept = new JComboBox<>(Department.values()); cbDept.setSelectedItem(target.getDepartment()); labeledComponent(form, "Department", cbDept, gbc, r++);
        d.add(form, BorderLayout.CENTER);
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER)); JButton bSave = createAccentButton("Save", new Color(46,169,79)); JButton bCancel = createAccentButton("Cancel", new Color(200,50,50));
        bSave.addActionListener(e -> {
            String name = tfName.getText().trim(); String email = tfEmail.getText().trim(); String marksS = tfMarks.getText().trim();
            if (name.isEmpty()) { JOptionPane.showMessageDialog(d, "Name required", "Validation", JOptionPane.WARNING_MESSAGE); return; }
            if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) { JOptionPane.showMessageDialog(d, "Invalid email address", "Validation", JOptionPane.WARNING_MESSAGE); return; }
            double marks = 0; try { marks = Double.parseDouble(marksS); } catch (Exception ex) { JOptionPane.showMessageDialog(d, "Invalid marks", "Validation", JOptionPane.WARNING_MESSAGE); return; }
            target.setName(name); target.setEmail(email); target.setMarks(marks); target.setDepartment((Department) cbDept.getSelectedItem());
            FileHandler.saveStudents(students);
            setStatus("Student edited: " + target.getRollNumber()); writeLog("Student edited: " + target.getRollNumber());
            d.dispose();
        });
        bCancel.addActionListener(e -> d.dispose()); btns.add(bSave); btns.add(bCancel); d.add(btns, BorderLayout.SOUTH); applyThemeToDialog(d); applyThemeToContainer(d.getContentPane()); d.setVisible(true);
    }

    private void openDeleteDialog() {
        JPanel panel = new JPanel(new BorderLayout(6,6));
        panel.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
        JLabel lbl = new JLabel("Enter Roll Number to delete:"); lbl.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
        JTextField input = new JTextField(); input.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL); input.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
        try { input.setCaretColor(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT); } catch (Throwable ignore) {}
        panel.add(lbl, BorderLayout.NORTH); panel.add(input, BorderLayout.CENTER);
        int res = JOptionPane.showConfirmDialog(this, panel, "Delete", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        String roll = input.getText(); if (roll==null || roll.trim().isEmpty()) return; roll = roll.trim();
        List<Student> students = FileHandler.loadStudents(); Student target = null; for (Student s: students) if (s.getRollNumber().equalsIgnoreCase(roll)) { target = s; break; }
        if (target==null) { JOptionPane.showMessageDialog(this, "Student not found", "Delete", JOptionPane.INFORMATION_MESSAGE); return; }
        int ok = JOptionPane.showConfirmDialog(this, "Delete student " + target.getName() + "?","Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (ok==JOptionPane.YES_OPTION) {
            students.remove(target); FileHandler.saveStudents(students); setStatus("Student deleted: " + target.getRollNumber()); writeLog("Student deleted: " + target.getRollNumber());
        }
    }

    private void openStatsDialog() {
        List<Student> students = FileHandler.loadStudents(); int count = students.size(); double avg = 0; for (Student s: students) avg += s.getMarks(); if (count>0) avg /= count;
        String msg = "Students: " + count + "\nAverage marks: " + String.format("%.2f", avg);
        JOptionPane.showMessageDialog(this, msg, "Stats", JOptionPane.INFORMATION_MESSAGE);
        setStatus("Statistics viewed"); writeLog("Statistics viewed");
    }

        private class SquareButton extends JButton { private final Color base; private final Color hover; public SquareButton(String text, Color color) { super(text); this.base = color; this.hover = color.brighter(); setContentAreaFilled(false); setFocusPainted(false); setBorderPainted(false); setFont(new Font("Segoe UI", Font.BOLD, 16)); setForeground(Color.WHITE); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); setPreferredSize(new Dimension(140,140));
            setRolloverEnabled(true);
            addMouseListener(new MouseAdapter(){ public void mouseEntered(MouseEvent e){ repaint(); } public void mouseExited(MouseEvent e){ repaint(); } public void mousePressed(MouseEvent e){ repaint(); } public void mouseReleased(MouseEvent e){ repaint(); } });
        }
        @Override public Dimension getPreferredSize() { Dimension p = super.getPreferredSize(); int s = Math.max(p.width, p.height); s = Math.max(s, 120); return new Dimension(s,s); }
        @Override protected void paintComponent(Graphics g) { int size = Math.min(getWidth(), getHeight()); Graphics2D g2 = (Graphics2D) g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON); Color fill; if (getModel().isPressed() || getModel().isArmed()) fill = base.darker(); else if (getModel().isRollover()) fill = hover; else fill = base; g2.setColor(fill); int arc = 18; g2.fillRoundRect((getWidth()-size)/2,(getHeight()-size)/2,size,size,arc,arc); FontMetrics fm = g2.getFontMetrics(); String txt = getText(); int tx = getWidth()/2 - fm.stringWidth(txt)/2; int ty = getHeight()/2 - fm.getHeight()/2 + fm.getAscent(); // ensure button text contrasts with fill
            Color fg = contrastColor(fill);
            g2.setColor(fg);
            g2.setFont(getFont()); g2.drawString(txt, tx, ty); g2.dispose(); }
    }

    private class AddStudentDialog extends JDialog {
        private JTextField tfRoll, tfName, tfDob, tfEmail, tfPhone, tfMarks, tfFather, tfMother, tfGuardian, tfAdmission;
        private JComboBox<Department> cbDept; private JComboBox<String> cbGender, cbYear; private JTextArea taAddress;
        AddStudentDialog(JFrame owner) {
            super(owner, "Add Student", true);
            setSize(760,640);
            setLocationRelativeTo(owner);
            setLayout(new BorderLayout());

            JLabel header = new JLabel("Add Student", SwingConstants.CENTER);
            header.setFont(new Font("Segoe UI", Font.BOLD, 20));
            header.setBorder(new EmptyBorder(10,10,10,10));
            // ensure the dialog heading is always visible in dark theme (white) or uses light theme color
            header.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
            add(header, BorderLayout.NORTH);

            JPanel form = new JPanel(new GridBagLayout());
            form.setBorder(new EmptyBorder(10,14,10,14));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(6,6,6,6);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            int r = 0;

            tfRoll = labeledField(form, "Roll Number", gbc, r++);
            tfName = labeledField(form, "Full Name", gbc, r++);
            tfDob = labeledField(form, "Date of Birth (DD-MM-YYYY)", gbc, r++);
            cbGender = new JComboBox<>(new String[]{"Male","Female","Other"});
            labeledComponent(form, "Gender", cbGender, gbc, r++);
            tfEmail = labeledField(form, "Email", gbc, r++);
            tfPhone = labeledField(form, "Phone Number", gbc, r++);

            taAddress = new JTextArea(3,20);
            taAddress.setLineWrap(true);
            taAddress.setWrapStyleWord(true);
            labeledComponent(form, "Address", new JScrollPane(taAddress), gbc, r++);

            cbDept = new JComboBox<>(Department.values()); labeledComponent(form, "Department", cbDept, gbc, r++);
            cbYear = new JComboBox<>(new String[]{"1st","2nd","3rd","4th"}); labeledComponent(form, "Year of Study", cbYear, gbc, r++);
            tfMarks = labeledField(form, "Marks (out of 100)", gbc, r++);
            tfFather = labeledField(form, "Father's Name", gbc, r++);
            tfMother = labeledField(form, "Mother's Name", gbc, r++);
            tfGuardian = labeledField(form, "Guardian Contact Number", gbc, r++);
            tfAdmission = labeledField(form, "Admission Year", gbc, r++);

            add(form, BorderLayout.CENTER);

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER,12,12));
            // use the vibrant hex colors from the user's example for strong contrast
            JButton bAdd = createAccentButton("Add Student", new Color(0x2E,0xCC,0x71));
            JButton bClear = createAccentButton("Clear Form", new Color(0xE6,0x7E,0x22));
            JButton bBack = createAccentButton("Back to Dashboard", new Color(0x34,0x98,0xDB));
            // Ensure explicit visibility in dark theme per user's request (keep themes as-is otherwise)
            try {
                if (theme == Theme.DARK) {
                    bAdd.setBackground(new Color(39, 174, 96)); // green
                    bAdd.setForeground(Color.WHITE);
                    bAdd.setOpaque(true);

                    bClear.setBackground(new Color(211, 84, 0)); // orange
                    bClear.setForeground(Color.WHITE);
                    bClear.setOpaque(true);

                    bBack.setBackground(new Color(52, 152, 219)); // blue
                    bBack.setForeground(Color.WHITE);
                    bBack.setOpaque(true);
                }
            } catch (Throwable ignored) {}
            bAdd.addActionListener(e -> doAddStudent());
            bClear.addActionListener(e -> clearForm());
            bBack.addActionListener(e -> dispose());
            buttons.add(bAdd); buttons.add(bClear); buttons.add(bBack);
            add(buttons, BorderLayout.SOUTH);

            applyThemeToDialog(this);
        }
        private JTextField labeledField(JPanel p, String label, GridBagConstraints gbc, int row) { JTextField tf = new JTextField(); labeledComponent(p, label, tf, gbc, row); return tf; }
        private void labeledComponent(JPanel p, String label, Component comp, GridBagConstraints gbc, int row) {
            gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.28;
            JLabel l = new JLabel(label + ":"); l.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            // ensure label color contrasts with theme
            l.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
            p.add(l, gbc);
            gbc.gridx = 1; gbc.weightx = 0.72; gbc.gridwidth = 2;
            // tweak component colors for contrast
            if (comp instanceof JTextField) {
                comp.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
                comp.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                try { ((JTextField) comp).setCaretColor(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT); } catch (Throwable ignore) {}
            } else if (comp instanceof JScrollPane) {
                Component view = ((JScrollPane) comp).getViewport().getView();
                if (view instanceof JTextArea) {
                    view.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
                    view.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
                    try { ((JTextArea) view).setCaretColor(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT); } catch (Throwable ignore) {}
                }
            } else if (comp instanceof JComboBox) {
                comp.setBackground(theme == Theme.DARK ? DARK_PANEL : LIGHT_PANEL);
                comp.setForeground(theme == Theme.DARK ? DARK_TEXT : LIGHT_TEXT);
            }
            p.add(comp, gbc);
            gbc.gridwidth = 1;
        }
        private void clearForm() { tfRoll.setText(""); tfName.setText(""); tfDob.setText(""); tfEmail.setText(""); tfPhone.setText(""); taAddress.setText(""); tfMarks.setText(""); tfFather.setText(""); tfMother.setText(""); tfGuardian.setText(""); tfAdmission.setText(""); }
        private void doAddStudent() {
            String roll = tfRoll.getText().trim(); String name = tfName.getText().trim(); String email = tfEmail.getText().trim(); String phone = tfPhone.getText().trim(); String address = taAddress.getText().trim();
            if (roll.isEmpty() || name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill Roll Number and Full Name", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Address: must not be empty, at least 6 chars, and not numbers only
            if (address.isEmpty() || address.length() < 6 || address.matches("^\\d+$")) {
                JOptionPane.showMessageDialog(this, "Invalid address", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            // Email: validate format (must contain @ and a domain like .com/.org)
            if (!email.isEmpty()) {
                String eRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
                if (!email.matches(eRegex)) {
                    JOptionPane.showMessageDialog(this, "Invalid email address", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            // Phone: must be exactly 10 digits if provided
            if (!phone.isEmpty()) {
                String digits = phone.replaceAll("[^0-9]", "");
                if (!digits.matches("\\d{10}")) {
                    JOptionPane.showMessageDialog(this, "Invalid phone number", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            }
            try {
                Department dept = (Department) cbDept.getSelectedItem(); double marks = 0; try { marks = Double.parseDouble(tfMarks.getText().trim()); } catch (Exception ex) { }
                // include all collected fields when creating the Student so View shows them
                String dobVal = tfDob.getText().trim();
                String genderVal = (String) cbGender.getSelectedItem();
                String phoneVal = tfPhone.getText().trim();
                String addrVal = taAddress.getText().trim();
                String fatherVal = tfFather.getText().trim();
                String motherVal = tfMother.getText().trim();
                String guardianVal = tfGuardian.getText().trim();
                String admissionVal = tfAdmission.getText().trim();
                String yearVal = (String) cbYear.getSelectedItem();
                // duplicate check: same roll number or same DOB -> reject
                try {
                    List<Student> existing = FileHandler.loadStudents();
                    for (Student exs : existing) {
                        if (exs.getRollNumber() != null && exs.getRollNumber().equalsIgnoreCase(roll)) {
                            JOptionPane.showMessageDialog(this, "Already Registered!");
                            return;
                        }
                        // previous check used DOB; corrected to check admission year/date per user request
                        if (!admissionVal.isEmpty() && exs.getAdmissionYear() != null && exs.getAdmissionYear().equals(admissionVal)) {
                            JOptionPane.showMessageDialog(this, "Already Registered!");
                            return;
                        }
                    }
                } catch (Throwable ignored) {}

                Student s = new Student(roll, name, dept, email, marks, dobVal, genderVal, phoneVal, addrVal, fatherVal, motherVal, guardianVal, admissionVal, yearVal);
                try { FileHandler.addStudent(s); } catch (Throwable ex) { writeLog("Failed to add student: " + ex.getMessage()); }
                JOptionPane.showMessageDialog(this, "Student added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                setStatus("Student added: " + name);
                dispose();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error adding student: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE); }
        }
    }

    

    // choose black or white foreground depending on background luminance
    private Color contrastColor(Color bg) {
        // relative luminance per ITU-R BT.709
        double r = bg.getRed() / 255.0; double g = bg.getGreen() / 255.0; double b = bg.getBlue() / 255.0;
        double lum = 0.2126 * r + 0.7152 * g + 0.0722 * b;
        return lum < 0.55 ? Color.WHITE : Color.BLACK;
    }

    private JButton createAccentButton(String text, Color color, boolean forceContrast) {
        JButton b = new JButton(text);
        b.setBackground(color);
        Color fg = contrastColor(color);
        b.setForeground(fg);
        b.setOpaque(true);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(8,12,8,12));
        b.setMargin(new Insets(6,12,6,12));
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.addMouseListener(new MouseAdapter(){
            public void mouseEntered(MouseEvent e){
                Color nb = color.brighter(); b.setBackground(nb); b.setForeground(contrastColor(nb));
            }
            public void mouseExited(MouseEvent e){
                b.setBackground(color); b.setForeground(contrastColor(color));
            }
            public void mousePressed(MouseEvent e){ Color nb = color.darker(); b.setBackground(nb); b.setForeground(contrastColor(nb)); }
            public void mouseReleased(MouseEvent e){ b.setBackground(color); b.setForeground(contrastColor(color)); }
        });
        return b;
    }

    // convenience overload kept for backward compatibility
    private JButton createAccentButton(String text, Color color) { return createAccentButton(text, color, true); }
}
