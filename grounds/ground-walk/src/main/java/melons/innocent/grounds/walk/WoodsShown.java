package melons.innocent.grounds.walk;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Stream;

/**
 * How a land's trees are drawn: every one, or a cell of them at a time as one thing that wears a bake of them, and
 * which ({@link WoodForm}). To have a far wood shown another way, one more is named here with a form of its own.
 */
public enum WoodsShown {

    /** Every tree, however far off, as far as trees are drawn at all. */
    REAL("every tree, everywhere", Optional.empty(), true),
    /** The sheet, however near. */
    BAKED("baked, everywhere", Optional.of(new WoodWorn()), false),
    /** Every tree of a cell that is near, and the sheet of one that is not. */
    NEAR("every tree near by, baked further off", Optional.of(new WoodWorn()), true);

    private final String said;
    private final Optional<WoodForm> form;
    private final boolean near;

    WoodsShown(final String said, final Optional<WoodForm> form, final boolean near) {
        this.said = said;
        this.form = form;
        this.near = near;
    }

    /** What stands in for the trees of a cell; nothing, where they always are themselves. */
    Optional<WoodForm> form() {
        return form;
    }

    /** Whether a cell that is near is its trees. */
    boolean near() {
        return near;
    }

    /** What each is called where one is chosen, in their order. */
    List<String> all() {
        return Stream.of(values()).map(one -> one.said).toList();
    }

    /** What {@code -Dland.growth.woods=} asks: {@code real}, {@code baked} or {@code near}; near, unless it says. In
     * {@code winter} what is drawn here is conifers alone, every one ({@link GrowthDrawn}). */
    WoodsShown asked() {
        final String asked = System.getProperty("land.growth.woods", "near");
        if (asked.equals("winter")) {
            return REAL;
        }
        return Stream.of(values()).filter(one -> one.name().toLowerCase(Locale.ROOT).equals(asked)).findFirst()
                .orElse(NEAR);
    }
}
