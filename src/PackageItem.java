import java.awt.Color;

public class PackageItem {

    public enum PackageColor {
        NIEBIESKI("NIEBIESKI", new Color(37, 99, 235)),
        ZOLTY("ŻÓŁTY", new Color(234, 179, 8)),
        FIOLETOWY("FIOLETOWY", new Color(147, 51, 234));

        public final String label;
        public final Color awtColor;

        PackageColor(String label, Color awtColor) {
            this.label = label;
            this.awtColor = awtColor;
        }
    }

    public enum PackageShape {
        KOLO("KOŁO"),
        TROJKAT("TRÓJKĄT"),
        KWADRAT("KWADRAT");

        public final String label;

        PackageShape(String label) {
            this.label = label;
        }
    }

    public enum SortingRule {
        KOLOR("Kolor paczki"),
        KSZTALT("Kształt paczki"),
        NAPIS("Napis na paczce");

        public final String description;

        SortingRule(String description) {
            this.description = description;
        }
    }

    public enum ErrorType {
        BRAK("Poprawna decyzja"),
        DETEKCJI("Błąd detekcji zmiany reguły (pierwszy sygnał)"),
        PERSEWERACYJNY("Błąd perseweracyjny (uporczywe stosowanie nieaktualnej reguły)"),
        INNY("Błąd eksploracyjny / losowy");

        public final String description;

        ErrorType(String description) {
            this.description = description;
        }
    }

    private final PackageColor color;
    private final PackageShape shape;
    private final String text;
    private final long spawnTimeNanos;

    public PackageItem(PackageColor color, PackageShape shape, String text) {
        this.color = color;
        this.shape = shape;
        this.text = text;
        this.spawnTimeNanos = System.nanoTime();
    }

    public PackageColor getColor() {
        return color;
    }

    public PackageShape getShape() {
        return shape;
    }

    public String getText() {
        return text;
    }

    public long getSpawnTimeNanos() {
        return spawnTimeNanos;
    }
}