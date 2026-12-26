package melons.innocent.vehiclelab.forms;

import java.util.ArrayList;
import java.util.List;

/**
 * An outline drawn in from another by as much all round, as the inside of a wall is from its outside: each side moved
 * in square to itself, and a corner where each two of them meet, so there are as many corners, in the same order.
 *
 * @param outline the outline it is drawn in from, round to the left, no two corners at one place
 * @param by      how far in
 */
public record Inset(List<Spot> outline, double by) {
    public Inset {
        outline = List.copyOf(outline);
        if (outline.size() < 3 || by <= 0) {
            throw new IllegalArgumentException("drawn in by " + by + " from " + outline.size() + " corners");
        }
    }

    /** It. */
    public List<Spot> drawn() {
        final int count = outline.size();
        final List<Spot> all = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            all.add(corner(outline.get((i + count - 1) % count), outline.get(i), outline.get((i + 1) % count)));
        }
        return all;
    }

    /** Where the side to {@code at} and the side from it meet, both moved in. */
    private Spot corner(final Spot before, final Spot at, final Spot after) {
        final Spot in = way(before, at);
        final Spot on = way(at, after);
        final double along = 1 + in.u() * on.u() + in.v() * on.v();
        if (along < 1e-6) {
            throw new IllegalArgumentException("it turns straight back at " + at);
        }
        return new Spot(at.u() - by * (in.v() + on.v()) / along, at.v() + by * (in.u() + on.u()) / along);
    }

    private Spot way(final Spot from, final Spot to) {
        final double length = from.distance(to);
        if (length < 1e-9) {
            throw new IllegalArgumentException("two corners at " + from);
        }
        return new Spot((to.u() - from.u()) / length, (to.v() - from.v()) / length);
    }
}
