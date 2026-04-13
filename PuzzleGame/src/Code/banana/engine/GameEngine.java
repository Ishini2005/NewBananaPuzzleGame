package Code.banana.engine;

import java.awt.image.BufferedImage;

public class GameEngine {
    private String thePlayer;
    private int score = 0;
    private GameServer theGames = new GameServer();
    private Game current = null;

    public GameEngine(String player) { thePlayer = player; }

    public BufferedImage nextGame() {
        current = theGames.getRandomGame();
        return current.getImage();
    }

    public boolean checkAnswer(int i) {
        if (current != null && i == current.getSolution()) {
            score++;
            return true;
        }
        return false;
    }

    public int getScore() { return score; }
}
