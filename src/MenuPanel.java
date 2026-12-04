import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class MenuPanel extends JPanel {

    private final MainWindow mainWindow;

    private final Rectangle startBtn = new Rectangle(440, 290, 400, 75);
    private final Rectangle settingsBtn = new Rectangle(440, 390, 400, 75);
    private final Rectangle exitBtn = new Rectangle(440, 490, 400, 75);

    private final Rectangle diffEasyBtn = new Rectangle(385, 195, 155, 55);
    private final Rectangle diffMedBtn = new Rectangle(562, 195, 155, 55);
    private final Rectangle diffHardBtn = new Rectangle(740, 195, 155, 55);

    private Point hoverPoint = new Point(-1, -1);

    public MenuPanel(MainWindow mainWindow) {
        this.mainWindow = mainWindow;
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(18, 24, 38));

        MouseAdapter mouseHandler = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverPoint = e.getPoint();
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                Point p = e.getPoint();
                if (diffEasyBtn.contains(p)) {
                    mainWindow.setSelectedDifficulty(GameEngine.Difficulty.LATWY);
                    repaint();
                } else if (diffMedBtn.contains(p)) {
                    mainWindow.setSelectedDifficulty(GameEngine.Difficulty.SREDNI);
                    repaint();
                } else if (diffHardBtn.contains(p)) {
                    mainWindow.setSelectedDifficulty(GameEngine.Difficulty.TRUDNY);
                    repaint();
                } else if (startBtn.contains(p)) {
                    mainWindow.startGame();
                } else if (settingsBtn.contains(p)) {
                    mainWindow.showScreen(MainWindow.SCREEN_SETTINGS);
                } else if (exitBtn.contains(p)) {
                    System.exit(0);
                }
            }
        };

        addMouseListener(mouseHandler);
        addMouseMotionListener(mouseHandler);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        // Tytuł
        g2.setColor(new Color(248, 250, 252));
        g2.setFont(new Font("SansSerif", Font.BOLD, 52));
        drawCenteredString(g2, "W CIENIU PACZEK", new Rectangle(0, 50, 1280, 70));

        g2.setColor(new Color(148, 163, 184));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 22));
        drawCenteredString(g2, "Sortuj paczki według ukrytej reguły (Kolor / Kształt / Napis)", new Rectangle(0, 120, 1280, 35));

        // Wybór poziomu trudności
        drawDifficultyButton(g2, diffEasyBtn, "ŁATWY", GameEngine.Difficulty.LATWY);
        drawDifficultyButton(g2, diffMedBtn, "ŚREDNI", GameEngine.Difficulty.SREDNI);
        drawDifficultyButton(g2, diffHardBtn, "TRUDNY", GameEngine.Difficulty.TRUDNY);

        // Główne przyciski graficzne
        drawActionButton(g2, startBtn, "ROZPOCZNIJ GRĘ", new Color(37, 99, 235), new Color(59, 130, 246));
        drawActionButton(g2, settingsBtn, "USTAWIENIA", new Color(51, 65, 85), new Color(71, 85, 105));
        drawActionButton(g2, exitBtn, "WYJDŹ Z GRY", new Color(71, 45, 65), new Color(100, 60, 90));

        // Krótka legenda na dole
        g2.setColor(new Color(203, 213, 225));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 20));
        drawCenteredString(g2, "Sterowanie w grze: Klawisze [1] [2] [3], strzałki lub kliknięcie myszą w tor", new Rectangle(0, 625, 1280, 40));
    }

    private void drawDifficultyButton(Graphics2D g2, Rectangle rect, String text, GameEngine.Difficulty diff) {
        boolean selected = mainWindow.getSelectedDifficulty() == diff;
        g2.setColor(selected ? new Color(234, 179, 8) : new Color(30, 41, 59));
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 14, 14);

        g2.setStroke(new BasicStroke(2.5f));
        g2.setColor(selected ? Color.WHITE : new Color(100, 116, 139));
        g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 14, 14);

        g2.setColor(selected ? new Color(15, 23, 42) : Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 20));
        drawCenteredString(g2, text, rect);
    }

    private void drawActionButton(Graphics2D g2, Rectangle rect, String text, Color baseColor, Color hoverColor) {
        boolean hovered = rect.contains(hoverPoint);
        g2.setColor(hovered ? hoverColor : baseColor);
        g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 18, 18);

        g2.setStroke(new BasicStroke(2.5f));
        g2.setColor(new Color(226, 232, 240));
        g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 18, 18);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        drawCenteredString(g2, text, rect);
    }

    private void drawCenteredString(Graphics2D g2, String text, Rectangle rect) {
        FontMetrics fm = g2.getFontMetrics();
        int x = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int y = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);
    }
}