package melons.innocent.grounds.core.growing;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Grown;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Patches of what grows low as they lie on the ground there is, whoever has it: each on ground that lets it grow all
 * over, and lying along it.
 *
 * @param land    the land as nature left it, where it would grow
 * @param grounds whose the ground is
 */
record Patches(Relief land, Grounds grounds) {

    /** At how many spots across a patch, and along it, it is looked at what is there: its two edges and its middle. */
    private static final int EACH_WAY = 3;
    /** How far from a patch the ground may be anywhere under it, where any of that is a slope, in centimetres. */
    private static final double OFF = 15;
    /** How far the smallest patch goes at least to each side of its middle, in centimetres. */
    private static final double LEAST = 50;

    /**
     * What is there of a patch: all of it; or as many as can be of four half as large, and of four in place of any of
     * those that cannot, down to about a metre. Crops are never parted.
     */
    List<Grown> of(final Grown patch) {
        final Optional<Grown> whole = laid(patch);
        final double off = patch.sort().aside() * patch.sized() / 2;
        if (whole.isPresent() || patch.sort().crop() || off < LEAST) {
            return whole.stream().toList();
        }
        final List<Grown> parts = new ArrayList<>();
        for (int part = 0; part < 4; part++) {
            final double across = patch.foot().across() + (part % 2 * 2 - 1) * off;
            final double along = patch.foot().along() + (part / 2 * 2 - 1) * off;
            final Spot foot = new Spot(across, land.natural(across, along), along);
            parts.addAll(of(new Grown(foot, patch.up(), patch.turned(), patch.sized() / 2, patch.sort(), patch
                    .look())));
        }
        return parts;
    }

    /** A patch on the ground where its middle is, if it can grow there and at its corners and its edges' middles. */
    private Optional<Grown> laid(final Grown patch) {
        final double across = patch.foot().across();
        final double along = patch.foot().along();
        final Optional<Left> ground = left(across, along);
        final Grown lies = ground.map(left -> on(patch, left)).orElse(patch);
        final double aside = patch.sort().aside() * patch.sized();
        for (int spot = 0; spot < EACH_WAY * EACH_WAY; spot++) {
            final double x = (spot % EACH_WAY - 1) * aside;
            final double z = (spot / EACH_WAY - 1) * aside;
            final Optional<Left> there = left(across + x, along + z);
            if (there.filter(left -> !left.lets(patch) || !bears(across + x, along + z, left)).isPresent()) {
                return Optional.empty();
            }
            // on the land alone it lies as it always did, however rough that is
            final boolean slope = ground.flatMap(Left::leans).isPresent() || there.flatMap(Left::leans).isPresent();
            final double high = there.map(Left::up).orElseGet(() -> land.natural(across + x, along + z));
            final Spot up = lies.up();
            if (slope && Math.abs(lies.foot().up() - (up.across() * x + up.along() * z) / up.up() - high) > OFF) {
                return Optional.empty();
            }
        }
        return Optional.of(lies);
    }

    private Optional<Left> left(final double across, final double along) {
        return grounds.at(across, along, land.natural(across, along)).map(Grounds.Owned::left);
    }

    /** Whether a slope is covered as level ground would be there: where it is too steep for that it is bare. */
    private boolean bears(final double across, final double along, final Left left) {
        return left.leans().map(facing -> land.cover(across, along, left.up(), facing.up()) == land.cover(across,
                along, left.up(), 1)).orElse(true);
    }

    /** It on such ground: the very same, where that is the land's. */
    private Grown on(final Grown one, final Left left) {
        final Spot foot = one.foot();
        return foot.up() == left.up() && left.leans().isEmpty() ? one : new Grown(new Spot(foot.across(), left.up(),
                foot.along()), left.leans().orElse(new Spot(0, 1, 0)), one.turned(), one.sized(), one.sort(), one
                        .look());
    }
}
