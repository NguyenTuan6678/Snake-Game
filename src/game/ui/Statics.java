package game.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.*;
import java.util.Properties;

public class Statics extends JFrame {
    private static final String HIGH_SCORE_FILE = "highscore.txt";
    private static Font pixelFont = null;

    public static Font getPixelFont(float size) {
        if (pixelFont == null) {
            try {
                // Look for PressStart2P font in output/source resources folder
                java.net.URL url = Statics.class.getResource("/resources/PressStart2P.ttf");
                if (url != null) {
                    pixelFont = Font.createFont(Font.TRUETYPE_FONT, url.openStream());
                    GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
                    ge.registerFont(pixelFont);
                } else {
                    System.err.println("PressStart2P font could not be located at /resources/PressStart2P.ttf. Falling back to Monospaced.");
                    pixelFont = new Font("Monospaced", Font.BOLD, 12);
                }
            } catch (Exception e) {
                System.err.println("Failed to load retro font: " + e.getMessage());
                pixelFont = new Font("Monospaced", Font.BOLD, 12);
            }
        }
        return pixelFont.deriveFont(size);
    }

    public Statics() {
        JDialog staticsDialog = new JDialog((Frame) null, "High Scores", true);
        staticsDialog.setSize(440, 480);
        staticsDialog.setResizable(false);
        staticsDialog.setLocationRelativeTo(null);

        // Retro double-line border panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(20, 20));
        mainPanel.setBackground(new Color(15, 15, 25));
        
        // Custom retro compound border: white line inside black frame
        mainPanel.setBorder(new CompoundBorder(
                new LineBorder(Color.BLACK, 4),
                new CompoundBorder(
                        new LineBorder(Color.WHITE, 4),
                        new EmptyBorder(30, 25, 25, 25)
                )
        ));

        // Header Label
        JLabel headerLabel = new JLabel("HIGH SCORES", SwingConstants.CENTER);
        headerLabel.setFont(getPixelFont(20f));
        headerLabel.setForeground(new Color(255, 220, 90)); // Retro Yellow
        mainPanel.add(headerLabel, BorderLayout.NORTH);

        // Scores Panel (Grid Layout)
        JPanel scoresGrid = new JPanel(new GridLayout(6, 2, 8, 16));
        scoresGrid.setBackground(new Color(15, 15, 25));

        // Add scores
        addScoreRow(scoresGrid, "SOLO - EASY", getHighScore("SOLO_EASY"));
        addScoreRow(scoresGrid, "SOLO - MED", getHighScore("SOLO_MEDIUM"));
        addScoreRow(scoresGrid, "SOLO - HARD", getHighScore("SOLO_HARD"));
        addScoreRow(scoresGrid, "BOT - EASY", getHighScore("BOT_EASY"));
        addScoreRow(scoresGrid, "BOT - MED", getHighScore("BOT_MEDIUM"));
        addScoreRow(scoresGrid, "BOT - HARD", getHighScore("BOT_HARD"));

        mainPanel.add(scoresGrid, BorderLayout.CENTER);

        // Pixel-themed Close Button
        PixelButton closeButton = new PixelButton("CLOSE", new Color(90, 110, 130), new Color(110, 130, 150), 12f);
        closeButton.setPreferredSize(new Dimension(150, 45));
        closeButton.addActionListener(e -> staticsDialog.dispose());
        
        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(15, 15, 25));
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        staticsDialog.add(mainPanel);
        staticsDialog.setVisible(true);
    }

    private void addScoreRow(JPanel panel, String title, int score) {
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(getPixelFont(10f));
        titleLabel.setForeground(new Color(150, 160, 180)); // Lavender Grey

        JLabel scoreLabel = new JLabel(String.valueOf(score), SwingConstants.RIGHT);
        scoreLabel.setFont(getPixelFont(12f));
        scoreLabel.setForeground(new Color(250, 204, 21)); // retro gold yellow

        panel.add(titleLabel);
        panel.add(scoreLabel);
    }

    public static int getHighScore(String key) {
        Properties props = new Properties();
        File file = new File(HIGH_SCORE_FILE);
        if (file.exists()) {
            try (InputStream input = new FileInputStream(file)) {
                props.load(input);
                String val = props.getProperty(key);
                if (val != null) {
                    return Integer.parseInt(val);
                }
            } catch (IOException | NumberFormatException e) {
                e.printStackTrace();
            }
        }
        return 0;
    }

    public static void saveHighScore(String key, int score) {
        Properties props = new Properties();
        File file = new File(HIGH_SCORE_FILE);
        if (file.exists()) {
            try (InputStream input = new FileInputStream(file)) {
                props.load(input);
            } catch (IOException e) {
                // ignore
            }
        }
        props.setProperty(key, String.valueOf(score));
        try (OutputStream output = new FileOutputStream(file)) {
            props.store(output, "Snake Game High Scores");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
