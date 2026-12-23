package melons.innocent.grounds.walk;

import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/** How a land's trees are drawn: every one, or a cell of them at a time as one sheet that wears a bake of them. */
public enum WoodsShown {

    /** Every tree, however far off, as far as trees are drawn at all. */
    REAL("every tree, everywhere"),
    /** The sheet, however near. */
    BAKED("baked, everywhere"),
    /** Every tree of a cell that is near, and the sheet of one that is not. */
    NEAR("every tree near by, baked further off");

    private final String said;

    WoodsShown(final String said) {
        this.said = said;
    }

    /** What each is called where one is chosen, in their order. */
    List<String> all() {
        return Stream.of(values()).map(one -> one.said).toList();
    }

    /** What {@code -Dland.growth.woods=} asks: {@code real}, {@code baked} or {@code near}; near, unless it says. */
    WoodsShown asked() {
        final String asked = System.getProperty("land.growth.woods", "near");
        return Stream.of(values()).filter(one -> one.name().toLowerCase(Locale.ROOT).equals(asked)).findFirst()
                .orElse(NEAR);
    }
}
