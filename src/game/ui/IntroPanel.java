package game.ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

/**
 * Animated intro panel shown before the main menu.
 *
 * Sequence:
 *  Phase 0 (0-60 ticks):   Black fade-in of background
 *  Phase 1 (60-130 ticks): Snake crawls in from left
 *  Phase 2 (130-210 ticks):Title chars type in one by one
 *  Phase 3 (210-300 ticks): Subtitle + "PRESS ANY KEY" blink
 *  Phase 4: Player presses any key → callback fires
 */
public class IntroPanel extends JPanel {

    // ── Constants ──────────────────────────────────────────────────────────────
    private static final int UNIT   = 20;   // pixel size of one snake segment
    private static final int FPS    = 60;   // target FPS
    private static final int DELAY  = 1000 / FPS;

    private static final Color C_BG      = new Color(10, 10, 18);
    private static final Color C_CYAN    = new Color(0, 220, 240);
    private static final Color C_YELLOW  = new Color(255, 220, 90);
    private static final Color C_GREEN   = new Color(70, 200, 100);
    private static final Color C_DIM     = new Color(80, 90, 110);
    private static final Color C_GLOW    = new Color(0, 220, 240, 18);

    // ── State ──────────────────────────────────────────────────────────────────
    private int tick = 0;
    private Timer timer;
    private final Runnable onFinish;

    // Snake animation data
    private final ArrayList<Point> snakeBody  = new ArrayList<>();
    private static final int SNAKE_LEN = 14;
    private int snakeX = -SNAKE_LEN * UNIT; // starts off-screen left
    private final int snakeY = 0; // will be resolved dynamically

    // Title typewriter
    private static final String TITLE     = "SNAKE GAME";
    private int charsRevealed = 0;
    private int charTimer     = 0;

    // Blink state
    private boolean blinkOn = true;
    private int blinkTimer  = 0;

    // Scanline animation offset
    private int scanlineOffset = 0;

    // ── Constructor ────────────────────────────────────────────────────────────
    public IntroPanel(Runnable onFinish) {
        this.onFinish = onFinish;
        setBackground(C_BG);
        setFocusable(true);

        // Any key press skips to finish
        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (tick > 60) finish();
            }
        });
        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                if (tick > 60) finish();
            }
        });

        // Build initial snake positions
        for (int i = 0; i < SNAKE_LEN; i++) {
            snakeBody.add(new Point(snakeX - i * UNIT, 0));
        }

        timer = new Timer(DELAY, e -> {
            tick++;
            update();
            repaint();
        });
        timer.start();
    }

    // ── Update logic ───────────────────────────────────────────────────────────
    private void update() {
        scanlineOffset = (scanlineOffset + 1) % 8;

        // Phase 1: snake crawls across screen
        if (tick >= 40 && tick <= 190) {
            int targetSnakeY = getHeight() / 2 + 40;
            // Move head right
            Point head = snakeBody.get(0);
            for (int i = snakeBody.size() - 1; i > 0; i--) {
                snakeBody.get(i).setLocation(snakeBody.get(i - 1));
            }
            snakeBody.get(0).setLocation(head.x + 4, targetSnakeY);
        }

        // Phase 2: typewriter
        if (tick >= 140) {
            charTimer++;
            if (charTimer % 5 == 0 && charsRevealed < TITLE.length()) {
                charsRevealed++;
            }
        }

        // Blink
        blinkTimer++;
        if (blinkTimer % 28 == 0) blinkOn = !blinkOn;

        // Auto-advance after ~5 seconds
        if (tick >= 360) finish();
    }

    private void finish() {
        if (timer.isRunning()) {
            timer.stop();
            SwingUtilities.invokeLater(onFinish);
        }
    }

    // ── Paint ──────────────────────────────────────────────────────────────────
    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int W = getWidth();
        int H = getHeight();

        // ── 1. Background ─────────────────────────────────────────────────────
        // Fade background in from black
        int bgAlpha = Math.min(255, tick * 6);
        g.setColor(new Color(10, 10, 18, bgAlpha));
        g.fillRect(0, 0, W, H);

        // ── 2. Faint dot grid ─────────────────────────────────────────────────
        if (tick > 20) {
            int gridAlpha = Math.min(40, (tick - 20) * 2);
            g.setColor(new Color(100, 120, 160, gridAlpha));
            for (int x = 0; x < W; x += 40) {
                for (int y = 0; y < H; y += 40) {
                    g.fillRect(x, y, 2, 2);
                }
            }
        }

        // ── 3. Snake crawl ────────────────────────────────────────────────────
        if (tick >= 40) {
            int snakeAlpha = Math.min(255, (tick - 40) * 12);
            drawIntroSnake(g, snakeAlpha);
        }

        // ── 4. Title typewriter ───────────────────────────────────────────────
        if (tick >= 140 && charsRevealed > 0) {
            drawTitle(g, W, H);
        }

        // ── 5. Subtitle + blink ───────────────────────────────────────────────
        if (tick >= 230) {
            drawSubtitles(g, W, H);
        }

        // ── 6. Neon corner brackets ───────────────────────────────────────────
        if (tick >= 60) {
            int bracketAlpha = Math.min(200, (tick - 60) * 5);
            drawCornerBrackets(g, W, H, bracketAlpha);
        }

        // ── 7. Scanlines overlay ──────────────────────────────────────────────
        g.setColor(new Color(0, 0, 0, 28));
        for (int y = scanlineOffset; y < H; y += 4) {
            g.drawLine(0, y, W, y);
        }
    }

    private void drawIntroSnake(Graphics g, int alpha) {
        int H = getHeight();
        int snakeMidY = H / 2 + 40;

        for (int i = snakeBody.size() - 1; i >= 0; i--) {
            Point p = snakeBody.get(i);
            if (p.x < -UNIT || p.x > getWidth() + UNIT) continue;

            float t = (float) i / snakeBody.size();
            // Color fades from bright green (head) to dim (tail)
            int r = (int) (C_GREEN.getRed()   * (1 - t) + C_DIM.getRed()   * t);
            int gv= (int) (C_GREEN.getGreen() * (1 - t) + C_DIM.getGreen() * t);
            int b = (int) (C_GREEN.getBlue()  * (1 - t) + C_DIM.getBlue()  * t);

            Color bodyColor = new Color(
                    Math.max(0, Math.min(255, r)),
                    Math.max(0, Math.min(255, gv)),
                    Math.max(0, Math.min(255, b)),
                    Math.min(255, alpha));

            if (i == 0) {
                // Head: slightly brighter, with eyes
                g.setColor(bodyColor.brighter());
                g.fillRoundRect(p.x, snakeMidY, UNIT, UNIT, 6, 6);
                // Eyes
                g.setColor(new Color(255, 255, 255, alpha));
                g.fillRect(p.x + 13, snakeMidY + 4, 4, 4);
                g.fillRect(p.x + 13, snakeMidY + 11, 4, 4);
                g.setColor(new Color(0, 0, 0, alpha));
                g.fillRect(p.x + 14, snakeMidY + 5, 2, 2);
                g.fillRect(p.x + 14, snakeMidY + 12, 2, 2);
            } else {
                // Body segment with pixel highlight
                g.setColor(bodyColor);
                g.fillRect(p.x + 1, snakeMidY + 1, UNIT - 2, UNIT - 2);
                // Highlight
                Color highlightColor = new Color(255, 255, 255, Math.min(60, alpha / 4));
                g.setColor(highlightColor);
                g.fillRect(p.x + 3, snakeMidY + 3, 4, 4);
            }
        }
    }

    private void drawTitle(Graphics g, int W, int H) {
        // Glow backdrop
        int titleAlpha = Math.min(255, (tick - 140) * 10);
        String revealed = TITLE.substring(0, charsRevealed);

        // Outer glow pass
        Font bigFont = Statics.getPixelFont(28f);
        g.setFont(bigFont);
        FontMetrics fm = g.getFontMetrics();
        int textW = fm.stringWidth(TITLE);
        int textX = (W - textW) / 2;
        int textY = H / 2 - 60;

        // Draw glow layers
        for (int spread = 8; spread >= 1; spread--) {
            int glowAlpha = Math.min(titleAlpha / 3, 30 - spread * 3);
            if (glowAlpha > 0) {
                g.setColor(new Color(C_CYAN.getRed(), C_CYAN.getGreen(), C_CYAN.getBlue(), glowAlpha));
                g.drawString(revealed, textX - spread, textY);
                g.drawString(revealed, textX + spread, textY);
                g.drawString(revealed, textX, textY - spread);
                g.drawString(revealed, textX, textY + spread);
            }
        }

        // Main title text
        g.setColor(new Color(C_CYAN.getRed(), C_CYAN.getGreen(), C_CYAN.getBlue(),
                Math.min(255, titleAlpha)));
        g.drawString(revealed, textX, textY);

        // Blinking cursor after last char if still typing
        if (charsRevealed < TITLE.length() && blinkOn) {
            int cursorX = textX + fm.stringWidth(revealed);
            g.setColor(new Color(255, 255, 255, Math.min(200, titleAlpha)));
            g.fillRect(cursorX + 4, textY - fm.getAscent() + 4, 16, fm.getAscent() - 4);
        }

        // Horizontal neon underline below title
        if (charsRevealed == TITLE.length()) {
            int lineAlpha = Math.min(255, (tick - 170) * 8);
            g.setColor(new Color(C_YELLOW.getRed(), C_YELLOW.getGreen(), C_YELLOW.getBlue(),
                    Math.min(255, lineAlpha)));
            g.fillRect(textX, textY + 10, textW, 2);
            g.setColor(new Color(255, 255, 255, Math.min(60, lineAlpha / 3)));
            g.fillRect(textX, textY + 13, textW, 1);
        }
    }

    private void drawSubtitles(Graphics g, int W, int H) {
        int subAlpha = Math.min(255, (tick - 230) * 8);

        // "RETRO EDITION" subtitle
        Font subFont = Statics.getPixelFont(10f);
        g.setFont(subFont);
        FontMetrics fm = g.getFontMetrics();
        String sub = "RETRO  EDITION";
        int subX = (W - fm.stringWidth(sub)) / 2;
        int subY = H / 2 - 18;
        g.setColor(new Color(C_YELLOW.getRed(), C_YELLOW.getGreen(), C_YELLOW.getBlue(),
                Math.min(255, subAlpha)));
        g.drawString(sub, subX, subY);

        // "PRESS ANY KEY" blink
        if (blinkOn && tick >= 260) {
            Font hintFont = Statics.getPixelFont(8f);
            g.setFont(hintFont);
            FontMetrics hm = g.getFontMetrics();
            String hint = "PRESS ANY KEY TO CONTINUE";
            int hintX = (W - hm.stringWidth(hint)) / 2;
            int hintY = H / 2 + 80;
            int hintAlpha = Math.min(200, (tick - 260) * 10);
            g.setColor(new Color(150, 170, 200, Math.min(200, hintAlpha)));
            g.drawString(hint, hintX, hintY);
        }
    }

    private void drawCornerBrackets(Graphics g, int W, int H, int alpha) {
        int m = 24;   // margin from edge
        int len = 32; // bracket arm length
        int t = 3;    // thickness

        g.setColor(new Color(C_CYAN.getRed(), C_CYAN.getGreen(), C_CYAN.getBlue(), alpha));
        // Top-left
        g.fillRect(m, m, len, t);
        g.fillRect(m, m, t, len);
        // Top-right
        g.fillRect(W - m - len, m, len, t);
        g.fillRect(W - m - t, m, t, len);
        // Bottom-left
        g.fillRect(m, H - m - t, len, t);
        g.fillRect(m, H - m - len, t, len);
        // Bottom-right
        g.fillRect(W - m - len, H - m - t, len, t);
        g.fillRect(W - m - t, H - m - len, t, len);
    }
}
