package melons.innocent.grounds.stated;

import melons.innocent.grounds.climate.Snow;
import melons.innocent.grounds.climate.YearSoFar;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.real.Settled;
import melons.innocent.plants.mocks.Growing;
import melons.innocent.plants.mocks.InLeaf;
import melons.innocent.plants.mocks.Look;

import java.util.Optional;
import java.util.function.DoubleSupplier;
import java.util.function.Supplier;

/**
 * What grows on a land as it looks in a month. Each tree opens its leaves and drops them by how warm the year has been
 * where it stands and by what its kind needs, and has snow on it where that has just fallen. What grows low comes up
 * by the same warmth and dries by the frosts, which are fewer; and so does the grass that is the ground itself.
 *
 * @param clime  what the month comes to; nothing, where none is said, and then all is in full leaf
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

    /** {@code one} as it looks, where it stands as if so many metres higher, what is no tree being under any snow. */
    Grown now(final Grown one, final double higher) {
        return clime.get().map(it -> one.looking(one.sort().tree() ? tree(it, one) : new Look(leaf(it, one.sort(),
                metres(one.foot().up()) + higher), false))).orElse(one);
    }

    /** Whether one that looks so is there at all: a crop is on its field only while it is in full leaf. */
    boolean there(final Grown one) {
        return !one.sort().crop() || one.look().leaf() == InLeaf.FULL;
    }

    /** What grass so high, in centimetres, is as a ground, if it stands as if so much {@code higher}, in metres. */
    Ground grass(final double high, final DoubleSupplier higher) {
        final Optional<Clime> now = clime.get();
        if (now.isEmpty()) {
            return Ground.GRASS;
        }
        final InLeaf least = leaf(now.get(), Growing.GRASS, metres(high) - Settled.HIGHER);
        final boolean alike = least == leaf(now.get(), Growing.GRASS, metres(high) + Settled.HIGHER);
        return switch (alike ? least : leaf(now.get(), Growing.GRASS, metres(high) + higher.getAsDouble())) {
            case FULL -> Ground.GRASS;
            case OPENING, TURNING -> Ground.FADED_GRASS;
            case BARE -> Ground.DRY_GRASS;
        };
    }

    /** What lies on the floor of a wood so high, in centimetres, where no snow does. */
    Ground floor(final double high) {
        final InLeaf leaf = clime.get().map(it -> leaf(it, Growing.UNDERGROWTH, metres(high))).orElse(InLeaf.FULL);
        return leaf == InLeaf.BARE || leaf == InLeaf.TURNING ? Ground.LITTER : Ground.FOREST;
    }

    private double metres(final double high) {
        return base + high / 100 - raised;
    }

    private Look tree(final Clime now, final Grown tree) {
        final double metres = metres(tree.foot().up());
        // how it is turned is chance already, and its own
        final double own = metres + APART * (tree.turned() / TURN - 0.5);
        return new Look(leaf(now, tree.sort(), own), lies(now.fallen(), metres));
    }

    private InLeaf leaf(final Clime now, final Growing sort, final double metres) {
        final YearSoFar year = now.soFar();
        return sort.leafing().map(by -> by.after(year.going(), year.warmth().at(metres), (sort.tree() ? year.cold()
                : year.frost()).at(metres))).orElse(InLeaf.FULL);
    }

    private boolean lies(final Snow fallen, final double metres) {
        return fallen.at(metres) >= LIES;
    }
}
