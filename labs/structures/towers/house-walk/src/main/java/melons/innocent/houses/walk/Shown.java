package melons.innocent.houses.walk;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** How the field of a tiled roof is drawn: by its tiles, every one, or by a flat sheet that wears a bake of them. */
public enum Shown {

    /** Its tiles, however far off it is. */
    REAL("every tile, everywhere"),
    /** The sheet, however near. */
    BAKED("baked, everywhere"),
    /** Its tiles on a roof that is near, and the sheet on one that is not. */
    NEAR("every tile near by, baked further off");

    private final String said;

    Shown(final String said) {
        this.said = said;
    }

    /** What each is called where one is chosen, in their order. */
    List<String> all() {
        return Stream.of(values()).map(one -> one.said).toList();
    }

    /** What {@code -Dhouses.tiles=} asks: {@code real}, {@code baked} or {@code near}; near, unless it says. */
    public Shown asked() {
        final String asked = System.getProperty("houses.tiles", "near");
        return Stream.of(values()).filter(one -> one.name().toLowerCase(Locale.ROOT).equals(asked)).findFirst()
                .orElse(NEAR);
    }
}
