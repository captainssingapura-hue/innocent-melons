package melons.innocent.grounds.roads.finding;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;

/**
 * A line told by many places told again by fewer of them: straight between those that are kept, and nowhere further
 * from what it was than is said. Part of proposing where a road or a path lies.
 *
 * @param aside how far off it may come to lie on the map, in centimetres
 * @param up    and how far too high or too low
 */
public record Fewer(double aside, double up) {

    /** Those of {@code places} that are kept: the first, the last, and as few between as will do. */
    public List<Spot> of(final List<Spot> places) {
        final List<Spot> kept = new ArrayList<>(List.of(places.getFirst()));
        between(places, kept);
        return kept;
    }

    /** Adds to {@code kept} what is kept after the first of {@code places}, the last with it. */
    private void between(final List<Spot> places, final List<Spot> kept) {
        double most = 1;
        int furthest = 0;
        for (int k = 1; k + 1 < places.size(); k++) {
            final double off = off(places.get(k), places.getFirst(), places.getLast());
            if (off > most) {
                most = off;
                furthest = k;
            }
        }
        if (furthest == 0) {
            kept.add(places.getLast());
        } else {
            between(places.subList(0, furthest + 1), kept);
            between(places.subList(furthest, places.size()), kept);
        }
    }

    /** How far a place is off the straight from one to another, as a share of how far it may be. */
    private double off(final Spot place, final Spot from, final Spot to) {
        final double x = to.across() - from.across();
        final double z = to.along() - from.along();
        final double square = x * x + z * z;
        final double share = square == 0 ? 0 : Math.clamp(((place.across() - from.across()) * x + (place.along() - from
                .along()) * z) / square, 0, 1);
        final Spot there = from.plus(to.minus(from).times(share));
        return Math.max(Math.hypot(place.across() - there.across(), place.along() - there.along()) / aside, Math.abs(
                place.up() - there.up()) / up);
    }
}
