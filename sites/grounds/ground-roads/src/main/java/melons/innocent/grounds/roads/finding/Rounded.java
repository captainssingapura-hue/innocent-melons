package melons.innocent.grounds.roads.finding;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.motion.Spot;

/**
 * A ring drawn from place to place made one that whoever goes along it can go round: wherever it bends more tightly
 * than is said it is drawn in, a little at a time, until it does so nowhere; elsewhere it stays as it was. Part of
 * proposing where a road or a path lies.
 *
 * @param radius how far round its bends go at the least, in centimetres
 * @param apart  how far apart the places it is told by are, about, in centimetres
 */
public record Rounded(double radius, double apart) {

    /** How far apart its places are while it is drawn in, in centimetres; and over how many of them a bend is seen. */
    private static final double FINE = 100;
    private static final int OVER = 2;
    /** How much of the way to the middle of its two neighbours a place is drawn at once, and how often at the most. */
    private static final double DRAWN = 0.5;
    private static final int TIMES = 20_000;
    /** After how many times its places, that have come nearer to one another, are made even again. */
    private static final int AGAIN = 100;

    /** What {@code ring} comes to, the last of it followed by the first, at no height. */
    public List<Spot> of(final List<Spot> ring) {
        List<Spot> places = evenly(ring, FINE);
        for (int time = 0; time < TIMES; time++) {
            final List<Integer> tight = tight(places);
            if (tight.isEmpty()) {
                return evenly(places, apart);
            }
            places = time % AGAIN == AGAIN - 1 ? evenly(places, FINE) : drawn(places, tight);
        }
        throw new IllegalStateException("it cannot be drawn in to bends of " + radius / 100 + " m");
    }

    private List<Spot> drawn(final List<Spot> places, final List<Integer> tight) {
        final List<Spot> drawn = new ArrayList<>(places);
        tight.forEach(k -> drawn.set(k, drawn(places, k)));
        return drawn;
    }

    private Spot drawn(final List<Spot> places, final int k) {
        final Spot middle = at(places, k - 1).plus(at(places, k + 1)).times(0.5);
        return at(places, k).plus(middle.minus(at(places, k)).times(DRAWN));
    }

    /** Every place that it bends too tightly near. */
    private List<Integer> tight(final List<Spot> places) {
        final List<Integer> tight = new ArrayList<>();
        for (int k = 0; k < places.size(); k++) {
            final Spot from = at(places, k).minus(at(places, k - OVER));
            final Spot to = at(places, k + OVER).minus(at(places, k));
            final double turned = Math.abs(Math.atan2(from.along() * to.across() - from.across() * to.along(), from
                    .across() * to.across() + from.along() * to.along()));
            if (turned * radius > (from.length() + to.length()) / 2) {
                tight.add(k);
            }
        }
        return tight;
    }

    private List<Spot> evenly(final List<Spot> ring, final double about) {
        double length = 0;
        for (int k = 0; k < ring.size(); k++) {
            length += flat(at(ring, k + 1).minus(ring.get(k))).length();
        }
        final double each = length / Math.round(length / about);
        final List<Spot> places = new ArrayList<>();
        double gone = 0;
        double next = 0;
        for (int k = 0; k < ring.size(); k++) {
            final Spot from = flat(ring.get(k));
            final Spot way = flat(at(ring, k + 1)).minus(from);
            for (; next < Math.min(gone + way.length(), length - each / 2); next += each) {
                places.add(from.plus(way.times((next - gone) / way.length())));
            }
            gone += way.length();
        }
        return places;
    }

    private Spot at(final List<Spot> places, final int k) {
        return places.get(Math.floorMod(k, places.size()));
    }

    private Spot flat(final Spot spot) {
        return new Spot(spot.across(), 0, spot.along());
    }
}
