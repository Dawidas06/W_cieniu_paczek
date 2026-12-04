import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanel extends JPanel {

    private final MainWindow mainWindow;
    private final GameEngine engine;

    // Przycisk powrotu do menu rysowany bezpośrednio w polu gry (bez paska menu)
    private final Rectangle menuButtonRect = new Rectangle(30, 25, 190, 55);

    // 3 tory sortownicze na dole ekranu
    private final Rectangle[] trackRects = new Rectangle[]{
            new Rectangle(120, 440, 310, 230),
            new Rectangle(485, 440, 310, 230),
            new Rectangle(850, 440, 310, 230)
    };

    private final Rectangle finishBackBtn = new Rectangle(440, 560, 400, 75);

    private boolean showingFeedback = false;
    private boolean lastAnswerCorrect = false;
    private int hoveredTrack = -1;
    private Point hoverPoint = new Point(-1, -1);

    public GamePanel(MainWindow mainWindow, GameEngine engine) {
        this.mainWindow = mainWindow;
        this.engine = engine;
        setPreferredSize(new Dimension(1280, 720));
        setBackground(new Color(15, 23, 42));

        setupKeyBindings();
        setupMouseControls();
    }

    public void resetViewState() {
        showingFeedback = false;
        hoveredTrack = -1;
        repaint();
    }

    private void setupKeyBindings() {
        InputMap im = getInputMap(WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getActionMap();

        im.put(KeyStroke.getKeyStroke("1"), "track0");
        im.put(KeyStroke.getKeyStroke("LEFT"), "track0");
        im.put(KeyStroke.getKeyStroke("2"), "track1");
        im.put(KeyStroke.getKeyStroke("DOWN"), "track1");
        im.put(KeyStroke.getKeyStroke("3"), "track2");
        im.put(KeyStroke.getKeyStroke("RIGHT"), "track2");
        im.put(KeyStroke.getKeyStroke("ESCAPE"), "goMenu");

        am.put("track0", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTrackSelection(0);
            }
        });
        am.put("track1", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTrackSelection(1);
            }
        });
        am.put("track2", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                handleTrackSelection(2);
            }
        });
        am.put("goMenu", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mainWindow.showScreen(MainWindow.SCREEN_MENU);
            }
        });
    }

    private void setupMouseControls() {
        MouseAdapter adapter = new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                hoverPoint = e.getPoint();
                hoveredTrack = -1;
                for (int i = 0; i < trackRects.length; i++) {
                    if (trackRects[i].contains(hoverPoint)) {
                        hoveredTrack = i;
                        break;
                    }
                }
                repaint();
            }

            @Override
            public void mouseClicked(MouseEvent e) {
                Point p = e.getPoint();

                if (menuButtonRect.contains(p)) {
                    mainWindow.showScreen(MainWindow.SCREEN_MENU);
                    return;
                }

                if (engine.isSessionFinished()) {
                    if (finishBackBtn.contains(p)) {
                        mainWindow.showScreen(MainWindow.SCREEN_MENU);
                    }
                    return;
                }

                for (int i = 0; i < trackRects.length; i++) {
                    if (trackRects[i].contains(p)) {
                        handleTrackSelection(i);
                        break;
                    }
                }
            }
        };

        addMouseListener(adapter);
        addMouseMotionListener(adapter);
    }

    private void handleTrackSelection(int trackIndex) {
        if (showingFeedback || engine.isSessionFinished()) {
            return;
        }

        GameEngine.TrialResult result = engine.evaluateChoice(trackIndex);
        lastAnswerCorrect = result.correct;
        showingFeedback = true;
        repaint();

        // Krótka pauza 450 ms na wyświetlenie feedbacku przed kolejną paczką
        Timer feedbackTimer = new Timer(450, e -> {
            showingFeedback = false;
            if (!engine.isSessionFinished()) {
                engine.spawnNextPackage();
            }
            repaint();
        });
        feedbackTimer.setRepeats(false);
        feedbackTimer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        drawTopHud(g2);

        if (engine.isSessionFinished()) {
            drawSummaryScreen(g2);
        } else {
            drawConveyorAndPackage(g2);
            drawSortingTracks(g2);
            if (showingFeedback) {
                drawFeedbackBanner(g2);
            }
        }
    }

    private void drawTopHud(Graphics2D g2) {
        // Przycisk MENU w rogu pola graficznego
        boolean hovered = menuButtonRect.contains(hoverPoint);
        g2.setColor(hovered ? new Color(71, 85, 105) : new Color(30, 41, 59));
        g2.fillRoundRect(menuButtonRect.x, menuButtonRect.y, menuButtonRect.width, menuButtonRect.height, 14, 14);
        g2.setColor(new Color(203, 213, 225));
        g2.setStroke(new BasicStroke(2f));
        g2.drawRoundRect(menuButtonRect.x, menuButtonRect.y, menuButtonRect.width, menuButtonRect.height, 14, 14);

        g2.setFont(new Font("SansSerif", Font.BOLD, 22));
        drawCenteredString(g2, "← MENU", menuButtonRect);

        // Licznik postępu po prawej stronie
        g2.setColor(new Color(248, 250, 252));
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        String progressText = String.format("Paczka: %d / %d",
                Math.min(engine.getCompletedCount() + 1, engine.getTotalPackages()),
                engine.getTotalPackages());
        g2.drawString(progressText, 1030, 62);
    }

    private void drawConveyorAndPackage(Graphics2D g2) {
        // Tło strefy podajnika
        g2.setColor(new Color(30, 41, 59));
        g2.fillRoundRect(430, 95, 420, 270, 24, 24);
        g2.setColor(new Color(71, 85, 105));
        g2.setStroke(new BasicStroke(3f));
        g2.drawRoundRect(430, 95, 420, 270, 24, 24);

        PackageItem pkg = engine.getCurrentPackage();
        if (pkg == null) return;

        int centerX = 640;
        int centerY = 230;
        int size = 185;

        g2.setColor(pkg.getColor().awtColor);
        switch (pkg.getShape()) {
            case KOLO:
                g2.fillOval(centerX - size / 2, centerY - size / 2, size, size);
                g2.setColor(Color.WHITE);
                g2.drawOval(centerX - size / 2, centerY - size / 2, size, size);
                break;
            case KWADRAT:
                g2.fillRoundRect(centerX - size / 2, centerY - size / 2, size, size, 20, 20);
                g2.setColor(Color.WHITE);
                g2.drawRoundRect(centerX - size / 2, centerY - size / 2, size, size, 20, 20);
                break;
            case TROJKAT:
                int[] xPoints = {centerX, centerX - size / 2 - 10, centerX + size / 2 + 10};
                int[] yPoints = {centerY - size / 2 - 5, centerY + size / 2, centerY + size / 2};
                g2.fillPolygon(xPoints, yPoints, 3);
                g2.setColor(Color.WHITE);
                g2.drawPolygon(xPoints, yPoints, 3);
                break;
        }

        // Napis na paczce z kontrastową podkładką dla pełnej czytelności
        g2.setColor(new Color(15, 23, 42, 220));
        g2.fillRoundRect(centerX - 115, centerY - 12, 230, 48, 12, 12);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 28));
        drawCenteredString(g2, pkg.getText(), new Rectangle(centerX - 115, centerY - 12, 230, 48));
    }

    private void drawSortingTracks(Graphics2D g2) {
        PackageItem.PackageColor[] refColors = PackageItem.PackageColor.values();
        PackageItem.PackageShape[] refShapes = PackageItem.PackageShape.values();

        for (int i = 0; i < 3; i++) {
            Rectangle rect = trackRects[i];
            boolean isHovered = (hoveredTrack == i && !showingFeedback);

            g2.setColor(isHovered ? new Color(51, 65, 85) : new Color(30, 41, 59));
            g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 20, 20);

            g2.setStroke(new BasicStroke(isHovered ? 4f : 2.5f));
            g2.setColor(isHovered ? Color.WHITE : new Color(100, 116, 139));
            g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 20, 20);

            // Numer klawisza toru
            g2.setColor(new Color(203, 213, 225));
            g2.setFont(new Font("SansSerif", Font.BOLD, 22));
            drawCenteredString(g2, "TOR [" + (i + 1) + "]", new Rectangle(rect.x, rect.y + 12, rect.width, 32));

            // Wzorzec kształtu i koloru toru
            int iconCenterX = rect.x + rect.width / 2;
            int iconCenterY = rect.y + 110;
            int iconSize = 80;

            g2.setColor(refColors[i].awtColor);
            if (refShapes[i] == PackageItem.PackageShape.KOLO) {
                g2.fillOval(iconCenterX - iconSize / 2, iconCenterY - iconSize / 2, iconSize, iconSize);
            } else if (refShapes[i] == PackageItem.PackageShape.KWADRAT) {
                g2.fillRoundRect(iconCenterX - iconSize / 2, iconCenterY - iconSize / 2, iconSize, iconSize, 12, 12);
            } else {
                int[] xp = {iconCenterX, iconCenterX - iconSize / 2, iconCenterX + iconSize / 2};
                int[] yp = {iconCenterY - iconSize / 2, iconCenterY + iconSize / 2, iconCenterY + iconSize / 2};
                g2.fillPolygon(xp, yp, 3);
            }

            // Etykieta tekstowa toru
            g2.setColor(Color.WHITE);
            g2.setFont(new Font("SansSerif", Font.BOLD, 26));
            drawCenteredString(g2, refColors[i].label, new Rectangle(rect.x, rect.y + 170, rect.width, 40));
        }
    }

    private void drawFeedbackBanner(Graphics2D g2) {
        Rectangle banner = new Rectangle(420, 195, 440, 85);
        g2.setColor(lastAnswerCorrect ? new Color(14, 116, 144) : new Color(180, 83, 9));
        g2.fillRoundRect(banner.x, banner.y, banner.width, banner.height, 20, 20);

        g2.setStroke(new BasicStroke(4f));
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(banner.x, banner.y, banner.width, banner.height, 20, 20);

        g2.setFont(new Font("SansSerif", Font.BOLD, 34));
        String msg = lastAnswerCorrect ? "✓ AKCEPTACJA" : "✗ ODRZUCENIE";
        drawCenteredString(g2, msg, banner);
    }

    private void drawSummaryScreen(Graphics2D g2) {
        g2.setColor(new Color(30, 41, 59));
        g2.fillRoundRect(290, 120, 700, 400, 24, 24);
        g2.setColor(new Color(148, 163, 184));
        g2.setStroke(new BasicStroke(2.5f));
        g2.drawRoundRect(290, 120, 700, 400, 24, 24);

        g2.setColor(Color.WHITE);
        g2.setFont(new Font("SansSerif", Font.BOLD, 38));
        drawCenteredString(g2, "KONIEC ZMIANY SORTOWNICZEJ", new Rectangle(290, 145, 700, 55));

        g2.setFont(new Font("SansSerif", Font.PLAIN, 26));
        g2.setColor(new Color(226, 232, 240));
        int leftX = 350;
        g2.drawString("Poprawne decyzje: " + engine.getTotalCorrect() + " / " + engine.getTotalPackages(), leftX, 245);
        g2.drawString("Średni czas reakcji: " + engine.getAverageReactionTimeMs() + " ms", leftX, 295);
        g2.drawString("Zmiany ukrytej reguły: " + engine.getRuleSwitches(), leftX, 345);
        g2.drawString("Błędy perseweracyjne: " + engine.getPerseverativeErrors() + " (wszystkie błędy: " + engine.getTotalErrors() + ")", leftX, 395);

        boolean hovered = finishBackBtn.contains(hoverPoint);
        g2.setColor(hovered ? new Color(59, 130, 246) : new Color(37, 99, 235));
        g2.fillRoundRect(finishBackBtn.x, finishBackBtn.y, finishBackBtn.width, finishBackBtn.height, 18, 18);
        g2.setColor(Color.WHITE);
        g2.drawRoundRect(finishBackBtn.x, finishBackBtn.y, finishBackBtn.width, finishBackBtn.height, 18, 18);
        g2.setFont(new Font("SansSerif", Font.BOLD, 26));
        drawCenteredString(g2, "WRÓĆ DO MENU GŁÓWNEGO", finishBackBtn);
    }

    private void drawCenteredString(Graphics2D g2, String text, Rectangle rect) {
        FontMetrics fm = g2.getFontMetrics();
        int x = rect.x + (rect.width - fm.stringWidth(text)) / 2;
        int y = rect.y + ((rect.height - fm.getHeight()) / 2) + fm.getAscent();
        g2.drawString(text, x, y);
    }
}