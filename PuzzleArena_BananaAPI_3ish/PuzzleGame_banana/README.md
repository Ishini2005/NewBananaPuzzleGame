# 🎮 Puzzle Arena

A feature-rich Java Swing puzzle game suite with a modern dark UI.

---

## 🎯 Features

- **3 Mini-Games:**
  - 🃏 Picture Match — Emoji card flip game (Beginner / Intermediate / Advanced)
  - 📝 Word Puzzle — Hangman-style word guessing with hints
  - ➗ Equation Game — Solve missing-value math equations

- **User System:**
  - Login / Register with SHA-256 hashed passwords
  - Guest play (no account needed)
  - Session timer shown in hub

- **Leaderboard:**
  - All Players tab
  - Top Scores tab
  - Best Times tab
  - Highlights your own row

- **Invite Friends** (requires DB)

- **Live timer** counting during gameplay and session

---

## 📋 Requirements

| Tool | Version |
|------|---------|
| Java JDK | 11 or higher |
| MySQL / phpMyAdmin | 5.7+ or MariaDB 10+ |
| MySQL Connector/J | 8.0.x |

---

## 🗄️ Database Setup (phpMyAdmin)

1. Open **phpMyAdmin** → click **SQL** tab
2. Paste and run the contents of `database_setup.sql`
3. This creates the `puzzle_game_db` database with all tables

**Default DB config** (edit `DataBaseManager.java` to change):
```
Host:     localhost
Port:     3306
Database: puzzle_game_db
User:     root
Password: (empty)
```

---

## 🔧 MySQL Connector JAR

1. Download **mysql-connector-j-8.0.33.jar** from:  
   https://dev.mysql.com/downloads/connector/j/
2. Place it in the `lib/` folder

---

## 🚀 Running the Game

### Windows
```
Double-click build_and_run.bat
```
Or in Command Prompt:
```cmd
build_and_run.bat
```

### Linux / macOS
```bash
chmod +x build_and_run.sh
./build_and_run.sh
```

### Manual compile & run
```bash
# Compile
javac -cp "src;lib/mysql-connector-j-8.0.33.jar" -d out -sourcepath src src/Code/Main.java

# Run
java -cp "out;lib/mysql-connector-j-8.0.33.jar" Code.Main
```

---

## 📁 Project Structure

```
PuzzleGame/
├── src/
│   └── Code/
│       ├── Main.java                   Entry point
│       ├── Theme.java                  UI design system
│       ├── LoginScreen.java            Login / Register / Guest
│       ├── GameHub.java                Main dashboard
│       ├── PictureMatchLevelSelect.java  Level chooser
│       ├── PictureMatchGame.java       Emoji matching game
│       ├── WordPuzzleGame.java         Hangman word puzzle
│       ├── EquationGame.java           Math equation game
│       ├── LeaderboardScreen.java      Leaderboard (3 tabs)
│       ├── banana/engine/
│       │   ├── Game.java
│       │   ├── GameEngine.java
│       │   ├── GameServer.java
│       │   ├── Session.java
│       │   ├── UserFeedback.java
│       │   └── UserScore.java
│       └── database/
│           └── DataBaseManager.java    MySQL integration
├── lib/
│   └── (place mysql-connector-j.jar here)
├── database_setup.sql
├── build_and_run.bat    (Windows)
├── build_and_run.sh     (Linux/Mac)
└── README.md
```

---

## 🎮 How to Play

### Picture Match
- Flip cards to find matching emoji pairs
- Use hints to briefly reveal all cards
- Beginner: 4×4, 120s | Intermediate: 6×6, 90s | Advanced: 8×8, 60s

### Word Puzzle
- Guess the hidden word letter by letter
- You have 6 wrong guesses before the hangman is complete
- A hint clue is shown for each word

### Equation Game
- An equation with a missing number is shown (e.g. `5 + ? = 8`)
- Press the number button (0–9) that fills the blank
- You have 90 seconds to answer as many as possible

---

## 🔌 Running Without a Database

The game launches in **demo mode** if MySQL is unavailable:
- Login/Register are disabled — use Guest mode
- Leaderboard shows sample data
- Scores are not saved

---

## 📞 Invite Friends

From the Hub, click **Invite Friends** to send an in-app invitation to any registered user. Invitations are stored in the `invitations` table in the database.
