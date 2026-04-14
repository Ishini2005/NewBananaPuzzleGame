package Code;

import Code.banana.engine.Session;
import Code.database.DataBaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class GameHub extends JFrame {
    private DataBaseManager dbManager;
    private JLabel timerClock;
    private javax.swing.Timer clockTimer;
    private long sessionStart;

    public GameHub(DataBaseManager dbManager) {
        this.dbManager = dbManager;
        this.sessionStart = System.currentTimeMillis();
        buildUI();
        startClock();
    }

    private void buildUI() {
        setTitle("Puzzle Arena - Hub");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(800, 560));
        setLocationRelativeTo(null);
        setResizable(true);

        // Root panel
        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(10, 14, 35));
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // === TOP BAR ===
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JLabel brandLbl = Theme.label("🎮 PUZZLE ARENA", Theme.ACCENT_CYAN, 20, Font.BOLD);
        topBar.add(brandLbl, BorderLayout.WEST);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 0));
        topRight.setOpaque(false);

        timerClock = Theme.label("⏱ 00:00:00", Theme.ACCENT_GREEN, 14, Font.BOLD);
        topRight.add(timerClock);

        String user = Session.getLoggedInUser();
        String tag  = Session.isGuest() ? " (Guest)" : "";
        JLabel userLbl = Theme.label("👤 " + user + tag, Theme.TEXT_SECONDARY, 13, Font.PLAIN);
        topRight.add(userLbl);

        JButton inviteBtn = Theme.button("Invite Friends", Theme.ACCENT_PURPLE, Color.WHITE);
        inviteBtn.setPreferredSize(new Dimension(130, 34));
        inviteBtn.addActionListener(e -> showInviteDialog());
        topRight.add(inviteBtn);

        JButton lbBtn = Theme.button("Leaderboard", new Color(40, 55, 100), Theme.ACCENT_CYAN);
        lbBtn.setPreferredSize(new Dimension(120, 34));
        lbBtn.addActionListener(e -> new LeaderboardScreen(dbManager, Session.getLoggedInUser()));
        topRight.add(lbBtn);

        JButton logoutBtn = Theme.button("Logout", Theme.ACCENT_RED, Color.WHITE);
        logoutBtn.setPreferredSize(new Dimension(90, 34));
        logoutBtn.addActionListener(e -> logout());
        topRight.add(logoutBtn);

        topBar.add(topRight, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // === CENTER ===
        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));

        JLabel welcome = Theme.label("Welcome, " + user + "!", Theme.TEXT_PRIMARY, 28, Font.BOLD);
        welcome.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel sub = Theme.label("Choose a game to play", Theme.TEXT_SECONDARY, 15, Font.PLAIN);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(Box.createVerticalStrut(10));
        center.add(welcome);
        center.add(Box.createVerticalStrut(6));
        center.add(sub);
        center.add(Box.createVerticalStrut(30));

        // Game cards row
        JPanel cardsRow = new JPanel(new GridLayout(1, 3, 20, 0));
        cardsRow.setOpaque(false);
        cardsRow.setMaximumSize(new Dimension(900, 350));
        cardsRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        cardsRow.add(gameCard("🃏", "Picture Match",
            "Match pairs of emoji cards!\nBeginner, Intermediate\n& Advanced levels.",
            Theme.ACCENT_PURPLE, e -> openPictureMatch()));

        cardsRow.add(gameCard("📝", "Word Puzzle",
            "Guess the hidden word!\nLetters and clues\nchallenge your vocab.",
            Theme.ACCENT_CYAN, e -> openWordPuzzle()));

        cardsRow.add(gameCard("➗", "Equation Game",
            "Solve the math equation!\nFind the missing\nnumber in time.",
            Theme.ACCENT_ORANGE, e -> openEquationGame()));

        center.add(cardsRow);
        center.add(Box.createVerticalStrut(30));

        // Stats row
        JPanel statsRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
        statsRow.setOpaque(false);
        int bestScore = dbManager.isConnected() ? dbManager.getUserScore(user) : 0;
        int bestTime  = dbManager.isConnected() ? dbManager.getUserBestTime(user) : 0;
        statsRow.add(statCard("Best Score", String.valueOf(bestScore), Theme.GOLD));
        statsRow.add(statCard("Best Time",  bestTime > 0 ? bestTime + "s" : "--", Theme.ACCENT_CYAN));
        statsRow.add(statCard("Status",     Session.isGuest() ? "Guest" : "Member", Theme.ACCENT_GREEN));
        center.add(statsRow);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel gameCard(String emoji, String title, String desc, Color accent, ActionListener action) {
        JPanel card = new JPanel() {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                    public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = hovered ? Theme.BG_PANEL : Theme.BG_CARD;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                g2.setColor(hovered ? accent : Theme.BORDER_COLOR);
                g2.setStroke(new BasicStroke(hovered ? 2f : 1f));
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
                if (hovered) {
                    g2.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 20));
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                }
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(28, 24, 24, 24));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JLabel emojiLbl = new JLabel(emoji, SwingConstants.CENTER);
        emojiLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        emojiLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = Theme.label(title, accent, 18, Font.BOLD);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea descArea = new JTextArea(desc);
        descArea.setEditable(false);
        descArea.setOpaque(false);
        descArea.setForeground(Theme.TEXT_SECONDARY);
        descArea.setFont(Theme.fontPlain(13));
        descArea.setAlignmentX(Component.CENTER_ALIGNMENT);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);

        JButton playBtn = Theme.button("Play Now", accent, Color.WHITE);
        playBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        playBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        playBtn.addActionListener(action);

        card.add(emojiLbl);
        card.add(Box.createVerticalStrut(12));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(descArea);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(18));
        card.add(playBtn);

        card.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { action.actionPerformed(null); }
        });
        return card;
    }

    private JPanel statCard(String label, String value, Color color) {
        JPanel p = Theme.cardPanel(14);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        p.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        p.setPreferredSize(new Dimension(160, 80));

        JLabel valLbl = Theme.label(value, color, 22, Font.BOLD);
        valLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lbl = Theme.label(label, Theme.TEXT_MUTED, 12, Font.PLAIN);
        lbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        p.add(valLbl);
        p.add(Box.createVerticalStrut(4));
        p.add(lbl);
        return p;
    }

    private void startClock() {
        clockTimer = new javax.swing.Timer(1000, e -> {
            long elapsed = (System.currentTimeMillis() - sessionStart) / 1000;
            long h = elapsed / 3600, m = (elapsed % 3600) / 60, s = elapsed % 60;
            timerClock.setText(String.format("⏱ %02d:%02d:%02d", h, m, s));
        });
        clockTimer.start();
    }

    private void openPictureMatch() {
        dispose();
        new PictureMatchLevelSelect(dbManager);
    }

    private void openWordPuzzle() {
        dispose();
        new WordPuzzleGame(dbManager);
    }

    /**
     * Opens the Equation Game — powered by the Banana API.
     *
     * Banana API endpoint: https://marcconrad.com/uob/banana/api.php?out=json
     * Documentation:       https://marcconrad.com/uob/banana/doc.php
     * Example code:        https://github.com/marcconrad/comparativeintegratedsystems
     *
     * The API returns a JSON response:
     *   { "question": "https://...image_url.png", "solution": 7 }
     * GameServer fetches this, Game downloads the image, GameEngine checks the answer.
     */
    private void openEquationGame() {
        dispose();
        new EquationGame(dbManager, Session.getLoggedInUser());
    }

    private void showInviteDialog() {
        if (Session.isGuest()) {
            JOptionPane.showMessageDialog(this, "Please login to invite friends.", "Login Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        List<String> users = dbManager.getAllUsernames();
        users.remove(Session.getLoggedInUser());
        if (users.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No other players found.", "Invite Friends", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String[] arr = users.toArray(new String[0]);
        String selected = (String) JOptionPane.showInputDialog(this,
            "Select a player to invite:", "Invite Friends",
            JOptionPane.PLAIN_MESSAGE, null, arr, arr[0]);
        if (selected != null) {
            boolean sent = dbManager.sendInvitation(Session.getLoggedInUser(), selected);
            JOptionPane.showMessageDialog(this,
                sent ? "Invitation sent to " + selected + "!" : "Failed to send invitation.",
                "Invite", sent ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE);
        }
    }

    private void logout() {
        clockTimer.stop();
        Session.logout();
        dispose();
        new LoginScreen(dbManager);
    }
}
