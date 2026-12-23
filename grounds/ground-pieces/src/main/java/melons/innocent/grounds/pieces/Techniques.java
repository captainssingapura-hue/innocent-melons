package melons.innocent.grounds.pieces;

import melons.innocent.grounds.walk.Reach;
import melons.innocent.grounds.walk.WoodsShown;
import melons.innocent.houses.walk.Shown;

import java.util.List;
import java.util.Locale;

/**
 * Every technique a piece may be shown by, in the order they are offered. The first is the piece as it is, which every
 * other is held to. To try another, add it to the list: whatever shows them asks this list and nothing more.
 */
public record Techniques() {

    /** Further off than anything is looked at from, in metres. */
    private static final double EVERYWHERE = 60_000;

    /** All of them. */
    public List<Technique> all() {
        return List.of(
                // every tree and tile where it stands, however far off, and every tree's shadow
                new Dialled("real", "As it is", WoodsShown.REAL, Shown.REAL, new Reach(EVERYWHERE)),
                // each cell of trees one draped sheet, each roof's field one flat one, however near; and all else as it
                // is, so that what is wrong with it is the bakes' own
                new Dialled("baked", "Baked: taken from above, on a draped sheet", WoodsShown.BAKED, Shown.BAKED,
                        new Reach(EVERYWHERE)),
                new Dialled("map", "As a map draws it: real near by, baked further off", WoodsShown.NEAR, Shown.NEAR,
                        new Reach()));
    }

    /** The one called {@code name}. */
    public Technique named(final String name) {
        return all().stream().filter(one -> one.name().equals(name.trim().toLowerCase(Locale.ROOT))).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("no technique is called " + name + ", but only " + all()
                        .stream().map(Technique::name).toList()));
    }
}
