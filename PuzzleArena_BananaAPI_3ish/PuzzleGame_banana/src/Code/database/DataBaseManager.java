package Code.database;

import Code.banana.engine.UserScore;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DataBaseManager {
    private Connection connection;

    public DataBaseManager() {
        connect();
    }

    private void connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String url  = "jdbc:mysql://localhost:3306/puzzle_game_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
            String user = "root";
            String pass = "";
            connection = DriverManager.getConnection(url, user, pass);
            System.out.println("[DB] Connected to MySQL successfully.");
            initializeTables();
        } catch (ClassNotFoundException e) {
            System.err.println("[DB] JDBC Driver not found. Add mysql-connector-j.jar to classpath.");
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            connection = null;
        }
    }

    private void initializeTables() {
        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) UNIQUE NOT NULL, " +
                "password VARCHAR(64) NOT NULL, " +
                "email VARCHAR(100), " +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            st.execute("CREATE TABLE IF NOT EXISTS scores (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "username VARCHAR(50) NOT NULL, " +
                "game_type VARCHAR(30) DEFAULT 'general', " +
                "score INT NOT NULL DEFAULT 0, " +
                "time_taken INT NOT NULL DEFAULT 0, " +
                "difficulty VARCHAR(20) DEFAULT 'easy', " +
                "timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");

            st.execute("CREATE TABLE IF NOT EXISTS invitations (" +
                "id INT AUTO_INCREMENT PRIMARY KEY, " +
                "from_user VARCHAR(50) NOT NULL, " +
                "to_user VARCHAR(50) NOT NULL, " +
                "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "status VARCHAR(20) DEFAULT 'pending')");

        } catch (SQLException e) {
            System.err.println("[DB] Table init error: " + e.getMessage());
        }
    }

    public boolean isConnected() { return connection != null; }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hashed = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hashed) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Hashing error", e);
        }
    }

    public boolean register(String username, String password) throws SQLException {
        if (!isConnected()) return false;
        if (password.length() < 6) throw new SQLException("Password must be at least 6 characters.");
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new SQLException("Username already exists.");
        }
    }

    public boolean login(String username, String password) throws SQLException {
        if (!isConnected()) return false;
        String sql = "SELECT id FROM users WHERE username=? AND password=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashPassword(password));
            ResultSet rs = ps.executeQuery();
            return rs.next();
        }
    }

    public void saveScore(String username, int score, int timeTaken, String gameType, String difficulty) {
        if (!isConnected()) return;
        String sql = "INSERT INTO scores (username, score, time_taken, game_type, difficulty, timestamp) VALUES (?,?,?,?,?,NOW())";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, score);
            ps.setInt(3, timeTaken);
            ps.setString(4, gameType);
            ps.setString(5, difficulty);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[DB] Save score error: " + e.getMessage());
        }
    }

    public void saveScore(String username, int score, int timeTaken) {
        saveScore(username, score, timeTaken, "general", "easy");
    }

    public void saveScore(String username, int score) {
        saveScore(username, score, 0, "general", "easy");
    }

    public List<UserScore> getTopScoresByTime() {
        List<UserScore> list = new ArrayList<>();
        if (!isConnected()) return list;
        String sql = "SELECT username, MIN(time_taken) as best_time FROM scores WHERE time_taken > 0 GROUP BY username ORDER BY best_time ASC LIMIT 20";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new UserScore(rs.getString("username"), rs.getInt("best_time")));
        } catch (SQLException e) {
            System.err.println("[DB] Fetch error: " + e.getMessage());
        }
        return list;
    }

    public List<UserScore> getTopScores() {
        List<UserScore> list = new ArrayList<>();
        if (!isConnected()) return list;
        String sql = "SELECT username, MAX(score) as best_score FROM scores GROUP BY username ORDER BY best_score DESC LIMIT 20";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(new UserScore(rs.getString("username"), rs.getInt("best_score")));
        } catch (SQLException e) {
            System.err.println("[DB] Fetch error: " + e.getMessage());
        }
        return list;
    }

    public List<UserScore> getAllPlayers() {
        List<UserScore> list = new ArrayList<>();
        if (!isConnected()) return list;
        String sql = "SELECT u.username, COALESCE(MAX(s.score),0) as best_score, COALESCE(MIN(s.time_taken),0) as best_time " +
                     "FROM users u LEFT JOIN scores s ON u.username=s.username GROUP BY u.username ORDER BY best_score DESC";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new UserScore(rs.getString("username"), rs.getInt("best_score"), rs.getInt("best_time"), null));
            }
        } catch (SQLException e) {
            System.err.println("[DB] Fetch error: " + e.getMessage());
        }
        return list;
    }

    public int getUserScore(String username) {
        if (!isConnected()) return 0;
        String sql = "SELECT MAX(score) FROM scores WHERE username=?";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { /* ignore */ }
        return 0;
    }

    public int getUserBestTime(String username) {
        if (!isConnected()) return 0;
        String sql = "SELECT MIN(time_taken) FROM scores WHERE username=? AND time_taken > 0";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { /* ignore */ }
        return 0;
    }

    public List<String> getAllUsernames() {
        List<String> names = new ArrayList<>();
        if (!isConnected()) return names;
        String sql = "SELECT username FROM users ORDER BY username";
        try (Statement st = connection.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) names.add(rs.getString("username"));
        } catch (SQLException e) { /* ignore */ }
        return names;
    }

    public boolean sendInvitation(String from, String to) {
        if (!isConnected()) return false;
        String sql = "INSERT INTO invitations (from_user, to_user) VALUES (?,?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, from);
            ps.setString(2, to);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) { return false; }
    }

    public List<String> getPendingInvitations(String username) {
        List<String> inv = new ArrayList<>();
        if (!isConnected()) return inv;
        String sql = "SELECT from_user FROM invitations WHERE to_user=? AND status='pending'";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) inv.add(rs.getString("from_user"));
        } catch (SQLException e) { /* ignore */ }
        return inv;
    }
}
