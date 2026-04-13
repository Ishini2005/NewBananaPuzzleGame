package Code;

import Code.banana.engine.Session;
import Code.database.DataBaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class PictureMatchLevelSelect extends JFrame {
    private DataBaseManager dbManager;

    public PictureMatchLevelSelect(DataBaseManager dbManager) {
        this.dbManager = dbManager;
        buildUI();
    }

    private void buildUI() {
        setTitle("Picture Match - Select Level");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(700, 560);
        setMinimumSize(new Dimension(560, 460));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(10, 14, 35));
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // Back button
        JPanel topBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 12));
        topBar.setOpaque(false);
        JButton backBtn = Theme.button("Back to Hub", new Color(40,50,90), Theme.TEXT_SECONDARY);
        backBtn.addActionListener(e -> { dispose(); new GameHub(dbManager); });
        topBar.add(backBtn);
        root.add(topBar, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        center.setBorder(BorderFactory.createEmptyBorder(20, 40, 30, 40));

        JLabel title = Theme.label("🃏 Picture Match", Theme.ACCENT_PURPLE, 30, Font.BOLD);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel sub = Theme.label("Select your difficulty level", Theme.TEXT_SECONDARY, 15, Font.PLAIN);
        sub.setAlignmentX(Component.CENTER_ALIGNMENT);

        center.add(title);
        center.add(Box.createVerticalStrut(6));
        center.add(sub);
        center.add(Box.createVerticalStrut(36));

        JPanel levelsRow = new JPanel(new GridLayout(1, 3, 18, 0));
        levelsRow.setOpaque(false);
        levelsRow.setMaximumSize(new Dimension(700, 260));
        levelsRow.setAlignmentX(Component.CENTER_ALIGNMENT);

        levelsRow.add(levelCard("🌱", "Beginner",
            "4x4 grid\n120 seconds\n6 hints",
            Theme.ACCENT_GREEN, 4, "easy"));

        levelsRow.add(levelCard("⚡", "Intermediate",
            "6x6 grid\n90 seconds\n4 hints",
            Theme.ACCENT_ORANGE, 6, "intermediate"));

        levelsRow.add(levelCard("🔥", "Advanced",
            "8x8 grid\n60 seconds\n3 hints",
            Theme.ACCENT_RED, 8, "advanced"));

        center.add(levelsRow);

        JScrollPane scroll = new JScrollPane(center);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setBorder(null);
        root.add(scroll, BorderLayout.CENTER);

        setVisible(true);
    }

    private JPanel levelCard(String emoji, String title, String info, Color accent, int gridSize, String difficulty) {
        JPanel card = Theme.cardPanel(18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(24, 20, 20, 20));

        JLabel emojiLbl = new JLabel(emoji, SwingConstants.CENTER);
        emojiLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 42));
        emojiLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titleLbl = Theme.label(title, accent, 18, Font.BOLD);
        titleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);

        JTextArea infoArea = new JTextArea(info);
        infoArea.setEditable(false);
        infoArea.setOpaque(false);
        infoArea.setForeground(Theme.TEXT_SECONDARY);
        infoArea.setFont(Theme.fontPlain(13));
        infoArea.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btn = Theme.button("Start", accent, Color.WHITE);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.addActionListener(e -> {
            dispose();
            new PictureMatchGame(dbManager, Session.getLoggedInUser(), gridSize, difficulty);
        });

        card.add(emojiLbl);
        card.add(Box.createVerticalStrut(10));
        card.add(titleLbl);
        card.add(Box.createVerticalStrut(8));
        card.add(infoArea);
        card.add(Box.createVerticalGlue());
        card.add(Box.createVerticalStrut(16));
        card.add(btn);
        return card;
    }
}
