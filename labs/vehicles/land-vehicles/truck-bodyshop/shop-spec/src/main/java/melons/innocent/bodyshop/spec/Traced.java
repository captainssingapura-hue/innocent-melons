package melons.innocent.bodyshop.spec;

import java.util.ArrayList;
import java.util.List;

/**
 * An outline as it is traced off a drawing: how far on and how far up each of its corners is, round to the left, in
 * centimetres. On is along for what is at a cab's side, and across for what is at its back.
 *
 * @param on how far on each corner is
 * @param up how far up
 */
public record Traced(List<Double> on, List<Double> up) {

    private static final int STEPS = 6;

    public Traced {
        on = List.copyOf(on);
        up = List.copyOf(up);
        if (on.size() != up.size() || on.size() < 3) {
            throw new IllegalArgumentException(on.size() + " on and " + up.size() + " up");
        }
    }

    /** A box's, from {@code low} to {@code high} up. */
    Traced(final double from, final double to, final double low, final double high) {
        this(List.of(from, to, to, from), List.of(low, low, high, high));
    }

    /** The same with each of its sides {@code by} further out. */
    public Traced grown(final double by) {
        final List<Double> ons = new ArrayList<>();
        final List<Double> ups = new ArrayList<>();
        for (int k = 0; k < on.size(); k++) {
            final Place in = way(k - 1);
            final Place out = way(k);
            final double meet = 1 + in.across() * out.across() + in.up() * out.up();
            ons.add(at(on, k) + by * (in.up() + out.up()) / meet);
            ups.add(at(up, k) - by * (in.across() + out.across()) / meet);
        }
        return new Traced(ons, ups);
    }

    /** The same with each of its corners begun and ended {@code by} from where it is, and round between. */
    public Traced rounded(final double by) {
        final List<Double> ons = new ArrayList<>();
        final List<Double> ups = new ArrayList<>();
        for (int k = 0; k < on.size(); k++) {
            final Place corner = new Place(at(on, k), at(up, k), 0);
            final Place from = corner.minus(way(k - 1).times(by));
            final Place to = corner.plus(way(k).times(by));
            for (int s = 0; s <= STEPS; s++) {
                final double t = (double) s / STEPS;
                final Place p = from.times((1 - t) * (1 - t)).plus(corner.times(2 * t * (1 - t))).plus(to.times(t * t));
                ons.add(p.across());
                ups.add(p.up());
            }
        }
        return new Traced(ons, ups);
    }

    /** The way its side from corner {@code k} goes. */
    private Place way(final int k) {
        return new Place(at(on, k + 1) - at(on, k), at(up, k + 1) - at(up, k), 0).unit();
    }

    private double at(final List<Double> of, final int k) {
        return of.get(Math.floorMod(k, of.size()));
    }
}
