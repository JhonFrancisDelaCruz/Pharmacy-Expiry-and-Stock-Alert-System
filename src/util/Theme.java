package util;

import java.awt.*;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.*;
import javax.swing.table.DefaultTableCellRenderer;

/** The look of the whole program: colors, fonts and styled Swing controls. */
public class Theme {

    public static final Color PAGE = new Color(244, 246, 248);
    public static final Color SURFACE = Color.WHITE;
    public static final Color LINE = new Color(223, 228, 233);
    public static final Color TEXT = new Color(28, 37, 46);
    public static final Color MUTED = new Color(98, 110, 123);
    public static final Color GREEN = new Color(14, 124, 82);
    public static final Color SIDEBAR = new Color(10, 54, 40);
    public static final Color RED = new Color(190, 40, 40);
    public static final Color AMBER = new Color(150, 88, 0);

    private Theme() {
    }

    public static Font font(int style, int size) {
        return new Font("Segoe UI", style, size);
    }

    /** Call once before any window is created. */
    public static void install() {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (ReflectiveOperationException | UnsupportedLookAndFeelException e) {
            // keep the default look and feel
        }
        for (String key : new String[]{"Label", "Button", "TextField", "PasswordField", "ComboBox", "Table",
            "TableHeader", "Spinner", "FormattedTextField", "CheckBox", "List"}) {
            UIManager.put(key + ".font", font(Font.PLAIN, 13));
            UIManager.put(key + ".foreground", TEXT);
        }
        for (String key : new String[]{"Panel", "OptionPane", "CheckBox"}) {
            UIManager.put(key + ".background", SURFACE);
        }
        UIManager.put("OptionPane.messageFont", font(Font.PLAIN, 13));
        UIManager.put("OptionPane.buttonFont", font(Font.BOLD, 12));
        UIManager.put("Button.background", SURFACE);
        UIManager.put("Button.gradient", null);
        UIManager.put("ComboBox.background", SURFACE);
        UIManager.put("TextField.background", SURFACE);
    }

    // ---------- buttons ----------

    public static JButton primary(JButton b) {
        return style(b, GREEN, Color.WHITE, GREEN);
    }

    public static JButton secondary(JButton b) {
        return style(b, SURFACE, TEXT, LINE);
    }

    public static JButton danger(JButton b) {
        return style(b, SURFACE, RED, new Color(240, 190, 190));
    }

    private static JButton style(JButton b, Color fill, Color text, Color edge) {
        b.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = smooth(g);
                boolean on = c.isEnabled();
                boolean hover = on && ((AbstractButton) c).getModel().isRollover();
                g2.setColor(!on ? LINE : hover ? shade(fill) : fill);
                g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.setColor(!on ? LINE : hover ? shade(edge) : edge);
                g2.drawRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 10, 10);
                g2.dispose();
                super.paint(g, c);
            }
        });
        flat(b);
        b.setForeground(text);
        b.setFont(font(Font.BOLD, 13));
        b.setBorder(new EmptyBorder(9, 16, 9, 16));
        return b;
    }

    /** A plain green text button that looks like a link, e.g. "Forgot password?". */
    public static JButton link(JButton b) {
        flat(b);
        b.setForeground(GREEN);
        b.setFont(font(Font.BOLD, 12));
        b.setBorder(new EmptyBorder(2, 0, 2, 0));
        return b;
    }

    /** A sidebar menu button. Set the client property "selected" to highlight it. */
    public static JButton nav(JButton b) {
        b.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                boolean selected = Boolean.TRUE.equals(c.getClientProperty("selected"));
                if (selected || ((AbstractButton) c).getModel().isRollover()) {
                    Graphics2D g2 = smooth(g);
                    g2.setColor(selected ? GREEN : new Color(255, 255, 255, 28));
                    g2.fillRoundRect(0, 0, c.getWidth(), c.getHeight(), 12, 12);
                    g2.dispose();
                }
                super.paint(g, c);
            }
        });
        flat(b);
        b.setForeground(Color.WHITE);
        b.setFont(font(Font.BOLD, 13));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(11, 16, 11, 16));
        return b;
    }

    private static void flat(JButton b) {
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setRolloverEnabled(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    // ---------- inputs ----------

    /** Rounded outline with an optional gray hint shown while the box is empty. */
    private static class RoundBorder extends AbstractBorder {

        private final String hint;

        RoundBorder(String hint) {
            this.hint = hint;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = smooth(g);
            Shape round = new RoundRectangle2D.Float(x + .5f, y + .5f, w - 1, h - 1, 10, 10);
            Area corners = new Area(new Rectangle(x, y, w, h));
            corners.subtract(new Area(round));
            g2.setColor(background(c.getParent()));
            g2.fill(corners);
            g2.setColor(c.isFocusOwner() ? GREEN : LINE);
            g2.draw(round);
            if (c instanceof JTextField field && hint != null && field.getText().isEmpty()) {
                g2.setColor(MUTED);
                g2.setFont(field.getFont());
                g2.drawString(hint, x + 12, y + (h + g2.getFontMetrics().getAscent()) / 2 - 2);
            }
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c, Insets i) {
            i.set(8, 12, 8, 12);
            return i;
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(8, 12, 8, 12);
        }
    }

    public static void field(JTextField f, String hint) {
        f.setBorder(new RoundBorder(hint));
        f.setBackground(SURFACE);
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent e) { f.repaint(); }
            @Override
            public void focusLost(java.awt.event.FocusEvent e) { f.repaint(); }
        });
    }

    public static void combo(JComboBox<?> box) {
        box.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                BasicArrowButton arrow = new BasicArrowButton(SwingConstants.SOUTH, SURFACE, SURFACE, MUTED, SURFACE);
                arrow.setBorder(new EmptyBorder(0, 0, 0, 0));
                return arrow;
            }
        });
        box.setBackground(SURFACE);
        box.setBorder(BorderFactory.createCompoundBorder(new RoundBorder(null), new EmptyBorder(-6, -6, -6, -6)));
    }

    public static void spinner(JSpinner spinner) {
        spinner.setBorder(new RoundBorder(null));
        spinner.setBackground(SURFACE);
        if (spinner.getEditor() instanceof JSpinner.DefaultEditor editor) {
            editor.setBackground(SURFACE);
            editor.getTextField().setBorder(null);
            editor.getTextField().setBackground(SURFACE);
        }
    }

    // ---------- layout ----------

    /** A white rounded box. */
    public static JPanel card(LayoutManager layout) {
        JPanel card = new JPanel(layout) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = smooth(g);
                g2.setColor(SURFACE);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.setColor(LINE);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 16, 16);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(14, 18, 14, 18));
        return card;
    }

    public static JPanel clear(LayoutManager layout) {
        JPanel panel = new JPanel(layout);
        panel.setOpaque(false);
        return panel;
    }

    /** Standard page: heading at the top, content under it, optional footer. */
    public static void page(JPanel root, JLabel title, String subtitle, JComponent actions,
            JComponent body, JComponent footer) {
        root.removeAll();
        root.setLayout(new BorderLayout(0, 18));
        root.setBackground(PAGE);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));
        root.setPreferredSize(new Dimension(940, 690));

        JPanel heading = clear(new GridLayout(0, 1, 0, 2));
        title.setFont(font(Font.BOLD, 24));
        title.setForeground(TEXT);
        JLabel under = new JLabel(subtitle);
        under.setForeground(MUTED);
        heading.add(title);
        heading.add(under);

        JPanel header = clear(new BorderLayout());
        header.add(heading, BorderLayout.WEST);
        if (actions != null) {
            JPanel holder = clear(new GridBagLayout());
            holder.add(actions);
            header.add(holder, BorderLayout.EAST);
        }
        root.add(header, BorderLayout.NORTH);
        root.add(body, BorderLayout.CENTER);
        if (footer != null) {
            root.add(footer, BorderLayout.SOUTH);
        }
    }

    /** Puts a table inside a card with a clean modern style. */
    public static JPanel table(JTable table, JScrollPane scroll) {
        table.setRowHeight(40);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(LINE);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(new Color(220, 241, 232));
        table.setSelectionForeground(TEXT);
        table.setFillsViewportHeight(true);
        table.setBackground(SURFACE);

        DefaultTableCellRenderer cells = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, selected, false, row, column);
                String text = String.valueOf(value);
                boolean status = text.equals("Expired") || text.equals("Near expiry") || text.equals("Low stock");
                setForeground(!status ? TEXT : text.equals("Expired") ? RED : AMBER);
                setFont(font(status ? Font.BOLD : Font.PLAIN, 13));
                setBorder(new EmptyBorder(0, 12, 0, 12));
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, cells);

        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean selected,
                    boolean focus, int row, int column) {
                super.getTableCellRendererComponent(t, value, false, false, row, column);
                setBackground(SURFACE);
                setForeground(MUTED);
                setFont(font(Font.BOLD, 12));
                setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, LINE), new EmptyBorder(0, 12, 0, 12)));
                return this;
            }
        });

        scroll.setBorder(new EmptyBorder(0, 0, 0, 0));
        scroll.getViewport().setBackground(SURFACE);
        scroll.getVerticalScrollBar().setPreferredSize(new Dimension(10, 0));
        scroll.getVerticalScrollBar().setUI(new BasicScrollBarUI() {
            @Override
            protected void configureScrollBarColors() {
                thumbColor = new Color(200, 207, 214);
                trackColor = SURFACE;
            }
            @Override
            protected JButton createDecreaseButton(int o) { return none(); }
            @Override
            protected JButton createIncreaseButton(int o) { return none(); }
            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = smooth(g);
                g2.setColor(thumbColor);
                g2.fillRoundRect(r.x + 2, r.y, r.width - 4, r.height, 6, 6);
                g2.dispose();
            }
            private JButton none() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                return b;
            }
        });

        JPanel card = card(new BorderLayout());
        card.setBorder(new EmptyBorder(8, 8, 8, 8));
        card.add(scroll);
        return card;
    }

    /** A summary box: small title with a large number. */
    public static JPanel stat(JLabel title, JLabel value, Color color) {
        title.setFont(font(Font.BOLD, 12));
        title.setForeground(MUTED);
        value.setFont(font(Font.BOLD, 30));
        value.setForeground(color);
        JPanel card = card(new GridLayout(0, 1, 0, 4));
        card.add(title);
        card.add(value);
        return card;
    }

    private static Graphics2D smooth(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        return g2;
    }

    private static Color shade(Color c) {
        return new Color((int) (c.getRed() * .93), (int) (c.getGreen() * .93), (int) (c.getBlue() * .93));
    }

    private static Color background(Component c) {
        // find the color behind a control, skipping see-through panels
        while (c != null && !c.isOpaque()) {
            if (c.getParent() != null && c instanceof JPanel p && p.getClass().isAnonymousClass()) {
                return SURFACE; // a card
            }
            c = c.getParent();
        }
        return c == null ? PAGE : c.getBackground();
    }
}
