package game.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import game.core.Snake;
import game.core.Apple;
import game.core.SnakeBot;

public class GamePannel extends JPanel implements ActionListener {
    private int screenWidth = 600;
    private final int screenHeight = 600;
    private final int unitSize = 25;
    
    private Snake snake;
    private Snake botSnake;
    
    // Mode specific attributes
    private final String gameplayMode; // "CLASSIC", "FRENZY", "MAZE", "TIME_ATTACK", "PORTAL"
    private final ArrayList<Apple> playerApples = new ArrayList<>();
    private final ArrayList<Apple> botApples = new ArrayList<>();
    private final Set<Point> mazeWalls = new HashSet<>();
    
    // Portals
    private Point portalA;
    private Point portalB;
    private Point botPortalA;
    private Point botPortalB;
    
    // Time Attack timers
    private int playerTimeLeft = 30;
    private int botTimeLeft = 30;
    private int timeTickCount = 0;
    
    private boolean running = false;
    private boolean waitingToStart = true;
    private boolean paused = false;
    private Timer timer;
    
    private int currentScore = 0;
    private int botScore = 0;
    private int highScore = 0;
    
    private final boolean vsBot;
    private final String difficulty;
    private final int delay;
    private final String highScoreKey;
    private String gameResult = "";
    
    private final Color customPlayerColor;
    private final Color customBotColor;
    private final Color customAppleColor;
    
    private Image appleImage = null;

    public GamePannel(boolean vsBot, String difficulty, String gameplayMode, Color playerColor, Color botColor, Color appleColor) {
        this.vsBot = vsBot;
        this.difficulty = difficulty;
        this.gameplayMode = gameplayMode;
        this.customPlayerColor = playerColor;
        this.customBotColor = botColor;
        this.customAppleColor = appleColor;
        
        if (vsBot) {
            this.screenWidth = 1000;
        }
        
        // Determine game speed delay based on difficulty
        switch (difficulty) {
            case "EASY" -> this.delay = 100;
            case "HARD" -> this.delay = 45;
            default -> this.delay = 70; // MEDIUM
        }
        
        // Map high score keys based on mode and gameplay
        this.highScoreKey = (vsBot ? "BOT_" : "SOLO_") + gameplayMode + "_" + difficulty;
        this.highScore = Statics.getHighScore(this.highScoreKey);
        
        this.setPreferredSize(new Dimension(screenWidth, screenHeight));
        this.setBackground(new Color(0x0D0D14)); // Deep arcade navy
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        
        // Add MouseListener to support clickable pause menu buttons
        this.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (paused && running) {
                    int W = getWidth();
                    int H = getHeight();
                    int boardW = vsBot ? 1000 : 600;
                    int boardH = 600;
                    int playX = Math.max(0, (W - boardW) / 2);
                    int playY = Math.max(0, (H - boardH) / 2);
                    
                    int mouseX = e.getX() - playX;
                    int mouseY = e.getY() - playY;
                    
                    int boxH = 310;
                    int boxY = (boardH - boxH) / 2;
                    
                    Font font = Statics.getPixelFont(9f);
                    FontMetrics metrics = getFontMetrics(font);
                    
                    if (isButtonClicked(mouseX, mouseY, "CONTINUE (C)", boxY + 115, metrics, boardW)) {
                        paused = false;
                        repaint();
                    } else if (isButtonClicked(mouseX, mouseY, "RESTART  (R)", boxY + 180, metrics, boardW)) {
                        startGame();
                    } else if (isButtonClicked(mouseX, mouseY, "MAIN MENU(M)", boxY + 245, metrics, boardW)) {
                        if (timer != null) {
                            timer.stop();
                        }
                        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(GamePannel.this);
                        if (frame instanceof MainMenu mainMenu) {
                            mainMenu.returnToMainMenu();
                        } else {
                            if (frame != null) {
                                frame.dispose();
                            }
                            new MainMenu();
                        }
                    }
                }
            }
        });
    }

    public GamePannel(boolean vsBot, String difficulty) {
        this(vsBot, difficulty, "CLASSIC", new Color(0x60D098), new Color(0xE86020), new Color(0xD83030));
    }

    public GamePannel() {
        this(false, "MEDIUM");
    }

    public void startGame() {
        resetGame();
        running = true;
        waitingToStart = false;
        paused = false;
        
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(delay, this);
        timer.start();
        
        this.requestFocusInWindow();
    }

    public void resetGame() {
        currentScore = 0;
        botScore = 0;
        gameResult = "";
        
        // Reset Time Attack Timers
        playerTimeLeft = 30;
        botTimeLeft = 30;
        timeTickCount = 0;
        
        // Reset obstacle walls
        mazeWalls.clear();
        if ("MAZE".equals(gameplayMode)) {
            if (vsBot) {
                // Left half center: 250. Walls at x = 250, and x = 125..250
                for (int y = 150; y <= 300; y += 25) mazeWalls.add(new Point(250, y));
                for (int x = 125; x <= 250; x += 25) mazeWalls.add(new Point(x, 450));
                
                // Right half center: 750. Walls at x = 750, and x = 750..875
                for (int y = 150; y <= 300; y += 25) mazeWalls.add(new Point(750, y));
                for (int x = 750; x <= 875; x += 25) mazeWalls.add(new Point(x, 450));
            } else {
                // Solo center: 300. Column at x = 300. Horizontal parts on left and right
                for (int y = 175; y <= 425; y += 25) mazeWalls.add(new Point(300, y));
                for (int x = 75; x <= 175; x += 25) mazeWalls.add(new Point(x, 300));
                for (int x = 425; x <= 525; x += 25) mazeWalls.add(new Point(x, 300));
            }
        }
        
        // Reset Portals
        portalA = null; portalB = null;
        botPortalA = null; botPortalB = null;
        if ("PORTAL".equals(gameplayMode)) {
            if (vsBot) {
                portalA    = new Point(100, 200); // teal portal A
                portalB    = new Point(400, 450); // pink portal B
                botPortalA = new Point(600, 200);
                botPortalB = new Point(900, 450);
            } else {
                portalA = new Point(100, 200);
                portalB = new Point(500, 450);
            }
        }

        // Spawn snakes
        if (vsBot) {
            snake    = new Snake(5, unitSize, new Point(100, 300), 'R', customPlayerColor);
            botSnake = new Snake(5, unitSize, new Point(850, 300), 'L', customBotColor);
        } else {
            snake = new Snake(5, unitSize, new Point(100, 300), 'R', customPlayerColor);
            botSnake = null;
        }
        
        // Spawn apples
        playerApples.clear();
        botApples.clear();
        int applesCount = "FRENZY".equals(gameplayMode) ? 3 : 1;
        
        for (int i = 0; i < applesCount; i++) {
            Apple a = new Apple(screenWidth, screenHeight, unitSize);
            a.spawn(getOccupiedPoints(), 0, (vsBot ? 500 : screenWidth), 50, screenHeight);
            playerApples.add(a);
        }
        
        if (vsBot) {
            for (int i = 0; i < applesCount; i++) {
                Apple a = new Apple(screenWidth, screenHeight, unitSize);
                a.spawn(getOccupiedPoints(), 500, screenWidth, 50, screenHeight);
                botApples.add(a);
            }
        }
    }

    private java.util.List<Point> getOccupiedPoints() {
        java.util.List<Point> list = new ArrayList<>();
        if (snake != null) {
            list.addAll(snake.getBody());
        }
        if (vsBot && botSnake != null) {
            list.addAll(botSnake.getBody());
        }
        list.addAll(mazeWalls);
        if (portalA != null) list.add(portalA);
        if (portalB != null) list.add(portalB);
        if (botPortalA != null) list.add(botPortalA);
        if (botPortalB != null) list.add(botPortalB);
        return list;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        draw(g);
    }

    private void draw(Graphics g) {
        int W = getWidth();
        int H = getHeight();
        
        int boardW = vsBot ? 1000 : 600;
        int boardH = 600;
        
        int playX = Math.max(0, (W - boardW) / 2);
        int playY = Math.max(0, (H - boardH) / 2);
        
        // 1. Deep palette background
        g.setColor(new Color(0x0D0D14));
        g.fillRect(0, 0, W, H);

        // Faint grid across entire window
        g.setColor(new Color(0x00C8A0, false) instanceof Color c ? new Color(c.getRed(), c.getGreen(), c.getBlue(), 8) : new Color(0, 200, 160, 8)); 
        for (int i = 0; i < W; i += 50) {
            g.drawLine(i, 0, i, H);
        }
        for (int j = 0; j < H; j += 50) {
            g.drawLine(0, j, W, j);
        }

        if (waitingToStart) {
            // Draw title container centered in frame
            g.setColor(new Color(0x0D0D14));
            g.fillRect(playX, playY, boardW, boardH);

            // Double line retro border — teal
            g.setColor(new Color(0x00C8A0));
            g.drawRect(playX + 30, playY + 30, boardW - 60, boardH - 60);
            g.drawRect(playX + 34, playY + 34, boardW - 68, boardH - 68);

            g.setColor(new Color(0x00C8A0));
            g.setFont(Statics.getPixelFont(18f));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("PRESS SPACE TO START", playX + (boardW - metrics.stringWidth("PRESS SPACE TO START")) / 2, playY + boardH / 2 - 40);

            g.setFont(Statics.getPixelFont(9f));
            g.setColor(new Color(0x8090A8));
            FontMetrics metrics2 = getFontMetrics(g.getFont());
            g.drawString(vsBot ? "MODE: VS BOT (SPLIT SCREEN)" : "MODE: SOLO", playX + (boardW - metrics2.stringWidth(vsBot ? "MODE: VS BOT (SPLIT SCREEN)" : "MODE: SOLO")) / 2, playY + boardH / 2 + 10);
            g.drawString("GAMEPLAY: " + gameplayMode, playX + (boardW - metrics2.stringWidth("GAMEPLAY: " + gameplayMode)) / 2, playY + boardH / 2 + 40);
            g.drawString("DIFFICULTY: " + difficulty, playX + (boardW - metrics2.stringWidth("DIFFICULTY: " + difficulty)) / 2, playY + boardH / 2 + 70);
        } else {
            // 2. Palette teal neon arcade bezel
            g.setColor(new Color(0, 200, 160, 40)); // outer glow
            g.drawRect(playX - 4, playY - 4, boardW + 8, boardH + 8);
            g.drawRect(playX - 2, playY - 2, boardW + 4, boardH + 4);

            g.setColor(new Color(0x00C8A0)); // teal inner border
            g.drawRect(playX, playY, boardW, boardH);
            
            // 3. Translate Graphics context to center the game relative coordinates
            g.translate(playX, playY);

            // Faint palette grid
            g.setColor(new Color(0, 200, 160, 12));
            for (int i = 0; i < boardW; i += unitSize) {
                g.drawLine(i, 50, i, boardH);
            }
            for (int j = 50; j <= boardH; j += unitSize) {
                g.drawLine(0, j, boardW, j);
            }

            // Draw Player Apples
            for (Apple a : playerApples) {
                drawPixelApple(g, a.getPosition(), a.getType(), customAppleColor);
            }

            // Draw Bot Apples
            if (vsBot) {
                for (Apple a : botApples) {
                    drawPixelApple(g, a.getPosition(), a.getType(), customAppleColor);
                }
            }

            // Draw Maze Obstacles
            if ("MAZE".equals(gameplayMode)) {
                g.setColor(new Color(110, 130, 150)); // Steel blue for walls
                for (Point p : mazeWalls) {
                    g.fillRect(p.x + 1, p.y + 1, unitSize - 2, unitSize - 2);
                    g.setColor(Color.BLACK);
                    g.drawRect(p.x, p.y, unitSize, unitSize);
                    g.setColor(new Color(110, 130, 150));
                }
            }

            // Draw Portals
            if ("PORTAL".equals(gameplayMode)) {
                if (portalA != null) drawPixelPortal(g, portalA, new Color(0, 180, 240)); // Blue Portal
                if (portalB != null) drawPixelPortal(g, portalB, new Color(220, 10, 60)); // Pink Portal
                
                if (vsBot) {
                    if (botPortalA != null) drawPixelPortal(g, botPortalA, new Color(0, 180, 240));
                    if (botPortalB != null) drawPixelPortal(g, botPortalB, new Color(220, 10, 60));
                }
            }

            // Draw Snakes
            if (snake != null) {
                drawSnake(g, snake);
            }
            if (vsBot && botSnake != null) {
                drawSnake(g, botSnake);
            }

            // Vertical divider for VS Bot
            if (vsBot) {
                g.setColor(new Color(0x00C8A0));
                g.fillRect(boardW / 2 - 1, 50, 2, boardH - 50);
            }

            // HUD bar
            g.setColor(new Color(0x0D0D14));
            g.fillRect(0, 0, boardW, 50);

            // HUD gold divider
            g.setColor(new Color(0xF0B428));
            g.fillRect(0, 48, boardW, 2);

            g.setColor(Color.WHITE);
            g.setFont(Statics.getPixelFont(10f));
            FontMetrics hudMetrics = getFontMetrics(g.getFont());
            String hudText;
            
            if ("TIME_ATTACK".equals(gameplayMode)) {
                if (vsBot) {
                    hudText = "YOU:" + currentScore + " (" + playerTimeLeft + "s)  BOT:" + botScore + " (" + botTimeLeft + "s)";
                } else {
                    hudText = "SCORE:" + currentScore + "  TIME:" + playerTimeLeft + "s  HIGH:" + highScore;
                }
            } else {
                if (vsBot) {
                    hudText = "YOU:" + currentScore + "  BOT:" + botScore;
                } else {
                    hudText = "SCORE:" + currentScore + "  HIGH:" + highScore;
                }
            }
            g.drawString(hudText, (boardW - hudMetrics.stringWidth(hudText)) / 2, 30);

            // Game Over Overlay
            if (!running) {
                showGameOver(g, boardW, boardH);
            }
            
            // Pause Menu Overlay
            if (paused) {
                drawPauseMenu(g, boardW, boardH);
            }
            
            // Restore Graphics translation
            g.translate(-playX, -playY);
        }
    }

    private void drawSnake(Graphics g, Snake s) {
        ArrayList<Point> body = s.getBody();
        Color bodyColor = s.getColor();
        Color headColor = bodyColor.brighter();
        
        // Draw body segments with retro pixel block shadow/highlight bevel
        for (int i = 1; i < body.size(); i++) {
            Point part = body.get(i);
            
            // Base shadow block
            g.setColor(bodyColor.darker().darker());
            g.fillRect(part.x, part.y, unitSize, unitSize);
            
            // Center body block
            g.setColor(bodyColor);
            g.fillRect(part.x + 2, part.y + 2, unitSize - 4, unitSize - 4);
            
            // Lighter highlight pixel (top-left)
            g.setColor(bodyColor.brighter().brighter());
            g.fillRect(part.x + 4, part.y + 4, 4, 4);
        }
        
        // Draw Head
        Point head = body.get(0);
        
        // Head Base shadow
        g.setColor(headColor.darker().darker());
        g.fillRect(head.x, head.y, unitSize, unitSize);
        
        // Inner Head Block
        g.setColor(headColor);
        g.fillRect(head.x + 2, head.y + 2, unitSize - 4, unitSize - 4);
        
        // Lighter highlight
        g.setColor(Color.WHITE);
        g.fillRect(head.x + 4, head.y + 4, 4, 4);
        
        // Draw retro blocky eyes
        int eyeSize = 6;
        int pupilSize = 3;
        char dir = s.getDirection();
        
        int eye1X = 0, eye1Y = 0, eye2X = 0, eye2Y = 0;
        int p1X = 0, p1Y = 0, p2X = 0, p2Y = 0;
        
        switch (dir) {
            case 'U' -> {
                eye1X = head.x + 3;     eye1Y = head.y + 3;
                eye2X = head.x + 15;    eye2Y = head.y + 3;
                p1X = eye1X + 1;        p1Y = eye1Y;
                p2X = eye2X + 1;        p2Y = eye2Y;
            }
            case 'D' -> {
                eye1X = head.x + 3;     eye1Y = head.y + 15;
                eye2X = head.x + 15;    eye2Y = head.y + 15;
                p1X = eye1X + 1;        p1Y = eye1Y + 2;
                p2X = eye2X + 1;        p2Y = eye2Y + 2;
            }
            case 'L' -> {
                eye1X = head.x + 3;     eye1Y = head.y + 3;
                eye2X = head.x + 3;     eye2Y = head.y + 15;
                p1X = eye1X;            p1Y = eye1Y + 1;
                p2X = eye2X;            p2Y = eye2Y + 1;
            }
            case 'R' -> {
                eye1X = head.x + 15;    eye1Y = head.y + 3;
                eye2X = head.x + 15;    eye2Y = head.y + 15;
                p1X = eye1X + 2;        p1Y = eye1Y + 1;
                p2X = eye2X + 2;        p2Y = eye2Y + 1;
            }
        }
        
        // Draw white eye bases
        g.setColor(Color.WHITE);
        g.fillRect(eye1X, eye1Y, eyeSize, eyeSize);
        g.fillRect(eye2X, eye2Y, eyeSize, eyeSize);
        
        // Draw black pupils
        g.setColor(Color.BLACK);
        g.fillRect(p1X, p1Y, pupilSize, pupilSize);
        g.fillRect(p2X, p2Y, pupilSize, pupilSize);
    }

    private void checkCollisions() {
        Point head = snake.getHead();
        
        // Check Player bounds — die when block edge touches the border
        int xBound = vsBot ? 500 : screenWidth;
        boolean playerCrash = head.x < unitSize                      // left wall
                           || head.x + unitSize >= xBound            // right wall / divider
                           || head.y < 50                            // HUD top wall
                           || head.y + unitSize >= screenHeight;     // bottom wall
        
        // Check Player self-collision
        if (!playerCrash) {
            playerCrash = snake.checkCollision();
        }
        
        // Check Maze wall collision for player
        if (!playerCrash && "MAZE".equals(gameplayMode)) {
            playerCrash = mazeWalls.contains(head);
        }
        
        // Check Time Attack death condition for player
        if (!playerCrash && "TIME_ATTACK".equals(gameplayMode) && playerTimeLeft <= 0) {
            playerCrash = true;
        }
        
        boolean botCrash = false;
        
        if (vsBot) {
            Point botHead = botSnake.getHead();
            
            // Check Bot bounds — die when block edge touches the border
            botCrash = botHead.x < 500 + unitSize                    // left divider wall
                    || botHead.x + unitSize >= screenWidth            // right wall
                    || botHead.y < 50                                // HUD top wall
                    || botHead.y + unitSize >= screenHeight;         // bottom wall
            
            // Check Bot self-collision
            if (!botCrash) {
                botCrash = botSnake.checkCollision();
            }
            
            // Check Maze wall collision for bot
            if (!botCrash && "MAZE".equals(gameplayMode)) {
                botCrash = mazeWalls.contains(botHead);
            }
            
            // Check Time Attack death condition for bot
            if (!botCrash && "TIME_ATTACK".equals(gameplayMode) && botTimeLeft <= 0) {
                botCrash = true;
            }
        }
        
        if (playerCrash || botCrash) {
            running = false;
            if (timer != null) {
                timer.stop();
            }
            
            // Establish game over messages
            if (vsBot) {
                if (playerCrash && botCrash) {
                    gameResult = "TIE GAME!";
                } else if (playerCrash) {
                    gameResult = "BOT WINS!";
                } else {
                    gameResult = "YOU WIN!";
                }
            } else {
                gameResult = "GAME OVER";
            }
            
            // Save high score if necessary
            if (currentScore > highScore) {
                highScore = currentScore;
                Statics.saveHighScore(highScoreKey, highScore);
            }
        }
    }

    private void drawPauseMenu(Graphics g, int boardW, int boardH) {
        g.setColor(new Color(13, 13, 20, 185));
        g.fillRect(0, 0, boardW, boardH);

        // Retro dialog box for pause
        int boxW = 400;
        int boxH = 310;
        int boxX = (boardW - boxW) / 2;
        int boxY = (boardH - boxH) / 2;
        
        g.setColor(new Color(0x0D0D14));
        g.fillRect(boxX, boxY, boxW, boxH);

        g.setColor(new Color(0x00C8A0)); // teal border
        g.drawRect(boxX + 4, boxY + 4, boxW - 8, boxH - 8);
        g.drawRect(boxX + 8, boxY + 8, boxW - 16, boxH - 16);

        // PAUSED Title
        g.setColor(new Color(0xF0B428)); // gold
        g.setFont(Statics.getPixelFont(18f));
        FontMetrics metrics = getFontMetrics(g.getFont());
        g.drawString("PAUSED", (boardW - metrics.stringWidth("PAUSED")) / 2, boxY + 45);

        // Action Options
        g.setFont(Statics.getPixelFont(9f));
        FontMetrics hintMetrics = getFontMetrics(g.getFont());

        drawPauseButton(g, "CONTINUE (C)", boxY + 115, hintMetrics, new Color(0x00C8A0), Color.BLACK, boardW);
        drawPauseButton(g, "RESTART  (R)", boxY + 180, hintMetrics, new Color(0xF0B428), Color.BLACK, boardW);
        drawPauseButton(g, "MAIN MENU(M)", boxY + 245, hintMetrics, new Color(0xD83030), Color.WHITE, boardW);
    }

    private void drawPauseButton(Graphics g, String text, int y, FontMetrics metrics, Color bgColor, Color textColor, int boardW) {
        int textWidth = metrics.stringWidth(text);
        int btnWidth = textWidth + 36;
        int btnHeight = 40;
        int x = boardW / 2 - btnWidth / 2;
        
        // Black outline border (2px on each side)
        g.setColor(new Color(15, 15, 25)); // Dark Navy
        g.fillRect(x, y - 26, btnWidth, btnHeight);
        
        // Inner button center
        g.setColor(bgColor); 
        g.fillRect(x + 2, y - 24, btnWidth - 4, btnHeight - 4);
        
        // Light highlight borders (top and left) for retro 3D depth
        int rectX = x + 2;
        int rectY = y - 24;
        int w = btnWidth - 4;
        int h = btnHeight - 4;
        
        g.setColor(new Color(255, 255, 255, 100)); // semi-trans white
        g.fillRect(rectX, rectY, w, 4); // top highlight
        g.fillRect(rectX, rectY, 4, h); // left highlight
        
        // Dark shadow borders (bottom and right)
        g.setColor(new Color(0, 0, 0, 100)); // semi-trans black
        g.fillRect(rectX, rectY + h - 4, w, 4); // bottom shadow
        g.fillRect(rectX + w - 4, rectY, 4, h); // right shadow
        
        // White text
        g.setColor(textColor);
        g.drawString(text, x + (btnWidth - textWidth) / 2, y);
    }

    private void showGameOver(Graphics g, int boardW, int boardH) {
        g.setColor(new Color(13, 13, 20, 195));
        g.fillRect(0, 0, boardW, boardH);

        int boxW = 480;
        int boxH = 280;
        int boxX = (boardW - boxW) / 2;
        int boxY = (boardH - boxH) / 2;

        g.setColor(new Color(0x0D0D14));
        g.fillRect(boxX, boxY, boxW, boxH);
        g.setColor(new Color(0x00C8A0)); // teal border
        g.drawRect(boxX + 4, boxY + 4, boxW - 8, boxH - 8);
        g.drawRect(boxX + 8, boxY + 8, boxW - 16, boxH - 16);

        // Title text
        g.setFont(Statics.getPixelFont(22f));
        FontMetrics fmTitle = getFontMetrics(g.getFont());
        
        if ("BOT WINS!".equals(gameResult) || "GAME OVER".equals(gameResult)) {
            g.setColor(new Color(0xD83030));
        } else {
            g.setColor(new Color(0x60D098)); // mint win color
        }
        g.drawString(gameResult, boxX + (boxW - fmTitle.stringWidth(gameResult)) / 2, boxY + 60);

        // Subtitle score text
        g.setColor(Color.WHITE);
        g.setFont(Statics.getPixelFont(10f));
        FontMetrics fmScores = getFontMetrics(g.getFont());
        String scoreText;
        if (vsBot) {
            scoreText = "PLAYER:" + currentScore + "  BOT:" + botScore;
        } else {
            scoreText = "SCORE:" + currentScore + "  HIGH:" + highScore;
        }
        g.drawString(scoreText, boxX + (boxW - fmScores.stringWidth(scoreText)) / 2, boxY + 120);

        // Hint text
        g.setColor(new Color(0x8090A8));
        g.setFont(Statics.getPixelFont(8f));
        FontMetrics fmHint = getFontMetrics(g.getFont());
        g.drawString("PRESS SPACE TO RESTART", boxX + (boxW - fmHint.stringWidth("PRESS SPACE TO RESTART")) / 2, boxY + 180);
        g.drawString("PRESS M TO RETURN TO MENU", boxX + (boxW - fmHint.stringWidth("PRESS M TO RETURN TO MENU")) / 2, boxY + 215);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (running && !paused) {
            snake.move();
            
            if (vsBot) {
                // Extra obstacles for bot: portals (to prevent loops) + maze walls
                ArrayList<Point> extraObs = new ArrayList<>(mazeWalls);
                if (botPortalA != null) extraObs.add(botPortalA);
                if (botPortalB != null) extraObs.add(botPortalB);
                
                char botNextDir = SnakeBot.determineNextMove(botSnake, snake, botApples.get(0).getPosition(), screenWidth, screenHeight, unitSize, 500, screenWidth, extraObs);
                botSnake.setDirection(botNextDir);
                botSnake.move();
            }
            
            // 1. Portal Teleport checks
            if ("PORTAL".equals(gameplayMode)) {
                Point head = snake.getHead();
                if (head.equals(portalA)) {
                    snake.getBody().set(0, new Point(portalB));
                } else if (head.equals(portalB)) {
                    snake.getBody().set(0, new Point(portalA));
                }
                
                if (vsBot) {
                    Point botHead = botSnake.getHead();
                    if (botHead.equals(botPortalA)) {
                        botSnake.getBody().set(0, new Point(botPortalB));
                    } else if (botHead.equals(botPortalB)) {
                        botSnake.getBody().set(0, new Point(botPortalA));
                    }
                }
            }
            
            // 2. Check eating apples (Player side)
            for (int i = 0; i < playerApples.size(); i++) {
                Apple a = playerApples.get(i);
                if (snake.getHead().equals(a.getPosition())) {
                    if (a.getType() == Apple.AppleType.STANDARD) {
                        snake.grow();
                        currentScore++;
                        if ("TIME_ATTACK".equals(gameplayMode)) playerTimeLeft = Math.min(99, playerTimeLeft + 5);
                    } else if (a.getType() == Apple.AppleType.GOLDEN) {
                        snake.grow();
                        currentScore += 3;
                        if ("TIME_ATTACK".equals(gameplayMode)) playerTimeLeft = Math.min(99, playerTimeLeft + 10);
                    } else if (a.getType() == Apple.AppleType.POISON) {
                        snake.shrink(2);
                        currentScore = Math.max(0, currentScore - 1);
                        if ("TIME_ATTACK".equals(gameplayMode)) playerTimeLeft = Math.max(1, playerTimeLeft - 5);
                    }
                    a.spawn(getOccupiedPoints(), 0, (vsBot ? 500 : screenWidth), 50, screenHeight);
                    break;
                }
            }
            
            // 3. Check eating apples (Bot side)
            if (vsBot && botSnake != null) {
                for (int i = 0; i < botApples.size(); i++) {
                    Apple a = botApples.get(i);
                    if (botSnake.getHead().equals(a.getPosition())) {
                        if (a.getType() == Apple.AppleType.STANDARD) {
                            botSnake.grow();
                            botScore++;
                            if ("TIME_ATTACK".equals(gameplayMode)) botTimeLeft = Math.min(99, botTimeLeft + 5);
                        } else if (a.getType() == Apple.AppleType.GOLDEN) {
                            botSnake.grow();
                            botScore += 3;
                            if ("TIME_ATTACK".equals(gameplayMode)) botTimeLeft = Math.min(99, botTimeLeft + 10);
                        } else if (a.getType() == Apple.AppleType.POISON) {
                            botSnake.shrink(2);
                            botScore = Math.max(0, botScore - 1);
                            if ("TIME_ATTACK".equals(gameplayMode)) botTimeLeft = Math.max(1, botTimeLeft - 5);
                        }
                        a.spawn(getOccupiedPoints(), 500, screenWidth, 50, screenHeight);
                        break;
                    }
                }
            }
            
            // 4. Time attack timer ticking (every 1 second)
            if ("TIME_ATTACK".equals(gameplayMode) || "FRENZY".equals(gameplayMode)) {
                timeTickCount += delay;
                if (timeTickCount >= 1000) {
                    timeTickCount = 0;
                    
                    if ("TIME_ATTACK".equals(gameplayMode)) {
                        playerTimeLeft--;
                        if (vsBot) botTimeLeft--;
                    }
                    
                    // Golden Apple Timer countdown and expiration in Frenzy Mode
                    for (Apple a : playerApples) {
                        if (a.getType() == Apple.AppleType.GOLDEN) {
                            a.decrementGoldenTimer();
                            if (a.getGoldenTimer() <= 0) {
                                a.spawn(getOccupiedPoints(), 0, (vsBot ? 500 : screenWidth), 50, screenHeight);
                            }
                        }
                    }
                    
                    if (vsBot) {
                        for (Apple a : botApples) {
                            if (a.getType() == Apple.AppleType.GOLDEN) {
                                a.decrementGoldenTimer();
                                if (a.getGoldenTimer() <= 0) {
                                    a.spawn(getOccupiedPoints(), 500, screenWidth, 50, screenHeight);
                                }
                            }
                        }
                    }
                }
            }
            
            checkCollisions();
        }
        repaint();
    }

    private void drawPixelPortal(Graphics g, Point pos, Color color) {
        g.setColor(color);
        g.drawRect(pos.x + 2, pos.y + 2, unitSize - 4, unitSize - 4);
        g.drawRect(pos.x + 4, pos.y + 4, unitSize - 8, unitSize - 8);
        g.fillRect(pos.x + 8, pos.y + 8, unitSize - 16, unitSize - 16);
    }

    private void drawPixelApple(Graphics g, Point pos, Apple.AppleType type, Color customColor) {
        Color color = switch (type) {
            case STANDARD -> customColor;
            case GOLDEN   -> new Color(0xF0B428); // palette gold
            case POISON   -> new Color(0x9080D0); // palette lavender-purple
        };
        
        // Base apple square block
        g.setColor(color);
        g.fillRect(pos.x + 2, pos.y + 2, unitSize - 4, unitSize - 4);
        
        // Brown stem (2x4 pixels at top-middle)
        g.setColor(new Color(110, 60, 50));
        g.fillRect(pos.x + unitSize / 2 - 1, pos.y, 2, 4);
        
        // Highlight pixel (top-left inside apple)
        g.setColor(new Color(255, 255, 255, 120));
        g.fillRect(pos.x + 4, pos.y + 4, 3, 3);
    }

    private boolean isButtonClicked(int mouseX, int mouseY, String text, int y, FontMetrics metrics, int boardW) {
        int textWidth = metrics.stringWidth(text);
        int btnWidth = textWidth + 36;
        int btnHeight = 40;
        int xMin = boardW / 2 - btnWidth / 2;
        int xMax = boardW / 2 + btnWidth / 2;
        int yMin = y - 26;
        int yMax = y - 26 + btnHeight;
        
        return mouseX >= xMin && mouseX <= xMax && mouseY >= yMin && mouseY <= yMax;
    }
    
    private class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();
            
            // Controls direction changes
            if (running && !paused) {
                if (key == KeyEvent.VK_W || key == KeyEvent.VK_UP) {
                    snake.setDirection('U');
                } else if (key == KeyEvent.VK_S || key == KeyEvent.VK_DOWN) {
                    snake.setDirection('D');
                } else if (key == KeyEvent.VK_A || key == KeyEvent.VK_LEFT) {
                    snake.setDirection('L');
                } else if (key == KeyEvent.VK_D || key == KeyEvent.VK_RIGHT) {
                    snake.setDirection('R');
                }
            }

            // General Game States Control
            switch (key) {
                case KeyEvent.VK_SPACE -> {
                    if (waitingToStart || !running) {
                        startGame();
                    }
                }
                case KeyEvent.VK_ESCAPE -> {
                    if (running) {
                        paused = !paused;
                    }
                }
                case KeyEvent.VK_C -> {
                    if (running && paused) {
                        paused = false;
                    }
                }
                case KeyEvent.VK_R -> {
                    if (paused || !running) {
                        startGame();
                    }
                }
                case KeyEvent.VK_M -> {
                    if (paused || !running || waitingToStart) {
                        if (timer != null) {
                            timer.stop();
                        }
                        JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(GamePannel.this);
                        if (frame instanceof MainMenu mainMenu) {
                            mainMenu.returnToMainMenu();
                        } else {
                            if (frame != null) {
                                frame.dispose();
                            }
                            new MainMenu();
                        }
                    }
                }
            }
        }
    }
}
