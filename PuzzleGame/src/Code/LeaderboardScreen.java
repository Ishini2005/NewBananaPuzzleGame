package Code;

import Code.banana.engine.UserScore;
import Code.database.DataBaseManager;
import Code.banana.engine.Session;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class LeaderboardScreen extends JFrame {
    private DataBaseManager dbManager;
    private String currentUser;

    public LeaderboardScreen(DataBaseManager dbManager, String currentUser) {
        this.dbManager   = dbManager;
        this.currentUser = currentUser;
        buildUI();
    }

    private void buildUI() {
        setTitle("Leaderboard - Puzzle Arena");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(860, 700);
        setMinimumSize(new Dimension(680, 560));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(10, 14, 35));
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // ── TOP BAR ──────────────────────────────────────────────────────────
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setOpaque(false);
        topBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 12, 24));

        JLabel title = Theme.label("🏆 Leaderboard", Theme.GOLD, 24, Font.BOLD);
        topBar.add(title, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);

        JButton refreshBtn = Theme.button("Refresh", Theme.ACCENT_CYAN, Theme.BG_DARK);
        refreshBtn.setPreferredSize(new Dimension(90, 32));
        refreshBtn.addActionListener(e -> refreshData());
        right.add(refreshBtn);

        JButton backBtn = Theme.button("Back to Hub", new Color(40,50,90), Theme.TEXT_SECONDARY);
        backBtn.setPreferredSize(new Dimension(110, 32));
        backBtn.addActionListener(e -> { dispose(); new GameHub(dbManager); });
        right.add(backBtn);

        topBar.add(right, BorderLayout.EAST);
        root.add(topBar, BorderLayout.NORTH);

        // ── TABS ─────────────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG_DARK);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setFont(Theme.fontBold(13));
        tabs.setOpaque(false);

        // Tab 1: All Players
        tabs.addTab("🌐 All Players",  buildAllPlayersPanel());
        // Tab 2: Top Scores
        tabs.addTab("⭐ Top Scores",   buildTopScoresPanel());
        // Tab 3: Best Times
        tabs.addTab("⚡ Best Times",   buildBestTimesPanel());

        tabs.setBackground(Theme.BG_CARD);
        root.add(tabs, BorderLayout.CENTER);

        // ── STATUS BAR ───────────────────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        statusBar.setOpaque(false);

        String userDisp = currentUser != null ? currentUser : "Guest";
        statusBar.add(Theme.label("Logged in as: " + userDisp, Theme.TEXT_MUTED, 12, Font.PLAIN));

        if (!dbManager.isConnected()) {
            statusBar.add(Theme.label("⚠ Not connected to database — showing demo data",
                Theme.ACCENT_ORANGE, 12, Font.PLAIN));
        }
        root.add(statusBar, BorderLayout.SOUTH);

        setVisible(true);
    }

    private JScrollPane buildAllPlayersPanel() {
        List<UserScore> players = dbManager.isConnected() ? dbManager.getAllPlayers() : getDemoAllPlayers();
        return buildTable(
            new String[]{"Rank", "Username", "Best Score", "Best Time"},
            players, "all"
        );
    }

    private JScrollPane buildTopScoresPanel() {
        List<UserScore> scores = dbManager.isConnected() ? dbManager.getTopScores() : getDemoScores();
        return buildTable(
            new String[]{"Rank", "Username", "Score"},
            scores, "score"
        );
    }

    private JScrollPane buildBestTimesPanel() {
        List<UserScore> times = dbManager.isConnected() ? dbManager.getTopScoresByTime() : getDemoTimes();
        return buildTable(
            new String[]{"Rank", "Username", "Best Time (s)"},
            times, "time"
        );
    }

    private JScrollPane buildTable(String[] headers, List<UserScore> data, String mode) {
        JPanel panel = new JPanel();
        panel.setBackground(Theme.BG_DARK);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));

        // Header row
        JPanel headerRow = buildRow(headers, null, true, -1);
        headerRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        panel.add(headerRow);
        panel.add(Box.createVerticalStrut(4));

        if (data.isEmpty()) {
            JLabel empty = Theme.label("No data available yet. Play some games!", Theme.TEXT_MUTED, 14, Font.PLAIN);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            panel.add(Box.createVerticalStrut(30));
            panel.add(empty);
        } else {
            for (int i = 0; i < data.size(); i++) {
                UserScore us = data.get(i);
                String rank = getRankEmoji(i + 1);
                String[] rowData;
                switch (mode) {
                    case "all":
                        rowData = new String[]{rank, us.getUsername(),
                            String.valueOf(us.getScore()),
                            us.getTimeTaken() > 0 ? us.getTimeTaken() + "s" : "--"};
                        break;
                    case "score":
                        rowData = new String[]{rank, us.getUsername(), String.valueOf(us.getScore())};
                        break;
                    default:
                        rowData = new String[]{rank, us.getUsername(), us.getTimeTaken() + "s"};
                }
                boolean isMe = us.getUsername().equals(currentUser);
                JPanel row = buildRow(rowData, us.getUsername(), false, i);
                if (isMe) row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(Theme.ACCENT_CYAN, 2),
                    BorderFactory.createEmptyBorder(4, 10, 4, 10)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
                panel.add(row);
                panel.add(Box.createVerticalStrut(3));
            }
        }
        panel.add(Box.createVerticalGlue());

        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBackground(Theme.BG_DARK);
        scroll.getViewport().setBackground(Theme.BG_DARK);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        return scroll;
    }

    private JPanel buildRow(String[] cells, String username, boolean isHeader, int index) {
        JPanel row = new JPanel(new GridLayout(1, cells.length, 10, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = isHeader ? new Color(35, 44, 90) :
                           (index % 2 == 0) ? Theme.BG_CARD : new Color(26, 33, 65);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
            }
            @Override public boolean isOpaque() { return false; }
        };
        row.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        for (int i = 0; i < cells.length; i++) {
            Color color = isHeader ? Theme.TEXT_SECONDARY :
                         (i == 0) ? rankColor(index + 1) :
                         (i == 1 && cells[1].equals(currentUser)) ? Theme.ACCENT_CYAN :
                          Theme.TEXT_PRIMARY;
            int style = isHeader ? Font.BOLD : (i == 0 ? Font.BOLD : Font.PLAIN);
            int size  = isHeader ? 13 : 14;
            JLabel lbl = Theme.label(cells[i], color, size, style);
            lbl.setHorizontalAlignment(i == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
            row.add(lbl);
        }
        return row;
    }

    private String getRankEmoji(int rank) {
        switch (rank) {
            case 1: return "🥇 1";
            case 2: return "🥈 2";
            case 3: return "🥉 3";
            default: return "   " + rank;
        }
    }

    private Color rankColor(int rank) {
        switch (rank) {
            case 1: return Theme.GOLD;
            case 2: return Theme.SILVER;
            case 3: return Theme.BRONZE;
            default: return Theme.TEXT_SECONDARY;
        }
    }

    private void refreshData() {
        dispose();
        new LeaderboardScreen(dbManager, currentUser);
    }

    // Demo data when DB not connected
    private List<UserScore> getDemoAllPlayers() {
        List<UserScore> list = new java.util.ArrayList<>();
        String[][] demo = {{"Alice","850","45"},{"Bob","720","62"},{"Carol","680","58"},
            {"Dave","610","71"},{"Eve","540","83"},{"Frank","490","90"}};
        for (String[] d : demo)
            list.add(new UserScore(d[0], Integer.parseInt(d[1]), Integer.parseInt(d[2]), null));
        return list;
    }

    private List<UserScore> getDemoScores() {
        List<UserScore> list = new java.util.ArrayList<>();
        String[][] demo = {{"Alice","850"},{"Bob","720"},{"Carol","680"},{"Dave","610"}};
        for (String[] d : demo) list.add(new UserScore(d[0], Integer.parseInt(d[1])));
        return list;
    }

    private List<UserScore> getDemoTimes() {
        List<UserScore> list = new java.util.ArrayList<>();
        String[][] demo = {{"Alice","45"},{"Carol","58"},{"Bob","62"},{"Dave","71"}};
        for (String[] d : demo) list.add(new UserScore(d[0], Integer.parseInt(d[1])));
        return list;
    }
}
