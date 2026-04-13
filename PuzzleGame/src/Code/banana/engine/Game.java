package Code.banana.engine;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Random;

public class Game {
    private int solution;
    private BufferedImage image;

    public Game(int a, int b, int solution, String op) {
        this.solution = solution;
        this.image = createEquationImage(a, b, solution, op);
    }

    private BufferedImage createEquationImage(int a, int b, int sol, String op) {
        int w = 500, h = 200;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background
        GradientPaint gp = new GradientPaint(0, 0, new Color(22, 28, 55), w, h, new Color(30, 38, 75));
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w, h, 20, 20);
        g2.setColor(new Color(50, 60, 110));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(1, 1, w-2, h-2, 20, 20);

        // Equation text
        Font font = new Font("Segoe UI", Font.BOLD, 56);
        g2.setFont(font);
        FontMetrics fm = g2.getFontMetrics();

        String questionText = a + " " + op + " ? = " + b;
        int tx = (w - fm.stringWidth(questionText)) / 2;
        int ty = h / 2 + fm.getAscent() / 2 - 15;

        // Shadow
        g2.setColor(new Color(0, 0, 0, 100));
        g2.drawString(questionText, tx + 2, ty + 2);
        // Main text gradient
        g2.setPaint(new GradientPaint(tx, ty-40, new Color(0, 229, 255), tx+fm.stringWidth(questionText), ty, new Color(124, 77, 255)));
        g2.drawString(questionText, tx, ty);

        // Subtitle
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2.setColor(new Color(150, 160, 200));
        String sub = "Find the missing value (0-9)";
        int sx = (w - g2.getFontMetrics().stringWidth(sub)) / 2;
        g2.drawString(sub, sx, ty + 38);

        g2.dispose();
        return img;
    }

    public int getSolution()      { return solution; }
    public BufferedImage getImage() { return image; }
}
