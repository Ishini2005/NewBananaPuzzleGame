package Code.banana.engine;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URL;
import javax.imageio.ImageIO;

/**
 * Game — holds one Banana API puzzle.
 *
 * Two construction paths:
 *   1. new Game(imageUrl, solution)        ← from real Banana API (image fetched from URL)
 *   2. new Game(null, a, b, solution, op)  ← offline fallback (image drawn locally)
 *
 * Banana API docs: https://marcconrad.com/uob/banana/doc.php
 */
public class Game {

    private final int           solution;
    private BufferedImage       image;

    // ── Constructor for REAL Banana API response ─────────────────────────────
    /**
     * @param imageUrl  URL returned by https://marcconrad.com/uob/banana/api.php?out=json
     *                  e.g. "https://marcconrad.com/uob/banana/q/abc123.png"
     *                  Pass null to fall back to local drawing.
     * @param solution  The correct digit (0-9) returned by the API
     */
    public Game(String imageUrl, int solution) {
        this.solution = solution;
        if (imageUrl != null && !imageUrl.isEmpty()) {
            this.image = fetchImageFromUrl(imageUrl);
        }
        // If fetch failed or url was null, image stays null — EquationGame handles this
    }

    // ── Constructor for OFFLINE fallback (locally drawn equation) ───────────
    /**
     * @param imageUrl  Pass null to use local drawing
     */
    public Game(String imageUrl, int a, int b, int solution, String op) {
        this.solution = solution;
        if (imageUrl != null) {
            this.image = fetchImageFromUrl(imageUrl);
        } else {
            this.image = drawLocalEquation(a, b, op);
        }
    }

    // ── Kept for backward compatibility with any code that calls new Game(a,b,sol,op) ──
    public Game(int a, int b, int solution, String op) {
        this.solution = solution;
        this.image    = drawLocalEquation(a, b, op);
    }

    // ── Fetch image from Banana API URL ─────────────────────────────────────
    /**
     * Downloads the PNG image served by the Banana API.
     * URL format: https://marcconrad.com/uob/banana/q/<hash>.png
     */
    private BufferedImage fetchImageFromUrl(String imageUrl) {
        try {
            System.out.println("[BananaAPI] Fetching image: " + imageUrl);
            URL url = new URL(imageUrl);
            BufferedImage img = ImageIO.read(url);
            if (img != null) {
                System.out.println("[BananaAPI] Image loaded OK  ("
                        + img.getWidth() + "x" + img.getHeight() + ")");
            }
            return img;
        } catch (IOException e) {
            System.err.println("[BananaAPI] Image fetch failed: " + e.getMessage());
            return null;
        }
    }

    // ── Draw equation locally (offline fallback) ─────────────────────────────
    /**
     * Renders a simple "a op ? = b" equation as a styled BufferedImage.
     * Used when the Banana API is unreachable.
     */
    private BufferedImage drawLocalEquation(int a, int b, String op) {
        int w = 500, h = 200;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,      RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Background gradient
        GradientPaint gp = new GradientPaint(0, 0, new Color(22, 28, 55),
                                             w, h, new Color(30, 38, 75));
        g2.setPaint(gp);
        g2.fillRoundRect(0, 0, w, h, 20, 20);
        g2.setColor(new Color(50, 60, 110));
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(1, 1, w-2, h-2, 20, 20);

        // Offline badge
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        g2.setColor(new Color(255, 145, 0, 180));
        g2.drawString("[ offline — API unavailable ]", 10, 18);

        // Equation text
        g2.setFont(new Font("Segoe UI", Font.BOLD, 56));
        FontMetrics fm  = g2.getFontMetrics();
        String text = a + " " + op + " ? = " + b;
        int tx = (w - fm.stringWidth(text)) / 2;
        int ty = h / 2 + fm.getAscent() / 2 - 15;

        g2.setColor(new Color(0, 0, 0, 100));
        g2.drawString(text, tx + 2, ty + 2);

        g2.setPaint(new GradientPaint(tx, ty-40, new Color(0, 229, 255),
                                     tx + fm.stringWidth(text), ty, new Color(124, 77, 255)));
        g2.drawString(text, tx, ty);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        g2.setColor(new Color(150, 160, 200));
        String sub = "Find the missing value (0-9)";
        int sx = (w - g2.getFontMetrics().stringWidth(sub)) / 2;
        g2.drawString(sub, sx, ty + 38);

        g2.dispose();
        return img;
    }

    // ── Getters ──────────────────────────────────────────────────────────────
    public int           getSolution() { return solution; }
    public BufferedImage getImage()    { return image;    }
}
