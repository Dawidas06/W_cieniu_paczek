import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GameEngine {

    public enum Difficulty {
        LATWY("Łatwy", 25, 7),
        SREDNI("Średni", 35, 5),
        TRUDNY("Trudny", 45, 4);

        public final String label;
        public final int totalPackages;
        public final int streakToSwitchRule;

        Difficulty(String label, int totalPackages, int streakToSwitchRule) {
            this.label = label;
            this.totalPackages = totalPackages;
            this.streakToSwitchRule = streakToSwitchRule;
        }
    }

    public static class TrialResult {
        public final int trialNumber;
        public final PackageItem.SortingRule activeRule;
        public final PackageItem item;
        public final int chosenTrack;
        public final boolean correct;
        public final PackageItem.ErrorType errorType;
        public final long reactionTimeMs;

        public TrialResult(int trialNumber, PackageItem.SortingRule activeRule, PackageItem item,
                           int chosenTrack, boolean correct, PackageItem.ErrorType errorType,
                           long reactionTimeMs) {
            this.trialNumber = trialNumber;
            this.activeRule = activeRule;
            this.item = item;
            this.chosenTrack = chosenTrack;
            this.correct = correct;
            this.errorType = errorType;
            this.reactionTimeMs = reactionTimeMs;
        }
    }

    private final Random random = new Random();
    private final List<TrialResult> history = new ArrayList<>();

    private Difficulty difficulty = Difficulty.SREDNI;
    private PackageItem.SortingRule currentRule;
    private PackageItem.SortingRule previousRule;
    private PackageItem currentPackage;

    private int currentStreak = 0;
    private int totalCorrect = 0;
    private int totalErrors = 0;
    private int perseverativeErrors = 0;
    private int ruleSwitches = 0;

    public void startNewSession(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.history.clear();
        this.currentStreak = 0;
        this.totalCorrect = 0;
        this.totalErrors = 0;
        this.perseverativeErrors = 0;
        this.ruleSwitches = 0;
        this.previousRule = null;
        this.currentRule = pickRandomRule(null);
        spawnNextPackage();
    }

    private PackageItem.SortingRule pickRandomRule(PackageItem.SortingRule exclude) {
        PackageItem.SortingRule[] rules = PackageItem.SortingRule.values();
        PackageItem.SortingRule chosen;
        do {
            chosen = rules[random.nextInt(rules.length)];
        } while (chosen == exclude);
        return chosen;
    }

    public void spawnNextPackage() {
        // Losujemy permutację torów {0, 1, 2}, aby każda z 3 cech paczki
        // (Kolor, Kształt, Napis) wskazywała dokładnie jeden, unikalny tor.
        List<Integer> trackIndices = new ArrayList<>(Arrays.asList(0, 1, 2));
        Collections.shuffle(trackIndices, random);

        PackageItem.PackageColor chosenColor = PackageItem.PackageColor.values()[trackIndices.get(0)];
        PackageItem.PackageShape chosenShape = PackageItem.PackageShape.values()[trackIndices.get(1)];
        PackageItem.PackageColor textSourceColor = PackageItem.PackageColor.values()[trackIndices.get(2)];

        currentPackage = new PackageItem(chosenColor, chosenShape, textSourceColor.label);
    }

    /**
     * Ocenia wybór toru (0 = lewy, 1 = środkowy, 2 = prawy).
     * Wzorce torów:
     * Tor 0: NIEBIESKI / KOŁO    / "NIEBIESKI"
     * Tor 1: ŻÓŁTY     / TRÓJKĄT / "ŻÓŁTY"
     * Tor 2: FIOLETOWY / KWADRAT / "FIOLETOWY"
     */
    public TrialResult evaluateChoice(int trackIndex) {
        long reactionMs = (System.nanoTime() - currentPackage.getSpawnTimeNanos()) / 1_000_000L;

        int expectedTrack = getExpectedTrackForRule(currentPackage, currentRule);
        boolean isCorrect = (trackIndex == expectedTrack);
        PackageItem.ErrorType errorType = PackageItem.ErrorType.BRAK;

        if (isCorrect) {
            totalCorrect++;
            currentStreak++;
        } else {
            totalErrors++;
            currentStreak = 0;

            if (previousRule != null && trackIndex == getExpectedTrackForRule(currentPackage, previousRule)) {
                errorType = PackageItem.ErrorType.PERSEWERACYJNY;
                perseverativeErrors++;
            } else {
                errorType = PackageItem.ErrorType.INNY;
            }
        }

        TrialResult result = new TrialResult(
                history.size() + 1,
                currentRule,
                currentPackage,
                trackIndex,
                isCorrect,
                errorType,
                reactionMs
        );
        history.add(result);

        // Dynamiczna zmiana ukrytej reguły po uzyskaniu wymaganej serii poprawnych odpowiedzi
        if (currentStreak >= difficulty.streakToSwitchRule) {
            previousRule = currentRule;
            currentRule = pickRandomRule(currentRule);
            currentStreak = 0;
            ruleSwitches++;
        }

        return result;
    }

    private int getExpectedTrackForRule(PackageItem item, PackageItem.SortingRule rule) {
        switch (rule) {
            case KOLOR:
                return item.getColor().ordinal();
            case KSZTALT:
                return item.getShape().ordinal();
            case NAPIS:
                for (PackageItem.PackageColor c : PackageItem.PackageColor.values()) {
                    if (c.label.equals(item.getText())) {
                        return c.ordinal();
                    }
                }
                return 0;
            default:
                return 0;
        }
    }

    public boolean isSessionFinished() {
        return history.size() >= difficulty.totalPackages;
    }

    public PackageItem getCurrentPackage() {
        return currentPackage;
    }

    public int getCompletedCount() {
        return history.size();
    }

    public int getTotalPackages() {
        return difficulty.totalPackages;
    }

    public int getTotalCorrect() {
        return totalCorrect;
    }

    public int getTotalErrors() {
        return totalErrors;
    }

    public int getPerseverativeErrors() {
        return perseverativeErrors;
    }

    public int getRuleSwitches() {
        return ruleSwitches;
    }

    public long getAverageReactionTimeMs() {
        if (history.isEmpty()) return 0;
        long sum = 0;
        for (TrialResult r : history) {
            sum += r.reactionTimeMs;
        }
        return sum / history.size();
    }

    public List<TrialResult> getHistory() {
        return history;
    }
}