package Code;

import Code.banana.engine.Session;
import Code.database.DataBaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class WordPuzzleGame extends JFrame {
    private DataBaseManager dbManager;
    private String username;
    private String currentWord;
    private String currentHint;
    private char[] guessed;
    private int wrongGuesses = 0;
    private final int MAX_WRONG = 6;
    private int score = 0;
    private int timeLeft = 120;
    private int wordsCompleted = 0;
    private long startTime;

    private javax.swing.Timer gameTimer;
    private JLabel timerLabel, scoreLabel, wordDisplay, hintLabel, wrongLabel, statusLabel;
    private JPanel letterPanel;
    private JPanel hangmanPanel;
    private Set<Character> usedLetters = new HashSet<>();

    private static final String[][] WORD_LIST = {
        {"ELEPHANT",   "A large grey animal with a trunk"},
        {"PYTHON",     "A popular programming language or snake"},
        {"QUANTUM",    "Related to the smallest unit of energy"},
        {"VELOCITY",   "Speed in a given direction"},
        {"SPECTRUM",   "A range of colors or values"},
        {"LABYRINTH",  "A complex maze or network of paths"},
        {"SYMPHONY",   "A large orchestral composition"},
        {"ALGORITHM",  "A step-by-step problem-solving procedure"},
        {"PARADOX",    "A statement that contradicts itself"},
        {"HORIZON",    "The line where earth meets sky"},
        {"CATALYST",   "Something that speeds up a reaction"},
        {"UNIVERSE",   "All of space, time and matter"},
        {"GLACIER",    "A slowly moving mass of ice"},
        {"MOLECULE",   "The smallest unit of a substance"},
        {"CINNAMON",   "A warm spice from tree bark"},
        {"KEYBOARD",   "Input device for a computer"},
        {"PENGUIN",    "A flightless bird from Antarctica"},
        {"JOURNEY",    "A long trip or travel"},
        {"WHISPER",    "Speak very softly and quietly"},
        {"CRYSTAL",    "A clear mineral with regular structure"},
        {"DOLPHIN",    "An intelligent marine mammal"},
        {"THUNDER",    "The loud sound during a storm"},
        {"FREEDOM",    "The state of being free"},
        {"PYRAMID",    "An ancient triangular structure"},
        {"ECLIPSE",    "When one celestial body covers another"},
    };

    public WordPuzzleGame(DataBaseManager dbManager) {
        this.dbManager = dbManager;
        this.username  = Session.getLoggedInUser();
        this.startTime = System.currentTimeMillis();
        pickNewWord();
        buildUI();
        startTimer();
    }

    private void pickNewWord() {
        Random rnd = new Random();
        String[] entry = WORD_LIST[rnd.nextInt(WORD_LIST.length)];
        currentWord   = entry[0];
        currentHint   = entry[1];
        guessed       = new char[currentWord.length()];
        Arrays.fill(guessed, '_');
        wrongGuesses  = 0;
        usedLetters.clear();
    }

    private void buildUI() {
        setTitle("Word Puzzle Game");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 720);
        setMinimumSize(new Dimension(720, 600));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(10, 14, 35));
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // ── TOP BAR ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(14, 22, 10, 22));

        JLabel titleLbl = Theme.label("📝 Word Puzzle", Theme.ACCENT_CYAN, 20, Font.BOLD);
        topBar.add(titleLbl, BorderLayout.WEST);

        JPanel stats = new JPanel(new FlowLayout(FlowLayout.RIGHT, 18, 0));
        stats.setOpaque(false);
        scoreLabel = Theme.label("Score: 0",        Theme.GOLD,         15, Font.BOLD);
        timerLabel = Theme.label("⏱ 120s",          Theme.ACCENT_GREEN, 15, Font.BOLD);
        wrongLabel = Theme.label("❌ 0/" + MAX_WRONG, Theme.ACCENT_RED,  15, Font.BOLD);
        stats.add(scoreLabel);
        stats.add(timerLabel);
        stats.add(wrongLabel);

        JButton backBtn = Theme.button("Quit", new Color(40,50,90), Theme.TEXT_SECONDARY);
        backBtn.setPreferredSize(new Dimension(70, 32));
        backBtn.addActionListener(e -> { gameTimer.stop(); dispose(); new GameHub(dbManager); });
        stats.add(backBtn);
        topBar.add(stats, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── CENTER ───────────────────────────────────────────────────────────
        JPanel center = new JPanel(new BorderLayout(0, 10));
        center.setOpaque(false);
        center.setBorder(BorderFactory.createEmptyBorder(0, 24, 0, 24));

        // Hangman drawing panel
        hangmanPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                drawHangman((Graphics2D) g);
            }
            @Override public boolean isOpaque() { return false; }
        };
        hangmanPanel.setPreferredSize(new Dimension(220, 220));

        // Word + hint area
        JPanel wordArea = new JPanel();
        wordArea.setOpaque(false);
        wordArea.setLayout(new BoxLayout(wordArea, BoxLayout.Y_AXIS));

        wordDisplay = Theme.label(getWordDisplay(), Theme.TEXT_PRIMARY, 36, Font.BOLD);
        wordDisplay.setAlignmentX(Component.CENTER_ALIGNMENT);
        wordDisplay.setFont(new Font("Consolas", Font.BOLD, 36));

        hintLabel  = Theme.label("💡 Hint: " + currentHint, Theme.ACCENT_CYAN, 14, Font.PLAIN);
        hintLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        statusLabel = Theme.label("", Theme.ACCENT_GREEN, 15, Font.BOLD);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        wordArea.add(Box.createVerticalStrut(14));
        wordArea.add(wordDisplay);
        wordArea.add(Box.createVerticalStrut(10));
        wordArea.add(hintLabel);
        wordArea.add(Box.createVerticalStrut(8));
        wordArea.add(statusLabel);

        JPanel topCenter = new JPanel(new BorderLayout());
        topCenter.setOpaque(false);
        topCenter.add(hangmanPanel, BorderLayout.WEST);
        topCenter.add(wordArea, BorderLayout.CENTER);
        center.add(topCenter, BorderLayout.NORTH);

        // Letter buttons
        letterPanel = new JPanel(new GridLayout(3, 9, 6, 6));
        letterPanel.setOpaque(false);
        letterPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        buildLetterButtons();

        JScrollPane letterScroll = new JScrollPane(letterPanel);
        letterScroll.setOpaque(false);
        letterScroll.getViewport().setOpaque(false);
        letterScroll.setBorder(null);
        center.add(letterScroll, BorderLayout.CENTER);

        // Used letters
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 6));
        bottomPanel.setOpaque(false);

        JButton newWordBtn = Theme.button("New Word", Theme.ACCENT_PURPLE, Color.WHITE);
        newWordBtn.setPreferredSize(new Dimension(120, 36));
        newWordBtn.addActionListener(e -> nextWord(false));
        bottomPanel.add(newWordBtn);

        center.add(bottomPanel, BorderLayout.SOUTH);
        root.add(center, BorderLayout.CENTER);

        setVisible(true);
    }

    private void buildLetterButtons() {
        letterPanel.removeAll();
        for (char c = 'A'; c <= 'Z'; c++) {
            final char letter = c;
            boolean used = usedLetters.contains(letter);
            boolean correct = used && currentWord.indexOf(letter) >= 0;
            boolean wrong   = used && currentWord.indexOf(letter) < 0;

            Color bg = wrong   ? new Color(80, 20, 20)  :
                       correct ? new Color(20, 60, 30)  :
                                 new Color(35, 44, 80);
            Color fg = wrong   ? Theme.ACCENT_RED   :
                       correct ? Theme.ACCENT_GREEN :
                                 Theme.TEXT_PRIMARY;

            JButton btn = Theme.button(String.valueOf(letter), bg, fg);
            btn.setPreferredSize(new Dimension(52, 44));
            btn.setEnabled(!used);
            btn.addActionListener(e -> guessLetter(letter));
            letterPanel.add(btn);
        }
        letterPanel.revalidate();
        letterPanel.repaint();
    }

    private void guessLetter(char letter) {
        if (usedLetters.contains(letter)) return;
        usedLetters.add(letter);

        boolean found = false;
        for (int i = 0; i < currentWord.length(); i++) {
            if (currentWord.charAt(i) == letter) {
                guessed[i] = letter;
                found = true;
            }
        }
        if (!found) wrongGuesses++;

        wordDisplay.setText(getWordDisplay());
        wrongLabel.setText("❌ " + wrongGuesses + "/" + MAX_WRONG);
        buildLetterButtons();
        hangmanPanel.repaint();

        if (new String(guessed).equals(currentWord)) {
            int bonus = (MAX_WRONG - wrongGuesses) * 10 + 50;
            score += bonus;
            wordsCompleted++;
            scoreLabel.setText("Score: " + score);
            statusLabel.setForeground(Theme.ACCENT_GREEN);
            statusLabel.setText("✅ Correct! +" + bonus + " pts");
            disableLetters();
            new javax.swing.Timer(1500, e -> { nextWord(true); ((javax.swing.Timer)e.getSource()).stop(); }).start();
        } else if (wrongGuesses >= MAX_WRONG) {
            statusLabel.setForeground(Theme.ACCENT_RED);
            statusLabel.setText("The word was: " + currentWord);
            disableLetters();
            new javax.swing.Timer(2000, e -> { nextWord(false); ((javax.swing.Timer)e.getSource()).stop(); }).start();
        }
    }

    private void nextWord(boolean correct) {
        statusLabel.setText("");
        pickNewWord();
        wordDisplay.setText(getWordDisplay());
        hintLabel.setText("💡 Hint: " + currentHint);
        wrongLabel.setText("❌ 0/" + MAX_WRONG);
        hangmanPanel.repaint();
        buildLetterButtons();
    }

    private void disableLetters() {
        for (Component c : letterPanel.getComponents()) {
            if (c instanceof JButton) c.setEnabled(false);
        }
    }

    private String getWordDisplay() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < guessed.length; i++) {
            sb.append(guessed[i] == '_' ? "_" : String.valueOf(guessed[i]));
            if (i < guessed.length - 1) sb.append("  ");
        }
        return sb.toString();
    }

    private void drawHangman(Graphics2D g2) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(3.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(100, 110, 160));

        int ox = 30, oy = 20, w = 160, h = 190;

        // Gallows
        g2.drawLine(ox, oy + h, ox + w, oy + h);        // base
        g2.drawLine(ox + 40, oy + h, ox + 40, oy);      // pole
        g2.drawLine(ox + 40, oy, ox + 110, oy);         // top
        g2.drawLine(ox + 110, oy, ox + 110, oy + 30);   // rope

        g2.setColor(Theme.ACCENT_RED);

        // Head
        if (wrongGuesses >= 1) g2.drawOval(ox + 90, oy + 30, 40, 40);
        // Body
        if (wrongGuesses >= 2) g2.drawLine(ox + 110, oy + 70, ox + 110, oy + 120);
        // Left arm
        if (wrongGuesses >= 3) g2.drawLine(ox + 110, oy + 80, ox + 80, oy + 105);
        // Right arm
        if (wrongGuesses >= 4) g2.drawLine(ox + 110, oy + 80, ox + 140, oy + 105);
        // Left leg
        if (wrongGuesses >= 5) g2.drawLine(ox + 110, oy + 120, ox + 80, oy + 155);
        // Right leg
        if (wrongGuesses >= 6) g2.drawLine(ox + 110, oy + 120, ox + 140, oy + 155);
    }

    private void startTimer() {
        gameTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("⏱ " + timeLeft + "s");
            if (timeLeft <= 20) timerLabel.setForeground(Theme.ACCENT_RED);
            else if (timeLeft <= 40) timerLabel.setForeground(Theme.ACCENT_ORANGE);
            if (timeLeft <= 0) { gameTimer.stop(); endGame(); }
        });
        gameTimer.start();
    }

    private void endGame() {
        int elapsed = (int)((System.currentTimeMillis() - startTime) / 1000);
        if (!Session.isGuest() && dbManager.isConnected()) {
            dbManager.saveScore(username, score, elapsed, "word_puzzle", "normal");
        }
        String msg = "📝 Word Puzzle Over!\n\nWords completed: " + wordsCompleted +
                     "\nFinal Score: " + score + "\nTime played: " + elapsed + "s";
        int choice = JOptionPane.showOptionDialog(this, msg, "Game Over",
            JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
            new String[]{"Play Again", "Back to Hub"}, "Back to Hub");
        dispose();
        if (choice == 0) new WordPuzzleGame(dbManager);
        else new GameHub(dbManager);
    }
}
