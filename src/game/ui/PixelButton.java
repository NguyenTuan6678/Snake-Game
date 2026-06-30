package game.ui;

import javax.swing.*;
import java.awt.*;

public class PixelButton extends JButton {
    private Color normalColor;
    private Color hoverColor;
    private float fontSize;

    public PixelButton(String text, Color bg, Color hoverBg, float fontSize) {
        super(text);
        this.normalColor = bg;
        this.hoverColor = hoverBg;
        this.fontSize = fontSize;
        
        setContentAreaFilled(false);
        setFocusPainted(false);
        setBorderPainted(false);
        setForeground(Color.WHITE);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public PixelButton(String text, Color bg, Color hoverBg) {
        this(text, bg, hoverBg, 12f);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        // Keep rendering sharp for pixel art
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);
        
        boolean pressed = getModel().isPressed();
        boolean rollover = getModel().isRollover();

        // 1. Draw outer black pixel border (4px)
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, getWidth(), getHeight());

        // 2. Draw interior button background
        g2.setColor(pressed ? normalColor.darker() : (rollover ? hoverColor : normalColor));
        g2.fillRect(4, 4, getWidth() - 8, getHeight() - 8);

        // 3. Draw light highlight borders (top and left) for retro 3D depth
        if (!pressed) {
            g2.setColor(new Color(255, 255, 255, 100)); // semi-trans white
            g2.fillRect(4, 4, getWidth() - 8, 4); // top highlight
            g2.fillRect(4, 4, 4, getHeight() - 8); // left highlight
            
            // Draw dark shadow borders (bottom and right)
            g2.setColor(new Color(0, 0, 0, 100)); // semi-trans black
            g2.fillRect(4, getHeight() - 8, getWidth() - 8, 4); // bottom shadow
            g2.fillRect(getWidth() - 8, 4, 4, getHeight() - 8); // right shadow
        }

        // Set pixel font
        g2.setFont(Statics.getPixelFont(fontSize));
        FontMetrics fm = g2.getFontMetrics();
        int textX = (getWidth() - fm.stringWidth(getText())) / 2;
        // Vertically center text
        int textY = (getHeight() - fm.getHeight()) / 2 + fm.getAscent();

        g2.setColor(Color.WHITE);
        g2.drawString(getText(), textX, textY);
    }
}
