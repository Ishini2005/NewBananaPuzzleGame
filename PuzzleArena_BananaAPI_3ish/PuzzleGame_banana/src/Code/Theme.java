package Code;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.*;

public class Theme {
    // Color Palette
    public static final Color BG_DARK        = new Color(13, 17, 35);
    public static final Color BG_CARD        = new Color(22, 28, 55);
    public static final Color BG_PANEL       = new Color(30, 38, 75);
    public static final Color ACCENT_PURPLE  = new Color(124, 77, 255);
    public static final Color ACCENT_CYAN    = new Color(0, 229, 255);
    public static final Color ACCENT_GREEN   = new Color(57, 255, 120);
    public static final Color ACCENT_ORANGE  = new Color(255, 145, 0);
    public static final Color ACCENT_RED     = new Color(255, 61, 87);
    public static final Color ACCENT_PINK    = new Color(255, 77, 166);
    public static final Color TEXT_PRIMARY   = new Color(240, 244, 255);
    public static final Color TEXT_SECONDARY = new Color(150, 160, 200);
    public static final Color TEXT_MUTED     = new Color(90, 100, 140);
    public static final Color BORDER_COLOR   = new Color(50, 60, 110);
    public static final Color GOLD           = new Color(255, 215, 0);
    public static final Color SILVER         = new Color(192, 192, 192);
    public static final Color BRONZE         = new Color(205, 127, 50);

    // Fonts
    public static Font fontTitle(int size)   { return new Font("Segoe UI", Font.BOLD, size); }
    public static Font fontBold(int size)    { return new Font("Segoe UI", Font.BOLD, size); }
    public static Font fontPlain(int size)   { return new Font("Segoe UI", Font.PLAIN, size); }
    public static Font fontMono(int size)    { return new Font("Consolas", Font.BOLD, size); }

    /** Gradient background panel */
    public static JPanel gradientPanel(Color c1, Color c2) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
    }

    /** Rounded card panel */
    public static JPanel cardPanel(int radius) {
        return new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_CARD);
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
    }

    /** Styled button */
    public static JButton button(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = hovered ? bg.brighter() : bg;
                g2.setColor(c);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.setColor(fg);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
            { addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(java.awt.event.MouseEvent e)  { hovered = false; repaint(); }
            }); }
        };
        btn.setFont(fontBold(14));
        btn.setForeground(fg);
        btn.setBackground(bg);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setOpaque(false);
        return btn;
    }

    /** Styled text field */
    public static JTextField textField(String placeholder) {
        JTextField tf = new JTextField(placeholder) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        tf.setOpaque(false);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_CYAN);
        tf.setFont(fontPlain(14));
        tf.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        tf.setPreferredSize(new Dimension(260, 42));
        return tf;
    }

    /** Styled password field */
    public static JPasswordField passwordField() {
        JPasswordField pf = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(BORDER_COLOR);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pf.setOpaque(false);
        pf.setForeground(TEXT_PRIMARY);
        pf.setCaretColor(ACCENT_CYAN);
        pf.setFont(fontPlain(14));
        pf.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        pf.setPreferredSize(new Dimension(260, 42));
        return pf;
    }

    public static JLabel label(String text, Color color, int size, int style) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(color);
        lbl.setFont(new Font("Segoe UI", style, size));
        return lbl;
    }
}
