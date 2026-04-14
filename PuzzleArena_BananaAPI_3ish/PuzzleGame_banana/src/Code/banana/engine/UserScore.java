package Code.banana.engine;

import java.sql.Timestamp;

public class UserScore {
    private String username;
    private int score;
    private int timeTaken;
    private Timestamp timestamp;

    public UserScore(String username, int score, int timeTaken, Timestamp timestamp) {
        this.username  = username;
        this.score     = score;
        this.timeTaken = timeTaken;
        this.timestamp = timestamp;
    }

    public UserScore(String username, int timeTaken) {
        this.username  = username;
        this.timeTaken = timeTaken;
    }

    public String getUsername() { return username; }
    public int getScore()       { return score; }
    public int getTimeTaken()   { return timeTaken; }
    public Timestamp getTimestamp() { return timestamp; }

    public void setUsername(String username) { this.username = username; }
    public void setScore(int score)          { this.score = score; }
    public void setTimeTaken(int t)          { this.timeTaken = t; }
    public void setTimestamp(Timestamp ts)   { this.timestamp = ts; }
}
