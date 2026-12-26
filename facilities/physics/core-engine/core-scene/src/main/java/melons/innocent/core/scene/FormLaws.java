package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.Optional;
import java.util.Random;

/**
 * What the shape of a solid must hold to, put to one of them. It never says that there is more room than there is, so
 * it changes no faster than one moves; the way it says is one long, and going by it comes to the surface; and nothing
 * of it is outside the bounds it is looked for by.
 *
 * @param form   the shape
 * @param bounds the bounds of the umbrella object whose shape it is
 * @param asks   how many spots it is asked at
 */
record FormLaws(Form form, Bounds bounds, int asks) {

    /** How near the surface is at it, how many steps may be taken to it, and how much is let go for rounding. */
    private static final double AT = 0.01;
    private static final int STEPS = 64;
    private static final double SLACK = 1e-4;

    /** The first thing found wrong, in words; nothing, where it holds to all of them. */
    Optional<String> problem() {
        final Random chance = new Random(asks);
        final Spot span = bounds.most().minus(bounds.least());
        for (int ask = 0; ask < asks; ask++) {
            // half of them by the surface, where most is asked
            final Spot anywhere = spot(chance, span, 1.6);
            final Form.Off there = form.off(anywhere);
            final Spot spot = ask % 2 == 0 ? anywhere
                    : anywhere.minus(there.out().times(there.far())).plus(spot(chance, new Spot(8, 8, 8), 1)
                    .minus(bounds.middle()));
            final Optional<String> wrong = problem(spot, chance, span.length());
            if (wrong.isPresent()) {
                return wrong;
            }
        }
        return Optional.empty();
    }

    private Spot spot(final Random chance, final Spot span, final double more) {
        return bounds.middle().plus(new Spot((chance.nextDouble() - 0.5) * span.across() * more,
                (chance.nextDouble() - 0.5) * span.up() * more, (chance.nextDouble() - 0.5) * span.along() * more));
    }

    private Optional<String> problem(final Spot spot, final Random chance, final double size) {
        final Form.Off off = form.off(spot);
        if (Math.abs(off.out().length() - 1) > SLACK) {
            return Optional.of("the way out from " + spot + " is not one long: " + off.out());
        }
        if (off.far() < -SLACK && !new Place(bounds).round().overlaps(new Bounds(spot, spot))) {
            return Optional.of(spot + " is within it and outside its bounds");
        }
        for (final double reach : new double[] {size, size / 50, 1}) {
            final Spot by = new Spot(chance.nextDouble() - 0.5, chance.nextDouble() - 0.5, chance.nextDouble() - 0.5)
                    .times(reach);
            final double other = form.off(spot.plus(by)).far();
            if (Math.abs(other - off.far()) > by.length() + SLACK) {
                return Optional.of("from " + spot + " to " + by.length() + " off it, how far it is goes from "
                        + off.far() + " to " + other + ", which is further than was gone");
            }
        }
        Spot here = spot;
        for (int step = 0; step < STEPS; step++) {
            final Form.Off now = form.off(here);
            if (Math.abs(now.far()) < AT) {
                return Optional.empty();
            }
            here = here.minus(now.out().times(now.far()));
        }
        return Optional.of("going from " + spot + " the way it says does not come to its surface");
    }
}
