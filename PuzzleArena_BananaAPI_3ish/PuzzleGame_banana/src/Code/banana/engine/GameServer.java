package Code.banana.engine;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * GameServer — fetches a puzzle from the real Banana API.
 *
 * API endpoint: https://marcconrad.com/uob/banana/api.php?out=json
 *
 * JSON response format:
 *   { "question": "https://marcconrad.com/uob/banana/q/....png",
 *     "solution": 7 }
 *
 * Reference: https://marcconrad.com/uob/banana/doc.php
 *            https://github.com/marcconrad/comparativeintegratedsystems
 */
public class GameServer {

    // ── Banana API endpoint (JSON mode) ─────────────────────────────────────
    // Source: https://marcconrad.com/uob/banana/doc.php
    private static final String BANANA_API_URL =
            "https://marcconrad.com/uob/banana/api.php?out=json";

    /**
     * Calls the Banana API to get a fresh puzzle.
     * Returns a Game that holds the image URL and solution.
     * Falls back to a locally generated game if the network is unavailable.
     */
    public Game getRandomGame() {
        try {
            // 1. Open HTTP connection to the Banana API
            URL url = new URL(BANANA_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setConnectTimeout(5000);   // 5 second connection timeout
            conn.setReadTimeout(7000);      // 7 second read timeout
            conn.setRequestProperty("User-Agent", "PuzzleArena/1.0 Java");

            // 2. Read the JSON response
            int status = conn.getResponseCode();
            if (status != 200) {
                System.err.println("[BananaAPI] HTTP " + status + " — using fallback");
                return buildFallbackGame();
            }

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream()))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line.trim());
            }
            conn.disconnect();

            // 3. Parse JSON manually (no external library needed)
            //    Response: {"question":"https://...png","solution":7}
            String json     = sb.toString();
            String imageUrl = extractJsonString(json, "question");
            int    solution = extractJsonInt(json,    "solution");

            System.out.println("[BananaAPI] Got puzzle — solution=" + solution
                    + "  url=" + imageUrl);

            return new Game(imageUrl, solution);

        } catch (Exception e) {
            System.err.println("[BananaAPI] Failed to fetch puzzle: " + e.getMessage()
                    + " — using fallback");
            return buildFallbackGame();
        }
    }

    // ── JSON parsing helpers (no external library) ──────────────────────────

    /** Extracts the value of a JSON string field, e.g. "question":"..." */
    private String extractJsonString(String json, String key) {
        // Find  "key":"value"
        String search = "\"" + key + "\"";
        int idx = json.indexOf(search);
        if (idx < 0) throw new RuntimeException("Key not found: " + key);
        int colon  = json.indexOf(":", idx + search.length());
        int start  = json.indexOf("\"", colon + 1) + 1;
        int end    = json.indexOf("\"", start);
        return json.substring(start, end);
    }

    /** Extracts the value of a JSON integer field, e.g. "solution":7 */
    private int extractJsonInt(String json, String key) {
        String search = "\"" + key + "\"";
        int idx   = json.indexOf(search);
        if (idx < 0) throw new RuntimeException("Key not found: " + key);
        int colon = json.indexOf(":", idx + search.length());
        // Read digits after the colon
        int start = colon + 1;
        while (start < json.length() && !Character.isDigit(json.charAt(start))) start++;
        int end = start;
        while (end < json.length() && Character.isDigit(json.charAt(end))) end++;
        return Integer.parseInt(json.substring(start, end));
    }

    // ── Offline fallback ─────────────────────────────────────────────────────
    /** Generates a simple equation locally when the API is unreachable. */
    private Game buildFallbackGame() {
        java.util.Random rnd = new java.util.Random();
        String[] ops = {"+", "-", "*"};
        String op  = ops[rnd.nextInt(ops.length)];
        int sol = rnd.nextInt(10);
        int a, b;
        switch (op) {
            case "+":  b = rnd.nextInt(20)+1; a = b - sol; if(a<0){a=0;b=sol;} break;
            case "-":  a = rnd.nextInt(20)+sol; b = a - sol; break;
            default:   int f = rnd.nextInt(9)+1; a=f; b=f*sol; op="*"; break;
        }
        // null imageUrl signals Game to draw locally
        return new Game(null, a, b, sol, op);
    }
}
