package Code;

import Code.banana.engine.Session;
import Code.database.DataBaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class PictureMatchGame extends JFrame {
    private DataBaseManager dbManager;
    private String username;
    private int gridSize;
    private String difficulty;
    private int hintsLeft;
    private int timeLeft;
    private int score = 0;
    private int matchedPairs = 0;
    private long startTime;

    private JButton firstClicked  = null;
    private JButton secondClicked = null;
    private boolean lockClicks    = false;

    private javax.swing.Timer gameTimer;
    private JLabel timerLabel, scoreLabel, hintLabel, pairsLabel;
    private ArrayList<JButton> buttons = new ArrayList<>();
    private ArrayList<String> emojiMap = new ArrayList<>();

    // Emoji sets
    private static final String[] ANIMALS = {
        "🐶","🐱","🐭","🐹","🐰","🐻","🐼","🐨","🐯","🦁",
        "🐮","🐷","🐸","🐵","🐔","🐧","🐦","🦆","🦉","🦊",
        "🐺","🐗","🐴","🦄","🐝","🐛","🦋","🐌","🐞","🐜",
        "🐢","🦎","🐍","🦕","🦖","🦎","🐊","🦈","🐬","🐳"
    };
    private static final String[] FRUITS = {
        "🍎","🍊","🍋","🍇","🍓","🍒","🍑","🥭","🍍","🥥",
        "🍌","🍉","🍈","🍐","🫐","🥝","🍅","🫒","🥑","🍆"
    };
    private static final String[] MIXED = {
        "⭐","🌙","☀️","🌈","🌺","🌸","🌼","🌻","🍀","🌿",
        "🎈","🎁","🎉","🎊","🎶","🎸","🎺","🎻","🎯","🎲"
    };

    public PictureMatchGame(DataBaseManager dbManager, String username, int gridSize, String difficulty) {
        this.dbManager  = dbManager;
        this.username   = username;
        this.gridSize   = gridSize;
        this.difficulty = difficulty;
        switch (difficulty) {
            case "easy":         hintsLeft = 6; timeLeft = 120; break;
            case "intermediate": hintsLeft = 4; timeLeft = 90;  break;
            case "advanced":     hintsLeft = 3; timeLeft = 60;  break;
        }
        startTime = System.currentTimeMillis();
        buildUI();
        startTimer();
    }

    private void buildUI() {
        setTitle("Picture Match - " + difficulty.substring(0,1).toUpperCase() + difficulty.substring(1));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        int baseSize = 80 + gridSize * 50;
        setSize(Math.max(700, baseSize + 100), Math.max(700, baseSize + 160));
        setMinimumSize(new Dimension(600, 600));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(10, 14, 35));
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // Top bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));

        JLabel titleLbl = Theme.label("🃏 Picture Match", Theme.ACCENT_PURPLE, 18, Font.BOLD);
        topBar.add(titleLbl, BorderLayout.WEST);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 0));
        statsPanel.setOpaque(false);

        pairsLabel  = buildStatLabel("Pairs", "0/" + (gridSize * gridSize / 2), Theme.TEXT_PRIMARY);
        scoreLabel  = buildStatLabel("Score", "0", Theme.GOLD);
        hintLabel   = buildStatLabel("Hints", String.valueOf(hintsLeft), Theme.ACCENT_CYAN);
        timerLabel  = buildStatLabel("Time", timeLeft + "s", Theme.ACCENT_GREEN);

        statsPanel.add(pairsLabel);
        statsPanel.add(scoreLabel);
        statsPanel.add(hintLabel);
        statsPanel.add(timerLabel);
        topBar.add(statsPanel, BorderLayout.EAST);

        root.add(topBar, BorderLayout.NORTH);

        // Grid
        JPanel gridPanel = new JPanel(new GridLayout(gridSize, gridSize, 8, 8));
        gridPanel.setOpaque(false);
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        // Build emoji list
        String[] pool = difficulty.equals("easy") ? ANIMALS : (difficulty.equals("intermediate") ? FRUITS : MIXED);
        ArrayList<String> emojis = new ArrayList<>();
        int needed = (gridSize * gridSize) / 2;
        for (int i = 0; i < needed; i++) emojis.add(pool[i % pool.length]);
        emojis.addAll(new ArrayList<>(emojis));
        Collections.shuffle(emojis);
        emojiMap.addAll(emojis);

        for (int i = 0; i < gridSize * gridSize; i++) {
            final int idx = i;
            JButton btn = createCardButton(idx);
            buttons.add(btn);
            gridPanel.add(btn);
        }

        JScrollPane gridScroll = new JScrollPane(gridPanel);
        gridScroll.setOpaque(false);
        gridScroll.getViewport().setOpaque(false);
        gridScroll.setBorder(null);
        root.add(gridScroll, BorderLayout.CENTER);

        // Bottom bar
        JPanel bottomBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 10));
        bottomBar.setOpaque(false);

        JButton hintBtn = Theme.button("Use Hint (" + hintsLeft + ")", Theme.ACCENT_CYAN, Theme.BG_DARK);
        hintBtn.setPreferredSize(new Dimension(150, 38));
        hintBtn.addActionListener(e -> useHint(hintBtn));

        JButton backBtn = Theme.button("Quit", Theme.ACCENT_RED, Color.WHITE);
        backBtn.setPreferredSize(new Dimension(80, 38));
        backBtn.addActionListener(e -> { gameTimer.stop(); dispose(); new GameHub(dbManager); });

        bottomBar.add(hintBtn);
        bottomBar.add(backBtn);
        root.add(bottomBar, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JButton createCardButton(int idx) {
        JButton btn = new JButton("❓") {
            private boolean hovered = false;
            private boolean flipped = false;

            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { if (isEnabled()) { hovered = true; repaint(); } }
                    public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
                putClientProperty("flipped", false);
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean isFlipped = Boolean.TRUE.equals(getClientProperty("flipped"));
                Color bg = !isEnabled() ? new Color(30, 50, 30) :
                           isFlipped  ? Theme.BG_PANEL :
                           hovered    ? new Color(60, 40, 100) : new Color(30, 20, 60);
                Color border = !isEnabled() ? Theme.ACCENT_GREEN :
                               isFlipped    ? Theme.ACCENT_PURPLE : Theme.BORDER_COLOR;

                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(border);
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 14, 14);

                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, Math.min(getWidth(), getHeight()) - 20));
                FontMetrics fm = g2.getFontMetrics();
                String txt = getText();
                int tx = (getWidth() - fm.stringWidth(txt)) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2 - 2;
                g2.drawString(txt, tx, ty);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        btn.addActionListener(e -> handleClick(btn, idx));
        return btn;
    }

    private JLabel buildStatLabel(String title, String value, Color color) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JLabel v = Theme.label(value, color, 16, Font.BOLD);
        JLabel t = Theme.label(title, Theme.TEXT_MUTED, 10, Font.PLAIN);
        v.setHorizontalAlignment(SwingConstants.CENTER);
        t.setHorizontalAlignment(SwingConstants.CENTER);
        p.add(v, BorderLayout.CENTER);
        p.add(t, BorderLayout.SOUTH);
        p.setPreferredSize(new Dimension(70, 40));
        // Store value label for updates
        p.putClientProperty("valueLabel", v);
        // We return the value label but wrap in panel trick: return JLabel that contains panel
        JLabel wrapper = new JLabel() {
            @Override public void setText(String text) { v.setText(text); }
            @Override public String getText() { return v.getText(); }
        };
        // Actually just add p to a container - return p disguised
        return v; // Return value label for easy update
    }

    private void handleClick(JButton btn, int idx) {
        if (lockClicks) return;
        if (!btn.isEnabled()) return;
        if (btn == firstClicked) return;
        if (Boolean.TRUE.equals(btn.getClientProperty("flipped"))) return;

        btn.putClientProperty("flipped", true);
        btn.setText(emojiMap.get(idx));
        btn.repaint();

        if (firstClicked == null) {
            firstClicked = btn;
        } else {
            secondClicked = btn;
            lockClicks = true;

            int firstIdx  = buttons.indexOf(firstClicked);
            int secondIdx = buttons.indexOf(secondClicked);
            boolean match = emojiMap.get(firstIdx).equals(emojiMap.get(secondIdx));

            if (match) {
                firstClicked.setEnabled(false);
                secondClicked.setEnabled(false);
                score += (difficulty.equals("advanced") ? 30 : difficulty.equals("intermediate") ? 20 : 10);
                matchedPairs++;
                scoreLabel.setText(String.valueOf(score));
                pairsLabel.setText(matchedPairs + "/" + (gridSize * gridSize / 2));
                firstClicked = null; secondClicked = null;
                lockClicks = false;

                if (matchedPairs == gridSize * gridSize / 2) endGame(true);
            } else {
                JButton f = firstClicked, s = secondClicked;
                new javax.swing.Timer(900, e -> {
                    f.putClientProperty("flipped", false);
                    s.putClientProperty("flipped", false);
                    f.setText("❓"); s.setText("❓");
                    f.repaint(); s.repaint();
                    firstClicked = null; secondClicked = null;
                    lockClicks = false;
                    ((javax.swing.Timer) e.getSource()).stop();
                }).start();
            }
        }
    }

    private void useHint(JButton hintBtn) {
        if (hintsLeft <= 0) { JOptionPane.showMessageDialog(this, "No hints left!"); return; }
        hintsLeft--;
        hintLabel.setText(hintsLeft + "");
        hintBtn.setText("Use Hint (" + hintsLeft + ")");

        // Briefly reveal all unmatched cards
        ArrayList<JButton> toReveal = new ArrayList<>();
        for (int i = 0; i < buttons.size(); i++) {
            JButton b = buttons.get(i);
            if (b.isEnabled() && !Boolean.TRUE.equals(b.getClientProperty("flipped"))) {
                b.putClientProperty("flipped", true);
                b.setText(emojiMap.get(i));
                b.repaint();
                toReveal.add(b);
            }
        }
        lockClicks = true;
        new javax.swing.Timer(1800, e -> {
            for (JButton b : toReveal) {
                if (b.isEnabled()) {
                    b.putClientProperty("flipped", false);
                    b.setText("❓");
                    b.repaint();
                }
            }
            lockClicks = false;
            if (firstClicked != null) { firstClicked.putClientProperty("flipped", false); firstClicked.setText("❓"); firstClicked = null; }
            if (secondClicked != null) { secondClicked.putClientProperty("flipped", false); secondClicked.setText("❓"); secondClicked = null; }
            ((javax.swing.Timer) e.getSource()).stop();
        }).start();
    }

    private void startTimer() {
        gameTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText(timeLeft + "s");
            if (timeLeft <= 10) timerLabel.setForeground(Theme.ACCENT_RED);
            else if (timeLeft <= 30) timerLabel.setForeground(Theme.ACCENT_ORANGE);
            if (timeLeft <= 0) { gameTimer.stop(); endGame(false); }
        });
        gameTimer.start();
    }

    private void endGame(boolean won) {
        gameTimer.stop();
        int elapsed = (int)((System.currentTimeMillis() - startTime) / 1000);

        if (!Session.isGuest() && dbManager.isConnected()) {
            dbManager.saveScore(username, score, elapsed, "picture_match", difficulty);
        }

        String msg = won
            ? "🎉 Congratulations!\nAll pairs matched!\nScore: " + score + "\nTime: " + elapsed + "s"
            : "⏰ Time's Up!\nScore: " + score + "\nPairs found: " + matchedPairs;

        int choice = JOptionPane.showOptionDialog(this, msg,
            won ? "You Won!" : "Game Over",
            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
            new String[]{"Play Again", "Back to Hub"}, "Back to Hub");

        dispose();
        if (choice == 0) new PictureMatchGame(dbManager, username, gridSize, difficulty);
        else new GameHub(dbManager);
    }
}
