package Code.banana.engine;

import java.awt.image.BufferedImage;

/**
 * GameEngine — orchestrates one player's session with the Banana API puzzles.
 *
 * Flow:
 *   1. nextGame()     → asks GameServer to call the Banana API
 *   2. getImage()     → returns the image downloaded from the API URL
 *   3. checkAnswer()  → validates against the solution returned by the API
 *
 * Banana API: https://marcconrad.com/uob/banana/api.php?out=json
 * Docs:       https://marcconrad.com/uob/banana/doc.php
 * Examples:   https://github.com/marcconrad/comparativeintegratedsystems
 */
public class GameEngine {

    private final String thePlayer;
    private int          score   = 0;
    private final GameServer theGames = new GameServer();
    private Game         current = null;

    public GameEngine(String player) {
        this.thePlayer = player;
    }

    /**
     * Fetches the next puzzle from the Banana API via GameServer.
     * @return The puzzle image (from the API URL), or a locally drawn fallback image.
     */
    public BufferedImage nextGame() {
        current = theGames.getRandomGame();
        return current.getImage();
    }

    /**
     * Checks the player's answer against the solution returned by the Banana API.
     * @param i  The digit the player selected (0-9)
     * @return   true if correct
     */
    public boolean checkAnswer(int i) {
        if (current != null && i == current.getSolution()) {
            score++;
            return true;
        }
        return false;
    }

    public int    getScore()  { return score; }
    public String getPlayer() { return thePlayer; }
}
