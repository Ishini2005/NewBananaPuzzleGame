package Code;

import Code.banana.engine.GameEngine;
import Code.banana.engine.Session;
import Code.database.DataBaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.event.*;

public class EquationGame extends JFrame {
    private DataBaseManager dbManager;
    private String username;
    private GameEngine gameEngine;

    private int score = 0;
    private int questionsAnswered = 0;
    private int timeLeft = 90;
    private long startTime;
    private javax.swing.Timer gameTimer;

    private JLabel timerLabel, scoreLabel, questionCountLabel, statusLabel;
    private JLabel equationDisplay;
    private JPanel answerPanel;
    private JPanel timerBar;
    private BufferedImage currentEquation;

    public EquationGame(DataBaseManager dbManager, String username) {
        this.dbManager   = dbManager;
        this.username    = username != null ? username : Session.getLoggedInUser();
        this.gameEngine  = new GameEngine(this.username);
        this.startTime   = System.currentTimeMillis();
        buildUI();
        loadNextEquation();
        startTimer();
    }

    private void buildUI() {
        setTitle("Equation Game - Find the Missing Value");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 680);
        setMinimumSize(new Dimension(700, 560));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(10, 14, 35));
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // ── TOP BAR ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 22, 10, 22));

        JLabel titleLbl = Theme.label("➗ Equation Game", Theme.ACCENT_ORANGE, 20, Font.BOLD);
        topBar.add(titleLbl, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        stats.setOpaque(false);

        scoreLabel         = Theme.label("Score: 0",     Theme.GOLD,         15, Font.BOLD);
        timerLabel         = Theme.label("⏱ 90s",        Theme.ACCENT_GREEN, 15, Font.BOLD);
        questionCountLabel = Theme.label("Q: 0",         Theme.ACCENT_CYAN,  15, Font.BOLD);

        stats.add(questionCountLabel);
        stats.add(scoreLabel);
        stats.add(timerLabel);

        JButton lbBtn = Theme.button("Leaderboard", new Color(40,55,100), Theme.ACCENT_CYAN);
        lbBtn.setPreferredSize(new Dimension(118, 32));
        lbBtn.addActionListener(e -> openLeaderboard());
        stats.add(lbBtn);

        JButton backBtn = Theme.button("Quit", new Color(40,50,90), Theme.TEXT_SECONDARY);
        backBtn.setPreferredSize(new Dimension(70, 32));
        backBtn.addActionListener(e -> { gameTimer.stop(); dispose(); new GameHub(dbManager); });
        stats.add(backBtn);

        topBar.add(stats, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── CENTER ───────────────────────────────────────────────────────────
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        // Timer progress bar area
        timerBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_PANEL);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                float ratio = timeLeft / 90f;
                Color barColor = ratio > 0.5f ? Theme.ACCENT_GREEN :
                                 ratio > 0.25f ? Theme.ACCENT_ORANGE : Theme.ACCENT_RED;
                g2.setColor(barColor);
                g2.fillRoundRect(0, 0, (int)(getWidth() * ratio), getHeight(), 10, 10);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        timerBar.setPreferredSize(new Dimension(600, 12));
        timerBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 12));
        timerBar.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Equation image display
        equationDisplay = new JLabel("", SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Theme.BG_CARD);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.setColor(Theme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(1.5f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.dispose();
                super.paintComponent(g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        equationDisplay.setPreferredSize(new Dimension(560, 200));
        equationDisplay.setMaximumSize(new Dimension(700, 200));
        equationDisplay.setAlignmentX(Component.CENTER_ALIGNMENT);
        equationDisplay.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        statusLabel = Theme.label("", Theme.ACCENT_GREEN, 16, Font.BOLD);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel instruct = Theme.label("Select the missing number (0–9):", Theme.TEXT_SECONDARY, 14, Font.PLAIN);
        instruct.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Answer buttons 0-9
        answerPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        answerPanel.setOpaque(false);
        answerPanel.setMaximumSize(new Dimension(600, 110));
        answerPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        buildAnswerButtons();

        center.add(Box.createVerticalStrut(8));
        center.add(timerBar);
        center.add(Box.createVerticalStrut(20));
        center.add(equationDisplay);
        center.add(Box.createVerticalStrut(12));
        center.add(statusLabel);
        center.add(Box.createVerticalStrut(16));
        center.add(instruct);
        center.add(Box.createVerticalStrut(12));
        center.add(answerPanel);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(12);
        root.add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }

    private void buildAnswerButtons() {
        answerPanel.removeAll();
        for (int i = 0; i <= 9; i++) {
            final int num = i;
            JButton btn = Theme.button(String.valueOf(i), new Color(35, 44, 80), Theme.TEXT_PRIMARY);
            btn.setFont(Theme.fontBold(22));
            btn.setPreferredSize(new Dimension(80, 50));
            btn.addActionListener(e -> handleAnswer(num, btn));
            answerPanel.add(btn);
        }
        answerPanel.revalidate();
        answerPanel.repaint();
    }

    private void handleAnswer(int num, JButton btn) {
        boolean correct = gameEngine.checkAnswer(num);
        questionsAnswered++;
        questionCountLabel.setText("Q: " + questionsAnswered);

        if (correct) {
            score += 15;
            scoreLabel.setText("Score: " + score);
            statusLabel.setForeground(Theme.ACCENT_GREEN);
            statusLabel.setText("✅ Correct! +15 pts");
            btn.setBackground(Theme.ACCENT_GREEN);
            btn.repaint();
        } else {
            statusLabel.setForeground(Theme.ACCENT_RED);
            statusLabel.setText("❌ Wrong! Try the next one.");
            btn.setBackground(Theme.ACCENT_RED);
            btn.repaint();
        }

        // Disable buttons briefly, then load next
        for (Component c : answerPanel.getComponents()) c.setEnabled(false);
        new javax.swing.Timer(900, e -> {
            loadNextEquation();
            buildAnswerButtons();
            statusLabel.setText("");
            ((javax.swing.Timer) e.getSource()).stop();
        }).start();
    }

    /**
     * Fetches the next Banana API puzzle on a background thread so the UI
     * stays responsive while the image downloads from the internet.
     *
     * API: https://marcconrad.com/uob/banana/api.php?out=json
     */
    private void loadNextEquation() {
        // Show a loading indicator immediately on the UI thread
        SwingUtilities.invokeLater(() -> {
            equationDisplay.setIcon(null);
            equationDisplay.setText("⏳ Loading puzzle from Banana API...");
            equationDisplay.setForeground(Theme.TEXT_SECONDARY);
        });

        // Fetch from the Banana API on a background thread (avoids UI freeze)
        new Thread(() -> {
            currentEquation = gameEngine.nextGame(); // calls BananaAPI internally

            // Update UI back on the Swing Event Dispatch Thread
            SwingUtilities.invokeLater(() -> {
                if (currentEquation != null) {
                    equationDisplay.setText("");
                    int w = Math.max(equationDisplay.getWidth(), 500);
                    int h = Math.max(equationDisplay.getHeight(), 180);
                    Image scaled = currentEquation.getScaledInstance(w - 20, h - 20, Image.SCALE_SMOOTH);
                    equationDisplay.setIcon(new ImageIcon(scaled));
                } else {
                    // Image could not be fetched or drawn
                    equationDisplay.setText("Could not load puzzle. Check your internet connection.");
                    equationDisplay.setForeground(Theme.ACCENT_RED);
                }
            });
        }).start();
    }

    private void startTimer() {
        gameTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("⏱ " + timeLeft + "s");
            if (timeLeft <= 15) timerLabel.setForeground(Theme.ACCENT_RED);
            else if (timeLeft <= 30) timerLabel.setForeground(Theme.ACCENT_ORANGE);

            // Repaint timer bar
            timerBar.repaint();

            if (timeLeft <= 0) { gameTimer.stop(); endGame(); }
        });
        gameTimer.start();
    }

    private void openLeaderboard() {
        gameTimer.stop();
        saveScore();
        dispose();
        new LeaderboardScreen(dbManager, username);
    }

    private void saveScore() {
        if (!Session.isGuest() && dbManager.isConnected()) {
            int elapsed = (int)((System.currentTimeMillis() - startTime) / 1000);
            dbManager.saveScore(username, score, elapsed, "equation", "normal");
        }
    }

    private void endGame() {
        saveScore();
        int elapsed = (int)((System.currentTimeMillis() - startTime) / 1000);
        String msg = "➗ Equation Game Over!\n\nQuestions answered: " + questionsAnswered +
                     "\nCorrect answers: " + gameEngine.getScore() +
                     "\nFinal Score: " + score +
                     "\nTime played: " + elapsed + "s";
        int choice = JOptionPane.showOptionDialog(this, msg, "Game Over",
            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
            new String[]{"Play Again", "Back to Hub"}, "Back to Hub");
        dispose();
        if (choice == 0) new EquationGame(dbManager, username);
        else new GameHub(dbManager);
    }
}
