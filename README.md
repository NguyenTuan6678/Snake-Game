# 🐍 Snake Game — Retro Arcade Edition

A feature-rich, single-window Snake game built in Java Swing with a vibrant retro arcade aesthetic, multiple gameplay modes, animated intro screen, VS Bot split-screen, and full color customization.

---

## ✨ Features

- 🎮 **5 Gameplay Modes** — Classic, Frenzy, Maze, Time Attack, Portal
- 🤖 **VS Bot Mode** — Split-screen PvE with BFS-powered AI opponent
- 🎨 **Color Customization** — Choose snake, bot, and apple colors from a curated palette
- 🖥️ **Single-Window Flow** — All screens (intro, menu, game) live inside one window; no flashing or frame switches
- 🌟 **Animated Intro** — Retro typewriter title, crawling snake, and scanline CRT effect
- 📺 **Fullscreen Support** — Resizable and maximizable; play board centers with a neon arcade bezel
- 🏆 **Persistent High Scores** — Saved per mode/difficulty combination
- 🎵 **Retro Pixel Art Style** — PressStart2P font, pixel snake with eyes, colored apples with stem and gloss

---

## 🕹️ Gameplay Modes

| Mode | Description |
|---|---|
| **Classic** | Standard snake — eat apples, avoid walls and yourself. |
| **Frenzy** | 3 apples spawn at once with special types: 🟢 Standard (+1pt), 🟡 Golden (+3pt, expires 5s), 🟣 Poison (−1pt, shrinks). |
| **Maze** | Symmetrical wall obstacles fill the grid. Crash into one and it's game over. |
| **Time Attack** | Race against a 30-second countdown. 🟢 +5s / 🟡 +10s / 🟣 −5s per apple eaten. |
| **Portal** | A Teal and Pink portal pair spawn. Entering one teleports your head to the other. |

---

## ⌨️ Controls

| Action | Keys |
|---|---|
| Move Up | `W` / `↑` |
| Move Down | `S` / `↓` |
| Move Left | `A` / `←` |
| Move Right | `D` / `→` |
| Start Game / Restart | `SPACE` |
| Pause / Resume | `ESC` |
| Continue (while paused) | `C` |
| Restart (while paused) | `R` |
| Return to Main Menu | `M` (paused or game over) |

---

## 🏗️ Project Structure

```
SimpleSnakeGame/
├── src/
│   ├── Main.java                   # Entry point
│   └── game/
│       ├── core/
│       │   ├── Apple.java          # Apple types (Standard, Golden, Poison)
│       │   ├── Snake.java          # Snake body, movement, grow/shrink
│       │   └── SnakeBot.java       # BFS pathfinding AI
│       └── ui/
│           ├── MainMenu.java       # Main menu, mode selector, settings, customization
│           ├── GamePannel.java     # Game logic + rendering (all modes)
│           ├── IntroPanel.java     # Animated intro sequence
│           ├── PixelButton.java    # Custom retro pixel button component
│           └── Statics.java        # High score I/O + pixel font loader
├── src/resources/
│   └── PressStart2P.ttf            # Retro pixel font
├── out/                            # Compiled .class output directory
├── highscore.txt                   # Persisted high score data
└── README.md
```

---

## 🚀 Build & Run

### Prerequisites
- **Java JDK 17+** (uses pattern matching and enhanced switch expressions)

### Compile

```bash
javac -d out src/Main.java src/game/core/*.java src/game/ui/*.java
```

### Copy resources

```bash
mkdir -p out/resources
cp src/resources/* out/resources/
```

### Run

```bash
java -cp out Main
```

---

## 🎨 Color Palette

The UI is built around a cohesive retro arcade palette:

| Role | Color | Hex |
|---|---|---|
| Primary Border / Accent | Teal | `#00C8A0` |
| HUD Divider / Headings | Gold | `#F0B428` |
| Player Snake (default) | Mint | `#60D098` |
| Bot Snake (default) | Orange | `#E86020` |
| Apple (default) | Red | `#D83030` |
| Classic Mode | Blue | `#3860C0` |
| Maze Mode / Settings | Lavender | `#9080D0` |
| Portal Mode | Pink | `#E03090` |
| Background | Deep Navy | `#0D0D14` |

---

## 🛠️ Dependencies

This project has **zero external dependencies** — built entirely with the Java Standard Library:

- `javax.swing` — UI framework (JFrame, JPanel, JLabel, JButton, JComboBox, JTextPane)
- `java.awt` — Graphics2D rendering, Color, Font, Point
- `java.io` / `java.util.Properties` — High score persistence

---

## 👤 Author

**Harry Nguyen**
- GitHub: [@HarryNguyen6678](https://github.com/HarryNguyen6678)

---

## 🙏 Credits

- Original game concept inspired by [Bro Code](https://www.youtube.com/@BroCodez)
- Font: [Press Start 2P](https://fonts.google.com/specimen/Press+Start+2P) by CodeMan38 (SIL Open Font License)
