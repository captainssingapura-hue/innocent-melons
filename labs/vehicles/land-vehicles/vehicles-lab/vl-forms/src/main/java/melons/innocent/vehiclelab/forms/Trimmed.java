package melons.innocent.vehiclelab.forms;

import java.util.ArrayList;
import java.util.List;

/**
 * What is left of an outline that bulges out all round, cut straight through: what is on the left of the cut.
 *
 * @param outline the outline cut, round to the left
 * @param on      a place on the cut
 * @param way     the way the cut runs
 */
public record Trimmed(List<Spot> outline, Spot on, Spot way) {

    private static final double NEAR = 1e-9;

    public Trimmed {
        outline = List.copyOf(outline);
        if (Math.hypot(way.u(), way.v()) < NEAR) {
            throw new IllegalArgumentException("a cut runs some way");
        }
    }

    /** It, no two corners at one place; nothing, if all of it is cut off. */
    public List<Spot> left() {
        final List<Spot> kept = new ArrayList<>();
        for (int i = 0; i < outline.size(); i++) {
            final Spot here = outline.get(i);
            final Spot next = outline.get((i + 1) % outline.size());
            final double a = off(here);
            final double b = off(next);
            if (a >= -NEAR) {
                add(kept, here);
            }
            if (Math.min(a, b) < -NEAR && Math.max(a, b) > NEAR) {
                final double share = a / (a - b);
                add(kept, new Spot(here.u() + (next.u() - here.u()) * share, here.v() + (next.v() - here.v()) * share));
            }
        }
        if (kept.size() > 1 && kept.getFirst().distance(kept.getLast()) < NEAR) {
            kept.removeLast();
        }
        return kept.size() < 3 ? List.of() : kept;
    }

    private void add(final List<Spot> kept, final Spot spot) {
        if (kept.isEmpty() || kept.getLast().distance(spot) >= NEAR) {
            kept.add(spot);
        }
    }

    /** How far to the left of the cut {@code spot} is. */
    private double off(final Spot spot) {
        return (way.u() * (spot.v() - on.v()) - way.v() * (spot.u() - on.u())) / Math.hypot(way.u(), way.v());
    }
}
