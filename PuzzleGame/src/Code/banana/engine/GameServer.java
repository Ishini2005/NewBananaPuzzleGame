package Code.banana.engine;

import java.util.Random;

public class GameServer {
    private Random random = new Random();
    private String[] ops = {"+", "-", "*"};

    public Game getRandomGame() {
        String op = ops[random.nextInt(ops.length)];
        int a, b, sol;
        sol = random.nextInt(10);
        switch (op) {
            case "+":
                b = random.nextInt(20) + 1;
                a = b - sol;
                if (a < 0) { a = 0; b = a + sol; }
                break;
            case "-":
                a = random.nextInt(20) + sol;
                b = a - sol;
                break;
            case "*":
                int factor = random.nextInt(9) + 1;
                a = factor;
                b = factor * sol;
                break;
            default:
                a = 5; b = 5 + sol; op = "+";
        }
        return new Game(a, b, sol, op);
    }
}
