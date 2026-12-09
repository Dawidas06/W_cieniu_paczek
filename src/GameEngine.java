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
        public final PackageItem.SortingRule appliedRule;
        public final PackageItem item;
        public final int chosenTrack;
        public final boolean correct;
        public final PackageItem.ErrorType errorType;
        public final long reactionTimeMs;

        public TrialResult(int trialNumber, PackageItem.SortingRule activeRule,
                           PackageItem.SortingRule appliedRule, PackageItem item,
                           int chosenTrack, boolean correct, PackageItem.ErrorType errorType,
                           long reactionTimeMs) {
            this.trialNumber = trialNumber;
            this.activeRule = activeRule;
            this.appliedRule = appliedRule;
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
    private PackageItem.SortingRule lastFailedRule;
    private PackageItem currentPackage;

    private int currentStreak = 0;
    private int errorsInCurrentCycle = 0;

    private int totalCorrect = 0;
    private int totalErrors = 0;
    private int perseverativeErrors = 0;
    private int nonPerseverativeErrors = 0;
    private int ruleSwitches = 0;

    public void startNewSession(Difficulty difficulty) {
        this.difficulty = difficulty;
        this.history.clear();
        this.currentStreak = 0;
        this.errorsInCurrentCycle = 0;
        this.totalCorrect = 0;
        this.totalErrors = 0;
        this.perseverativeErrors = 0;
        this.nonPerseverativeErrors = 0;
        this.ruleSwitches = 0;
        this.previousRule = null;
        this.lastFailedRule = null;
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
        List<Integer> trackIndices = new ArrayList<>(Arrays.asList(0, 1, 2));
        int colorTrack;
        int shapeTrack;
        int textTrack;

        // Każda z 3 cech paczki musi wskazywać inny tor
        do {
            Collections.shuffle(trackIndices, random);
            colorTrack = trackIndices.get(0);
            shapeTrack = trackIndices.get(1);
            textTrack = trackIndices.get(2);
        } while (colorTrack == shapeTrack || colorTrack == textTrack || shapeTrack == textTrack);

        PackageItem.PackageColor chosenColor = PackageItem.PackageColor.values()[colorTrack];
        PackageItem.PackageShape chosenShape = PackageItem.PackageShape.values()[shapeTrack];
        PackageItem.PackageColor textSourceColor = PackageItem.PackageColor.values()[textTrack];

        currentPackage = new PackageItem(chosenColor, chosenShape, textSourceColor.label);
    }

    public TrialResult evaluateChoice(int trackIndex) {
        long reactionMs = (System.nanoTime() - currentPackage.getSpawnTimeNanos()) / 1_000_000L;

        int expectedTrack = getExpectedTrackForRule(currentPackage, currentRule);
        PackageItem.SortingRule appliedRule = detectAppliedRule(currentPackage, trackIndex);
        boolean isCorrect = (trackIndex == expectedTrack);
        PackageItem.ErrorType errorType;

        if (isCorrect) {
            totalCorrect++;
            currentStreak++;
            lastFailedRule = null;
            errorType = PackageItem.ErrorType.BRAK;
        } else {
            totalErrors++;
            errorsInCurrentCycle++;
            currentStreak = 0;

            if (errorsInCurrentCycle == 1 && previousRule != null && appliedRule == previousRule) {
                // Pierwszy błąd po cichej zmianie reguły — naturalny sygnał detekcji zmiany
                errorType = PackageItem.ErrorType.DETEKCJI;
                nonPerseverativeErrors++;
            } else if ((previousRule != null && appliedRule == previousRule)
                    || (lastFailedRule != null && appliedRule == lastFailedRule)) {
                // Uporczywe stosowanie nieaktualnej reguły lub powtarzanie ostatnio odrzuconej reguły
                errorType = PackageItem.ErrorType.PERSEWERACYJNY;
                perseverativeErrors++;
            } else {
                errorType = PackageItem.ErrorType.INNY;
                nonPerseverativeErrors++;
            }

            lastFailedRule = appliedRule;
        }

        TrialResult result = new TrialResult(
                history.size() + 1,
                currentRule,
                appliedRule,
                currentPackage,
                trackIndex,
                isCorrect,
                errorType,
                reactionMs
        );
        history.add(result);

        if (currentStreak >= difficulty.streakToSwitchRule) {
            previousRule = currentRule;
            currentRule = pickRandomRule(currentRule);
            currentStreak = 0;
            errorsInCurrentCycle = 0;
            lastFailedRule = null;
            ruleSwitches++;
        }

        return result;
    }

    private PackageItem.SortingRule detectAppliedRule(PackageItem item, int trackIndex) {
        for (PackageItem.SortingRule rule : PackageItem.SortingRule.values()) {
            if (getExpectedTrackForRule(item, rule) == trackIndex) {
                return rule;
            }
        }
        return PackageItem.SortingRule.KOLOR;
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

    public int getNonPerseverativeErrors() {
        return nonPerseverativeErrors;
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