package Code;

import Code.banana.engine.Session;
import Code.database.DataBaseManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;

public class LoginScreen extends JFrame {
    private DataBaseManager dbManager;
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private boolean isRegisterMode = false;

    public LoginScreen(DataBaseManager dbManager) {
        this.dbManager = dbManager;
        buildUI();
    }

    private void buildUI() {
        setTitle("Puzzle Arena - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setUndecorated(false);
        setSize(480, 640);
        setMinimumSize(new Dimension(380, 560));
        setLocationRelativeTo(null);
        setResizable(true);

        JPanel root = Theme.gradientPanel(Theme.BG_DARK, new Color(18, 10, 45));
        root.setLayout(new GridBagLayout());
        setContentPane(root);

        JPanel card = Theme.cardPanel(20);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        card.setPreferredSize(new Dimension(380, 520));

        // Logo / Title
        JLabel logo = new JLabel("🎮", SwingConstants.CENTER);
        logo.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 56));
        logo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel title = Theme.label("PUZZLE ARENA", Theme.ACCENT_CYAN, 26, Font.BOLD);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = Theme.label("Play. Compete. Win.", Theme.TEXT_SECONDARY, 14, Font.PLAIN);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(logo);
        card.add(Box.createVerticalStrut(8));
        card.add(title);
        card.add(Box.createVerticalStrut(4));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));

        // Username
        JLabel userLbl = Theme.label("USERNAME", Theme.TEXT_SECONDARY, 11, Font.BOLD);
        userLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        usernameField = Theme.textField("");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        // Password
        JLabel passLbl = Theme.label("PASSWORD", Theme.TEXT_SECONDARY, 11, Font.BOLD);
        passLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        passwordField = Theme.passwordField();
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(24));

        // Primary button (Login / Register)
        JButton primaryBtn = Theme.button("LOGIN", Theme.ACCENT_PURPLE, Color.WHITE);
        primaryBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        primaryBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        primaryBtn.addActionListener(e -> handlePrimary());

        // Toggle mode link
        JLabel toggleLbl = new JLabel("<html><u>Don't have an account? Register</u></html>");
        toggleLbl.setForeground(Theme.ACCENT_CYAN);
        toggleLbl.setFont(Theme.fontPlain(13));
        toggleLbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        toggleLbl.setAlignmentX(Component.CENTER_ALIGNMENT);
        toggleLbl.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { toggleMode(primaryBtn, toggleLbl); }
        });

        // Guest button
        JButton guestBtn = Theme.button("Play as Guest", new Color(40, 50, 90), Theme.TEXT_SECONDARY);
        guestBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        guestBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        guestBtn.addActionListener(e -> loginAsGuest());

        // Status label
        statusLabel = Theme.label("", Theme.ACCENT_RED, 12, Font.PLAIN);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(primaryBtn);
        card.add(Box.createVerticalStrut(12));
        card.add(toggleLbl);
        card.add(Box.createVerticalStrut(14));
        card.add(guestBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);

        // Enter key support
        passwordField.addKeyListener(new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if (e.getKeyCode() == KeyEvent.VK_ENTER) handlePrimary(); }
        });

        GridBagConstraints gbc = new GridBagConstraints();
        root.add(card, gbc);

        setVisible(true);
    }

    private void toggleMode(JButton primaryBtn, JLabel toggleLbl) {
        isRegisterMode = !isRegisterMode;
        if (isRegisterMode) {
            primaryBtn.setText("REGISTER");
            toggleLbl.setText("<html><u>Already have an account? Login</u></html>");
            setTitle("Puzzle Arena - Register");
        } else {
            primaryBtn.setText("LOGIN");
            toggleLbl.setText("<html><u>Don't have an account? Register</u></html>");
            setTitle("Puzzle Arena - Login");
        }
        statusLabel.setText("");
    }

    private void handlePrimary() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please fill in all fields.");
            statusLabel.setForeground(Theme.ACCENT_ORANGE);
            return;
        }

        try {
            if (isRegisterMode) {
                if (dbManager.register(username, password)) {
                    statusLabel.setText("Registered! You can now login.");
                    statusLabel.setForeground(Theme.ACCENT_GREEN);
                    isRegisterMode = false;
                }
            } else {
                if (dbManager.login(username, password)) {
                    Session.setLoggedInUser(username);
                    openHub();
                } else {
                    statusLabel.setText("Invalid credentials. Try again.");
                    statusLabel.setForeground(Theme.ACCENT_RED);
                }
            }
        } catch (SQLException ex) {
            statusLabel.setText(ex.getMessage());
            statusLabel.setForeground(Theme.ACCENT_RED);
        }
    }

    private void loginAsGuest() {
        String name = JOptionPane.showInputDialog(this, "Enter a guest name:", "Guest Login", JOptionPane.PLAIN_MESSAGE);
        if (name != null && !name.trim().isEmpty()) {
            Session.setGuestUser("Guest_" + name.trim());
            openHub();
        }
    }

    private void openHub() {
        dispose();
        new GameHub(dbManager);
    }
}
