package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.climate.YearSoFar;
import melons.innocent.grounds.core.Grown;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.InLeaf;
import melons.innocent.plants.mocks.Look;

import java.util.Optional;
import java.util.function.Supplier;

/**
 * The trees of a land as they look in a month: each opens its leaves and drops them by how warm the year has been where
 * it stands and by what its kind needs, and has snow on it where that has just fallen.
 *
 * @param clime  what the month comes to; nothing, where none is said, and then every tree is in full leaf
 * @param base   how high over the sea their nothing is, in metres
 * @param raised how far up the climate is moved, in metres
 */
record Seasoned(Supplier<Optional<Clime>> clime, double base, double raised) {

    /**
     * How far apart in height two trees of a kind may stand and look the same, in metres: one is earlier than the next,
     * so that a wood turns tree by tree and no line is seen across a mountain. An estimate.
     */
    private static final double APART = 250;
    private static final double TURN = 360;
    /** How much snow must have fallen for it to lie on a tree, in centimetres. */
    private static final double LIES = 3;

    /** {@code one} as it looks; what grows low looks the same all year. */
    Grown now(final Grown one) {
        final Optional<Clime> now = one.sort().tree() ? clime.get() : Optional.empty();
        return now.map(it -> one.looking(look(it, one))).orElse(one);
    }

    private Look look(final Clime now, final Grown tree) {
        final double metres = base + tree.foot().up() / 100 - raised;
        // how it is turned is chance already, and its own
        final double own = metres + APART * (tree.turned() / TURN - 0.5);
        return new Look(leaf(now, tree.sort(), own), lies(now.fallen(), metres));
    }

    private InLeaf leaf(final Clime now, final Growing sort, final double metres) {
        final YearSoFar year = now.soFar();
        return sort.leafing().map(by -> by.after(year.going(), year.warmth().at(metres), year.cold().at(metres)))
                .orElse(InLeaf.FULL);
    }

    private boolean lies(final Snow fallen, final double metres) {
        return fallen.at(metres) >= LIES;
    }
}
