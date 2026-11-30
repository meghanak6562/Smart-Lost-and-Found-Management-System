import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Shared visual theme, typography, rounded components, vector icons, and table styling
 * for the Smart Lost and Found desktop application (Navy Blue & White theme).
 */
public final class UITheme {
    // Core Navy Blue & White Color Palette
    public static final Color NAVY_DARK = new Color(15, 39, 68);
    public static final Color NAVY_PRIMARY = new Color(22, 58, 107);
    public static final Color NAVY_HOVER = new Color(31, 78, 140);
    public static final Color NAVY_ACTIVE = new Color(37, 99, 175);
    public static final Color SKY_ACCENT = new Color(96, 165, 250);

    public static final Color BG_LIGHT = new Color(244, 247, 251);
    public static final Color CARD_WHITE = Color.WHITE;
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color SELECTION_BG = new Color(219, 234, 254);

    public static final Color BORDER_SUBTLE = new Color(220, 228, 240);
    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_MUTED = new Color(71, 85, 105);
    public static final Color TEXT_NAV_MUTED = new Color(203, 213, 225);

    // Semantic Status & Stat Accent Colors
    public static final Color LOST_ACCENT = new Color(217, 119, 6);
    public static final Color LOST_BADGE_BG = new Color(254, 243, 199);
    public static final Color LOST_BADGE_FG = new Color(146, 64, 14);

    public static final Color FOUND_ACCENT = new Color(29, 78, 216);
    public static final Color FOUND_BADGE_BG = new Color(219, 234, 254);
    public static final Color FOUND_BADGE_FG = new Color(30, 64, 175);

    public static final Color CLAIMED_ACCENT = new Color(21, 128, 61);
    public static final Color CLAIMED_BADGE_BG = new Color(220, 252, 231);
    public static final Color CLAIMED_BADGE_FG = new Color(22, 101, 52);

    public static final Color DANGER_RED = new Color(185, 28, 28);

    // Consistent Typography (Segoe UI is standard on Windows)
    public static final Font FONT_APP_TITLE = new Font("Segoe UI", Font.BOLD, 18);
    public static final Font FONT_PAGE_TITLE = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_SECTION_TITLE = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_STAT_VALUE = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font FONT_LABEL = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FONT_BUTTON = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_NAV = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_TABLE_HEADER = new Font("Segoe UI", Font.BOLD, 13);

    private UITheme() {
    }

    /**
     * Panel with rounded corners, white/custom background, subtle border, and optional top accent bar.
     */
    public static class RoundedPanel extends JPanel {
        private final int arc;
        private Color borderColor;
        private Color topAccentColor;

        public RoundedPanel() {
            this(16, CARD_WHITE, BORDER_SUBTLE);
        }

        public RoundedPanel(int arc, Color background, Color borderColor) {
            this.arc = arc;
            this.borderColor = borderColor;
            setOpaque(false);
            setBackground(background);
        }

        public void setTopAccentColor(Color topAccentColor) {
            this.topAccentColor = topAccentColor;
            repaint();
        }

        public void setBorderColor(Color borderColor) {
            this.borderColor = borderColor;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D shape = new RoundRectangle2D.Float(0, 0, w - 1f, h - 1f, arc, arc);

            g2.setColor(getBackground());
            g2.fill(shape);

            if (topAccentColor != null) {
                g2.setClip(shape);
                g2.setColor(topAccentColor);
                g2.fillRect(0, 0, w, 5);
                g2.setClip(null);
            }

            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(shape);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Rounded modern button supporting primary navy, secondary outline, and success variants.
     */
    public static class RoundedButton extends JButton {
        public enum Style { PRIMARY, SECONDARY, SUCCESS }

        private final Style style;
        private boolean hovered = false;
        private boolean pressed = false;

        public RoundedButton(String text, Style style) {
            super(text);
            this.style = style;
            setFont(FONT_BUTTON);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setMargin(new Insets(10, 18, 10, 18));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    hovered = true;
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    hovered = false;
                    pressed = false;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    pressed = true;
                    repaint();
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    pressed = false;
                    repaint();
                }
            });
        }

        @Override
        public Dimension getPreferredSize() {
            Dimension d = super.getPreferredSize();
            return new Dimension(Math.max(d.width + 10, 110), Math.max(d.height + 4, 38));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color bg;
            Color fg;
            Color border = null;

            if (!isEnabled()) {
                bg = new Color(226, 232, 240);
                fg = new Color(148, 163, 184);
            } else if (style == Style.PRIMARY) {
                bg = pressed ? NAVY_DARK : (hovered ? NAVY_HOVER : NAVY_PRIMARY);
                fg = Color.WHITE;
            } else if (style == Style.SUCCESS) {
                Color base = CLAIMED_ACCENT;
                bg = pressed ? new Color(15, 95, 45) : (hovered ? new Color(22, 150, 72) : base);
                fg = Color.WHITE;
            } else {
                bg = pressed ? SELECTION_BG : (hovered ? ROW_ALT : CARD_WHITE);
                fg = NAVY_PRIMARY;
                border = NAVY_PRIMARY;
            }

            setForeground(fg);
            int w = getWidth();
            int h = getHeight();
            RoundRectangle2D rect = new RoundRectangle2D.Float(0, 0, w - 1f, h - 1f, 12, 12);

            g2.setColor(bg);
            g2.fill(rect);

            if (border != null) {
                g2.setColor(border);
                g2.setStroke(new BasicStroke(1.2f));
                g2.draw(rect);
            }

            g2.dispose();
            super.paintComponent(g);
        }
    }

    /**
     * Crisp vector icons drawn via Graphics2D so sidebar icons always render cleanly on Windows.
     */
    public static class NavIcon implements Icon {
        public enum Type {
            LOGO, DASHBOARD, REPORT_LOST, REPORT_FOUND, LOST_LIST,
            FOUND_LIST, SEARCH, MATCHES, CLAIM, EXIT
        }

        private final Type type;
        private final int size;
        private Color color;

        public NavIcon(Type type, int size, Color color) {
            this.type = type;
            this.size = size;
            this.color = color;
        }

        public void setColor(Color color) {
            this.color = color;
        }

        @Override
        public int getIconWidth() { return size; }

        @Override
        public int getIconHeight() { return size; }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(Math.max(1.6f, size / 10f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.translate(x, y);

            int s = size;
            switch (type) {
                case LOGO -> {
                    g2.drawRoundRect(2, 2, s - 4, s - 4, 8, 8);
                    g2.drawOval(s / 4, s / 4, s / 2 - 2, s / 2 - 2);
                    g2.drawLine(s / 2 + 2, s / 2 + 2, s - 6, s - 6);
                }
                case DASHBOARD -> {
                    int box = (s - 6) / 2;
                    g2.drawRoundRect(2, 2, box, box, 3, 3);
                    g2.drawRoundRect(s - box - 2, 2, box, box, 3, 3);
                    g2.drawRoundRect(2, s - box - 2, box, box, 3, 3);
                    g2.drawRoundRect(s - box - 2, s - box - 2, box, box, 3, 3);
                }
                case REPORT_LOST -> {
                    g2.drawOval(2, 2, s - 4, s - 4);
                    g2.drawLine(s / 2, 5, s / 2, s - 7);
                    g2.fillOval(s / 2 - 1, s - 5, 3, 3);
                }
                case REPORT_FOUND -> {
                    g2.drawRoundRect(2, 2, s - 4, s - 4, 4, 4);
                    g2.drawLine(s / 2, 5, s / 2, s - 5);
                    g2.drawLine(5, s / 2, s - 5, s / 2);
                }
                case LOST_LIST -> {
                    for (int row = 0; row < 3; row++) {
                        int ry = 4 + row * 5;
                        g2.fillOval(2, ry - 1, 3, 3);
                        g2.drawLine(7, ry, s - 2, ry);
                    }
                }
                case FOUND_LIST -> {
                    g2.drawRoundRect(3, 2, s - 6, s - 4, 3, 3);
                    g2.drawLine(6, 7, s - 6, 7);
                    g2.drawLine(6, 11, s - 6, 11);
                    g2.drawLine(6, 15, s - 8, 15);
                }
                case SEARCH -> {
                    int r = s - 7;
                    g2.drawOval(2, 2, r, r);
                    g2.drawLine(r, r, s - 2, s - 2);
                }
                case MATCHES -> {
                    g2.drawOval(2, 4, s - 8, s - 8);
                    g2.drawOval(6, 4, s - 8, s - 8);
                }
                case CLAIM -> {
                    g2.drawOval(2, 2, s - 4, s - 4);
                    g2.drawLine(5, s / 2, s / 2 - 1, s - 5);
                    g2.drawLine(s / 2 - 1, s - 5, s - 5, 6);
                }
                case EXIT -> {
                    g2.drawLine(s / 2, 3, 3, 3);
                    g2.drawLine(3, 3, 3, s - 3);
                    g2.drawLine(3, s - 3, s / 2, s - 3);
                    g2.drawLine(7, s / 2, s - 2, s / 2);
                    g2.drawLine(s - 5, s / 2 - 3, s - 2, s / 2);
                    g2.drawLine(s - 5, s / 2 + 3, s - 2, s / 2);
                }
            }
            g2.dispose();
        }
    }

    public static JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(FONT_BODY);
        field.setForeground(TEXT_PRIMARY);
        field.setBackground(CARD_WHITE);
        field.setCaretColor(NAVY_PRIMARY);
        applyInputBorder(field, false);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) { applyInputBorder(field, true); }
            @Override
            public void focusLost(FocusEvent e) { applyInputBorder(field, false); }
        });
        return field;
    }

    public static JTextArea createTextArea(int rows) {
        JTextArea area = new JTextArea(rows, 20);
        area.setFont(FONT_BODY);
        area.setForeground(TEXT_PRIMARY);
        area.setBackground(CARD_WHITE);
        area.setCaretColor(NAVY_PRIMARY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        return area;
    }

    public static JScrollPane wrapTextArea(JTextArea area) {
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true));
        area.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                scroll.setBorder(BorderFactory.createLineBorder(NAVY_PRIMARY, 2, true));
            }
            @Override
            public void focusLost(FocusEvent e) {
                scroll.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true));
            }
        });
        return scroll;
    }

    private static void applyInputBorder(JTextField field, boolean focused) {
        Border line = focused
                ? BorderFactory.createLineBorder(NAVY_PRIMARY, 2, true)
                : BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true);
        Border pad = focused
                ? BorderFactory.createEmptyBorder(7, 11, 7, 11)
                : BorderFactory.createEmptyBorder(8, 12, 8, 12);
        field.setBorder(BorderFactory.createCompoundBorder(line, pad));
    }

    /**
     * Applies consistent Navy & White styling to any JTable and wraps it in a clean JScrollPane.
     */
    public static JScrollPane styleTable(JTable table, int statusColumnIndex, int typeColumnIndex) {
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(CARD_WHITE);
        table.setRowHeight(36);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(new Color(235, 240, 247));
        table.setSelectionBackground(SELECTION_BG);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(0, 40));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(tbl, value, false, false, row, column);
                label.setBackground(NAVY_PRIMARY);
                label.setForeground(Color.WHITE);
                label.setFont(FONT_TABLE_HEADER);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                label.setHorizontalAlignment(SwingConstants.LEFT);
                return label;
            }
        });

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, false, row, column);
                label.setFont(FONT_BODY);
                label.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));

                if (!isSelected) {
                    label.setBackground(row % 2 == 0 ? CARD_WHITE : ROW_ALT);
                    label.setForeground(TEXT_PRIMARY);
                }

                String text = value == null ? "" : value.toString();
                if (column == statusColumnIndex) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(FONT_LABEL);
                    if (!isSelected) {
                        if ("CLAIMED".equalsIgnoreCase(text)) {
                            label.setBackground(CLAIMED_BADGE_BG);
                            label.setForeground(CLAIMED_BADGE_FG);
                        } else {
                            label.setBackground(LOST_BADGE_BG);
                            label.setForeground(LOST_BADGE_FG);
                        }
                    }
                } else if (column == typeColumnIndex) {
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    label.setFont(FONT_LABEL);
                    if (!isSelected) {
                        if ("FOUND".equalsIgnoreCase(text)) {
                            label.setBackground(FOUND_BADGE_BG);
                            label.setForeground(FOUND_BADGE_FG);
                        } else {
                            label.setBackground(LOST_BADGE_BG);
                            label.setForeground(LOST_BADGE_FG);
                        }
                    }
                } else {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                }
                return label;
            }
        };

        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(Integer.class, cellRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1));
        scrollPane.getViewport().setBackground(CARD_WHITE);
        return scrollPane;
    }

    /**
     * Displays a clean dialog showing the complete details of an Item.
     */
    public static void showItemDetailsDialog(Component parent, Item item) {
        if (item == null) {
            return;
        }
        String details = String.format(
                "Type: %s%nItem ID: %d%nName: %s%nLocation: %s%nReported Date: %s%nStatus: %s%n%nDescription:%n%s",
                item.getType(),
                item.getId(),
                item.getName(),
                item.getLocation(),
                item.getReportedDate(),
                item.getStatus(),
                item.getDescription()
        );
        JTextArea area = new JTextArea(details);
        area.setEditable(false);
        area.setFont(FONT_BODY);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(BG_LIGHT);
        area.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        area.setPreferredSize(new Dimension(380, 190));

        JOptionPane.showMessageDialog(
                parent,
                new JScrollPane(area),
                item.getType() + " Item #" + item.getId() + " Details",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    /**
     * Helper to build consistent page header blocks across screens.
     */
    public static JPanel createPageHeader(String titleText, String subtitleText, Component rightAction) {
        JPanel header = new JPanel(new java.awt.BorderLayout(12, 4));
        header.setOpaque(false);

        JPanel textBlock = new JPanel();
        textBlock.setOpaque(false);
        textBlock.setLayout(new javax.swing.BoxLayout(textBlock, javax.swing.BoxLayout.Y_AXIS));

        JLabel title = new JLabel(titleText);
        title.setFont(FONT_PAGE_TITLE);
        title.setForeground(NAVY_DARK);

        JLabel subtitle = new JLabel(subtitleText);
        subtitle.setFont(FONT_BODY);
        subtitle.setForeground(TEXT_MUTED);

        textBlock.add(title);
        textBlock.add(javax.swing.Box.createVerticalStrut(3));
        textBlock.add(subtitle);

        header.add(textBlock, java.awt.BorderLayout.CENTER);
        if (rightAction != null) {
            JPanel rightWrapper = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 0, 0));
            rightWrapper.setOpaque(false);
            rightWrapper.add(rightAction);
            header.add(rightWrapper, java.awt.BorderLayout.EAST);
        }
        return header;
    }

    /**
     * Fits a pill-like label width safely if needed.
     */
    public static int measureTextWidth(Font font, String text) {
        Component c = new JLabel();
        FontMetrics fm = c.getFontMetrics(font);
        return fm.stringWidth(text);
    }
}
