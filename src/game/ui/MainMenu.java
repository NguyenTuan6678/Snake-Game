package game.ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.*;

public class MainMenu extends JFrame {

    // ── Global Palette (extracted from user palette strip) ──────────────────────
    // Backgrounds
    private static final Color BG          = new Color(0x0D0D14);
    private static final Color BG_PANEL    = new Color(0x13131E);
    // Accent colours
    private static final Color TEAL        = new Color(0x00C8A0);  // primary border/accent
    private static final Color TEAL_DARK   = new Color(0x009070);
    private static final Color GOLD        = new Color(0xF0B428);  // headings / titles
    private static final Color GOLD_DARK   = new Color(0xC08A18);
    private static final Color ORANGE      = new Color(0xE86020);  // Time Attack / High Scores
    private static final Color ORANGE_DARK = new Color(0xB84010);
    private static final Color RED         = new Color(0xD83030);  // Quit / Back / danger
    private static final Color RED_DARK    = new Color(0xA01818);
    private static final Color BLUE        = new Color(0x3860C0);  // Classic mode / Launch
    private static final Color BLUE_DARK   = new Color(0x2848A0);
    private static final Color LAVENDER    = new Color(0x9080D0);  // Maze mode / Settings
    private static final Color LAV_DARK    = new Color(0x6860A8);
    private static final Color PINK        = new Color(0xE03090);  // Portal mode
    private static final Color PINK_DARK   = new Color(0xA81868);
    private static final Color MINT        = new Color(0x60D098);  // Frenzy mode / Player snake
    private static final Color MINT_DARK   = new Color(0x40A870);
    // Text
    private static final Color TEXT        = new Color(0xE8E4D8);
    private static final Color TEXT_DIM    = new Color(0x8090A8);
    // Border helper
    private static final Color BORDER_OUT  = new Color(0x060608);

    // ── Selected snake / apple colors (persisted between games) ────────────────
    public static Color selectedPlayerColor    = MINT;
    public static Color selectedBotColor       = ORANGE;
    public static Color selectedAppleColor     = RED;
    public static String selectedPlayerColorName = "MINT";
    public static String selectedBotColorName    = "ORANGE";
    public static String selectedAppleColorName  = "RED";

    // ── Constructor ────────────────────────────────────────────────────────────
    public MainMenu() {
        setTitle("Snake Game - Retro Edition");
        setSize(500, 580);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(true);
        setVisible(true);

        showIntro();
    }

    private void showIntro() {
        IntroPanel intro = new IntroPanel(() -> showPanel(createMainMenuPanel()));
        showPanel(intro);
        intro.requestFocusInWindow();
    }

    private void showPanel(JPanel panel) {
        getContentPane().removeAll();
        getContentPane().add(panel);
        revalidate();
        repaint();
    }

    public void returnToMainMenu() {
        boolean isMaximized = (getExtendedState() & JFrame.MAXIMIZED_BOTH) != 0;
        if (!isMaximized) {
            setSize(500, 580);
            setLocationRelativeTo(null);
        }
        showPanel(createMainMenuPanel());
    }

    // ── Shared border helper ───────────────────────────────────────────────────
    private CompoundBorder panelBorder(int padding) {
        return new CompoundBorder(
                new LineBorder(BORDER_OUT, 4),
                new CompoundBorder(
                        new LineBorder(TEAL, 3),
                        new EmptyBorder(padding, padding, padding, padding)));
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MAIN MENU
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createMainMenuPanel() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(BG);
        mainPanel.setBorder(panelBorder(35));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(15, 10, 15, 10);
        gbc.gridx = 0;

        // Title
        JLabel titleLabel = new JLabel("SNAKE GAME", SwingConstants.CENTER);
        titleLabel.setFont(Statics.getPixelFont(30f));
        titleLabel.setForeground(TEAL);
        gbc.gridy = 0; gbc.weighty = 0.1;
        mainPanel.add(titleLabel, gbc);

        // Subtitle
        JLabel subtitle = new JLabel("= RETRO ARCADE =", SwingConstants.CENTER);
        subtitle.setFont(Statics.getPixelFont(11f));
        subtitle.setForeground(GOLD);
        gbc.gridy = 1; gbc.weighty = 0.05;
        mainPanel.add(subtitle, gbc);

        // Buttons
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.Y_AXIS));
        buttonsPanel.setBackground(BG);

        PixelButton startButton   = new PixelButton("START GAME",  TEAL,     TEAL_DARK,   13f);
        PixelButton settingsButton= new PixelButton("SETTINGS",    LAVENDER, LAV_DARK,    13f);
        PixelButton staticsButton = new PixelButton("HIGH SCORES", GOLD,     GOLD_DARK,   13f);
        PixelButton quitButton    = new PixelButton("QUIT GAME",   RED,      RED_DARK,    13f);

        for (PixelButton btn : new PixelButton[]{startButton, settingsButton, staticsButton, quitButton}) {
            btn.setPreferredSize(new Dimension(300, 52));
            btn.setMaximumSize(new Dimension(300, 52));
        }

        startButton.addActionListener(e -> showPanel(createModeSelectorPanel()));
        settingsButton.addActionListener(e -> showPanel(createCustomizationPanel()));
        staticsButton.addActionListener(e -> new Statics());
        quitButton.addActionListener(e -> System.exit(0));

        buttonsPanel.add(startButton);
        buttonsPanel.add(Box.createVerticalStrut(18));
        buttonsPanel.add(settingsButton);
        buttonsPanel.add(Box.createVerticalStrut(18));
        buttonsPanel.add(staticsButton);
        buttonsPanel.add(Box.createVerticalStrut(18));
        buttonsPanel.add(quitButton);

        gbc.gridy = 2; gbc.weighty = 0.3;
        mainPanel.add(buttonsPanel, gbc);
        return mainPanel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  MODE SELECTOR
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createModeSelectorPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(panelBorder(25));

        // Header
        JLabel titleLabel = new JLabel("SELECT GAMEPLAY MODE", SwingConstants.CENTER);
        titleLabel.setFont(Statics.getPixelFont(15f));
        titleLabel.setForeground(GOLD);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel centerWrapper = new JPanel(new BorderLayout(15, 15));
        centerWrapper.setBackground(BG);

        // 3×2 button grid
        JPanel gridPanel = new JPanel(new GridLayout(3, 2, 12, 12));
        gridPanel.setBackground(BG);
        gridPanel.setPreferredSize(new Dimension(430, 140));

        PixelButton classicBtn    = new PixelButton("CLASSIC",     BLUE,     BLUE_DARK,   11f);
        PixelButton frenzyBtn     = new PixelButton("FRENZY",      MINT,     MINT_DARK,   11f);
        PixelButton mazeBtn       = new PixelButton("MAZE",        LAVENDER, LAV_DARK,    11f);
        PixelButton timeAttackBtn = new PixelButton("TIME ATTACK", ORANGE,   ORANGE_DARK, 11f);
        PixelButton portalBtn     = new PixelButton("PORTAL",      PINK,     PINK_DARK,   11f);
        PixelButton backBtn       = new PixelButton("BACK",        RED,      RED_DARK,    11f);

        gridPanel.add(classicBtn); gridPanel.add(frenzyBtn);
        gridPanel.add(mazeBtn);    gridPanel.add(timeAttackBtn);
        gridPanel.add(portalBtn);  gridPanel.add(backBtn);
        centerWrapper.add(gridPanel, BorderLayout.NORTH);

        // Info panel
        JPanel infoPanel = new JPanel(new BorderLayout());
        infoPanel.setBackground(BG_PANEL);
        infoPanel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_OUT, 2),
                new CompoundBorder(
                        new LineBorder(TEAL, 2),
                        new EmptyBorder(12, 15, 12, 15))));

        JTextPane infoTextPane = new JTextPane();
        infoTextPane.setContentType("text/html");
        infoTextPane.setEditable(false);
        infoTextPane.setBackground(BG_PANEL);
        infoTextPane.setFont(Statics.getPixelFont(8f));

        String fn = Statics.getPixelFont(8f).getFamily();
        String base = "font-family:\"" + fn + "\"; font-size:9px; color:#E8E4D8; margin:0; padding:0;";

        String classicInfo = "<html><body style='" + base + "'>"
                + "<p style='color:#3860C0; font-size:11px; margin:0 0 8px 0;'><b>CLASSIC MODE</b></p>"
                + "<p style='margin:4px 0;'>- Eat apples to grow and score points.</p>"
                + "<p style='margin:4px 0;'>- Avoid crashing into walls or yourself.</p>"
                + "<p style='margin:4px 0;'>- Apple: <font color='#60D098'>■ Mint</font> (customizable)</p>"
                + "</body></html>";

        String frenzyInfo = "<html><body style='" + base + "'>"
                + "<p style='color:#60D098; font-size:11px; margin:0 0 8px 0;'><b>FRENZY MODE</b></p>"
                + "<p style='margin:4px 0;'>- <font color='#60D098'>3 apples</font> spawn simultaneously.</p>"
                + "<p style='margin:4px 0;'>- Special Apple Types:</p>"
                + "<p style='margin:4px 0;'>  * <font color='#60D098'>■ Mint</font>: +1 pt, grows snake.</p>"
                + "<p style='margin:4px 0;'>  * <font color='#F0B428'>■ Gold</font>: +3 pts, grows. Expires 5s.</p>"
                + "<p style='margin:4px 0;'>  * <font color='#9080D0'>■ Purple</font>: -1 pt, shrinks snake.</p>"
                + "</body></html>";

        String mazeInfo = "<html><body style='" + base + "'>"
                + "<p style='color:#9080D0; font-size:11px; margin:0 0 8px 0;'><b>MAZE MODE</b></p>"
                + "<p style='margin:4px 0;'>- Symmetrical obstacle walls spawn on the grid.</p>"
                + "<p style='margin:4px 0;'>- Crashing into walls results in instant death.</p>"
                + "<p style='margin:4px 0;'>- Bot paths smartly around walls automatically.</p>"
                + "</body></html>";

        String timeAttackInfo = "<html><body style='" + base + "'>"
                + "<p style='color:#E86020; font-size:11px; margin:0 0 8px 0;'><b>TIME ATTACK MODE</b></p>"
                + "<p style='margin:4px 0;'>- Start with a ticking <font color='#E86020'>30-second clock</font>.</p>"
                + "<p style='margin:4px 0;'>- Eating apples adds or subtracts time:</p>"
                + "<p style='margin:4px 0;'>  * <font color='#60D098'>■ Mint</font>: +5s  * <font color='#F0B428'>■ Gold</font>: +10s</p>"
                + "<p style='margin:4px 0;'>  * <font color='#9080D0'>■ Purple</font>: -5s</p>"
                + "<p style='margin:4px 0;'>- Game over immediately when the timer hits 0.</p>"
                + "</body></html>";

        String portalInfo = "<html><body style='" + base + "'>"
                + "<p style='color:#E03090; font-size:11px; margin:0 0 8px 0;'><b>PORTAL MODE</b></p>"
                + "<p style='margin:4px 0;'>- <font color='#00C8A0'>■ Teal Portal</font> and <font color='#E03090'>■ Pink Portal</font> spawn.</p>"
                + "<p style='margin:4px 0;'>- Entering one portal teleports head to the other.</p>"
                + "<p style='margin:4px 0;'>- Retain current direction. Bot avoids portals.</p>"
                + "</body></html>";

        String defaultInfo = "<html><body style='font-family:\"" + fn + "\"; font-size:9px; color:#8090A8; text-align:center; margin:0; padding:0;'>"
                + "<p style='margin-top:35px;'>HOVER OVER A MODE TO VIEW DETAILS</p>"
                + "</body></html>";

        infoTextPane.setText(defaultInfo);
        infoPanel.add(infoTextPane, BorderLayout.CENTER);
        centerWrapper.add(infoPanel, BorderLayout.CENTER);

        // Actions
        classicBtn.addActionListener(e    -> showPanel(createLaunchSettingsPanel("CLASSIC")));
        frenzyBtn.addActionListener(e     -> showPanel(createLaunchSettingsPanel("FRENZY")));
        mazeBtn.addActionListener(e       -> showPanel(createLaunchSettingsPanel("MAZE")));
        timeAttackBtn.addActionListener(e -> showPanel(createLaunchSettingsPanel("TIME_ATTACK")));
        portalBtn.addActionListener(e     -> showPanel(createLaunchSettingsPanel("PORTAL")));
        backBtn.addActionListener(e       -> showPanel(createMainMenuPanel()));

        attachHoverInfo(classicBtn,    infoTextPane, classicInfo);
        attachHoverInfo(frenzyBtn,     infoTextPane, frenzyInfo);
        attachHoverInfo(mazeBtn,       infoTextPane, mazeInfo);
        attachHoverInfo(timeAttackBtn, infoTextPane, timeAttackInfo);
        attachHoverInfo(portalBtn,     infoTextPane, portalInfo);
        attachHoverInfo(backBtn,       infoTextPane, defaultInfo);

        mainPanel.add(centerWrapper, BorderLayout.CENTER);
        return mainPanel;
    }

    private void attachHoverInfo(JButton button, JTextPane pane, String html) {
        button.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { pane.setText(html); }
        });
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  LAUNCH SETTINGS
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createLaunchSettingsPanel(String gameplayMode) {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(panelBorder(30));

        // Header
        String readableMode = gameplayMode.replace("_", " ");
        JLabel titleLabel = new JLabel(readableMode + " SETTINGS", SwingConstants.CENTER);
        titleLabel.setFont(Statics.getPixelFont(14f));
        titleLabel.setForeground(GOLD);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Input grid
        JPanel inputsPanel = new JPanel(new GridLayout(2, 2, 10, 24));
        inputsPanel.setBackground(BG);
        inputsPanel.setPreferredSize(new Dimension(380, 110));

        JLabel modeLabel = new JLabel("TYPE:", JLabel.LEFT);
        modeLabel.setFont(Statics.getPixelFont(9f));
        modeLabel.setForeground(TEXT);

        JComboBox<String> modeCombo = new JComboBox<>(new String[]{"SOLO MODE", "VS BOT"});
        styleComboBox(modeCombo);

        JLabel diffLabel = new JLabel("DIFFICULTY:", JLabel.LEFT);
        diffLabel.setFont(Statics.getPixelFont(9f));
        diffLabel.setForeground(TEXT);

        JComboBox<String> difficultyCombo = new JComboBox<>(new String[]{"EASY", "MEDIUM", "HARD"});
        styleComboBox(difficultyCombo);
        difficultyCombo.setSelectedIndex(1);

        inputsPanel.add(modeLabel);     inputsPanel.add(modeCombo);
        inputsPanel.add(diffLabel);     inputsPanel.add(difficultyCombo);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BG);
        centerWrapper.add(inputsPanel);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        // Buttons
        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.setBackground(BG);

        PixelButton launchButton = new PixelButton("LAUNCH GAME", TEAL,  TEAL_DARK, 11f);
        launchButton.setPreferredSize(new Dimension(300, 48));
        launchButton.setMaximumSize(new Dimension(300, 48));
        launchButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        launchButton.addActionListener(e -> {
            boolean vsBot = "VS BOT".equals(modeCombo.getSelectedItem());
            String diff = (String) difficultyCombo.getSelectedItem();
            GamePannel gamePanel = new GamePannel(vsBot, diff, gameplayMode,
                    selectedPlayerColor, selectedBotColor, selectedAppleColor);
            showPanel(gamePanel);
            boolean isMaximized = (getExtendedState() & JFrame.MAXIMIZED_BOTH) != 0;
            if (!isMaximized) { this.pack(); this.setLocationRelativeTo(null); }
            gamePanel.requestFocusInWindow();
        });

        PixelButton backButton = new PixelButton("BACK", RED, RED_DARK, 11f);
        backButton.setPreferredSize(new Dimension(300, 48));
        backButton.setMaximumSize(new Dimension(300, 48));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> showPanel(createModeSelectorPanel()));

        southPanel.add(launchButton);
        southPanel.add(Box.createVerticalStrut(12));
        southPanel.add(backButton);
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        return mainPanel;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    //  CUSTOMIZATION PANEL
    // ═══════════════════════════════════════════════════════════════════════════
    private JPanel createCustomizationPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(BG);
        mainPanel.setBorder(panelBorder(30));

        JLabel titleLabel = new JLabel("CUSTOMIZE COLORS", SwingConstants.CENTER);
        titleLabel.setFont(Statics.getPixelFont(14f));
        titleLabel.setForeground(GOLD);
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        JPanel inputsPanel = new JPanel(new GridLayout(3, 2, 10, 18));
        inputsPanel.setBackground(BG);
        inputsPanel.setPreferredSize(new Dimension(380, 160));

        String[] colorsList = {"MINT", "ORANGE", "GOLD", "RED", "BLUE", "LAVENDER", "TEAL", "PINK", "WHITE"};

        JLabel playerColorLabel = new JLabel("SNAKE COLOR:", JLabel.LEFT);
        playerColorLabel.setFont(Statics.getPixelFont(9f));
        playerColorLabel.setForeground(TEXT);

        JComboBox<String> playerColorCombo = new JComboBox<>(colorsList);
        styleComboBox(playerColorCombo);
        playerColorCombo.setSelectedItem(selectedPlayerColorName);

        JLabel botColorLabel = new JLabel("BOT COLOR:", JLabel.LEFT);
        botColorLabel.setFont(Statics.getPixelFont(9f));
        botColorLabel.setForeground(TEXT);

        JComboBox<String> botColorCombo = new JComboBox<>(colorsList);
        styleComboBox(botColorCombo);
        botColorCombo.setSelectedItem(selectedBotColorName);

        JLabel appleColorLabel = new JLabel("APPLE COLOR:", JLabel.LEFT);
        appleColorLabel.setFont(Statics.getPixelFont(9f));
        appleColorLabel.setForeground(TEXT);

        JComboBox<String> appleColorCombo = new JComboBox<>(colorsList);
        styleComboBox(appleColorCombo);
        appleColorCombo.setSelectedItem(selectedAppleColorName);

        inputsPanel.add(playerColorLabel); inputsPanel.add(playerColorCombo);
        inputsPanel.add(botColorLabel);    inputsPanel.add(botColorCombo);
        inputsPanel.add(appleColorLabel);  inputsPanel.add(appleColorCombo);

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BG);
        centerWrapper.add(inputsPanel);
        mainPanel.add(centerWrapper, BorderLayout.CENTER);

        JPanel southPanel = new JPanel();
        southPanel.setLayout(new BoxLayout(southPanel, BoxLayout.Y_AXIS));
        southPanel.setBackground(BG);

        PixelButton saveButton = new PixelButton("SAVE", TEAL, TEAL_DARK, 11f);
        saveButton.setPreferredSize(new Dimension(300, 48));
        saveButton.setMaximumSize(new Dimension(300, 48));
        saveButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        saveButton.addActionListener(e -> {
            selectedPlayerColorName = (String) playerColorCombo.getSelectedItem();
            selectedBotColorName    = (String) botColorCombo.getSelectedItem();
            selectedAppleColorName  = (String) appleColorCombo.getSelectedItem();
            selectedPlayerColor = getColorByName(selectedPlayerColorName);
            selectedBotColor    = getColorByName(selectedBotColorName);
            selectedAppleColor  = getColorByName(selectedAppleColorName);
            showPanel(createMainMenuPanel());
        });

        PixelButton backButton = new PixelButton("BACK TO MAIN MENU", RED, RED_DARK, 11f);
        backButton.setPreferredSize(new Dimension(300, 48));
        backButton.setMaximumSize(new Dimension(300, 48));
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.addActionListener(e -> showPanel(createMainMenuPanel()));

        southPanel.add(saveButton);
        southPanel.add(Box.createVerticalStrut(12));
        southPanel.add(backButton);
        mainPanel.add(southPanel, BorderLayout.SOUTH);
        return mainPanel;
    }

    // ── Color lookup (palette-aligned) ─────────────────────────────────────────
    private Color getColorByName(String name) {
        return switch (name) {
            case "MINT"     -> MINT;
            case "ORANGE"   -> ORANGE;
            case "GOLD"     -> GOLD;
            case "RED"      -> RED;
            case "BLUE"     -> BLUE;
            case "LAVENDER" -> LAVENDER;
            case "TEAL"     -> TEAL;
            case "PINK"     -> PINK;
            case "WHITE"    -> TEXT;
            default         -> TEXT;
        };
    }

    // ── ComboBox styling (palette-aligned) ────────────────────────────────────
    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(Statics.getPixelFont(9f));
        comboBox.setBackground(BG);
        comboBox.setForeground(TEXT);
        comboBox.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TEAL, 1),
                BorderFactory.createEmptyBorder(2, 6, 2, 6)));
        comboBox.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);
                label.setBackground(isSelected ? TEAL_DARK : BG);
                label.setForeground(TEXT);
                label.setBorder(new EmptyBorder(6, 12, 6, 12));
                return label;
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainMenu::new);
    }
}
