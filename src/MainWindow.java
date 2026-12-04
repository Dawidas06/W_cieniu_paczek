import javax.swing.*;
import java.awt.*;

public class MainWindow extends JFrame {

    public static final String SCREEN_MENU = "MENU";
    public static final String SCREEN_SETTINGS = "SETTINGS";
    public static final String SCREEN_GAME = "GAME";

    private final CardLayout cardLayout;
    private final JPanel rootContainer;
    private final GameEngine gameEngine;
    private final MenuPanel menuPanel;
    private final SettingsPanel settingsPanel;
    private final GamePanel gamePanel;

    private GameEngine.Difficulty selectedDifficulty = GameEngine.Difficulty.SREDNI;

    public MainWindow() {
        super("W cieniu paczek — Trening Funkcji Wykonawczych");
        this.gameEngine = new GameEngine();

        this.cardLayout = new CardLayout();
        this.rootContainer = new JPanel(cardLayout);
        this.rootContainer.setPreferredSize(new Dimension(1280, 720));

        this.menuPanel = new MenuPanel(this);
        this.settingsPanel = new SettingsPanel(this);
        this.gamePanel = new GamePanel(this, gameEngine);

        rootContainer.add(menuPanel, SCREEN_MENU);
        rootContainer.add(settingsPanel, SCREEN_SETTINGS);
        rootContainer.add(gamePanel, SCREEN_GAME);

        setContentPane(rootContainer);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(null);

        showScreen(SCREEN_MENU);
    }

    public void showScreen(String screenName) {
        cardLayout.show(rootContainer, screenName);
        if (SCREEN_GAME.equals(screenName)) {
            SwingUtilities.invokeLater(gamePanel::requestFocusInWindow);
        }
    }

    public void startGame() {
        gameEngine.startNewSession(selectedDifficulty);
        gamePanel.resetViewState();
        showScreen(SCREEN_GAME);
    }

    public GameEngine.Difficulty getSelectedDifficulty() {
        return selectedDifficulty;
    }

    public void setSelectedDifficulty(GameEngine.Difficulty difficulty) {
        this.selectedDifficulty = difficulty;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            MainWindow window = new MainWindow();
            window.setVisible(true);
        });
    }
}