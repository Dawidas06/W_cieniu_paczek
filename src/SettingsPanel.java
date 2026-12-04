import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class SettingsPanel extends JPanel {

    private final MainWindow mainWindow;
    private final Rectangle backBtn = new Rectangle(440, 560, 400, 70);
    private Point hoverPoint = new Point(-1, -1);

    public SettingsPanel(MainWindow mainWindow) {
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
                if (backBtn.contains(e.getPoint())) {
                    mainWindow.showScreen(MainWindow.SCREEN_MENU);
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

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 42));
        drawCenteredString(g2, "USTAWIENIA", new Rectangle(0, 60, 1280, 60));

        // Panel informacyjny (do podpięcia w Etapie 4)
        g2.setColor(new Color(30, 41, 59));
        g2.fillRoundRect(240, 160, 800, 340, 20, 20);
        g2.setColor(new Color(100, 116, 139));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(240, 160, 800, 340, 20, 20);

        g2.setColor(new Color(248, 250, 252));
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        drawCenteredString(g2, "Aktywna paleta: Wysoki kontrast (Niebieski / Żółty / Fioletowy)", new Rectangle(240, 210, 800, 50));
        drawCenteredString(g2, "Aktywne kształty: Figury geometryczne (Koło / Trójkąt / Kwadrat)", new Rectangle(240, 280, 800, 50));

        g2.setColor(new Color(148, 163, 184));
        g2.setFont(new Font("SansSerif", Font.PLAIN, 22));
        drawCenteredString(g2, "Tutaj dodam przełączanie zestawów kolorów i symboli", new Rectangle(240, 370, 800, 50));

        // Przycisk powrotu
        boolean hovered = backBtn.contains(hoverPoint);
        g2.setColor(hovered ? new Color(59, 130, 246) : new Color(37, 99, 235));
        g2.fillRoundRect(backBtn.x, backBtn.y, backBtn.width, backBtn.height, 18, 18);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(backBtn.x, backBtn.y, backBtn.width, backBtn.height, 18, 18);
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        drawCenteredString(g2, "POWRÓT DO MENU", backBtn);
    }

    private void drawCenteredString(Graphics2D g2, String text, Rectangle rect) {
        FontMetrics fm = g2.getFontMetrics();
        int x = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int y = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);
    }
}