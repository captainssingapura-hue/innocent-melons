package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The top of a piece of earthwork: a bed between two edges, told at as many places along the one as along the other,
 * and from all round it a side that leans outward, up for something dug or down for something banked.
 *
 * @param left  the bed's left edge, the way it goes
 * @param right its right edge
 * @param rise  how much its sides go up for as much as they go out; less than nothing, down
 * @param out   how far out they go, in centimetres
 */
public record Formed(List<Spot> left, List<Spot> right, double rise, double out) {

    public Formed {
        left = List.copyOf(left);
        right = List.copyOf(right);
        if (left.size() != right.size() || left.size() < 2) {
            throw new IllegalArgumentException("a bed is told at two places at least, and as often along each edge");
        }
    }

    /** The bed alone. */
    public List<Flat> bed() {
        final List<Flat> flats = new ArrayList<>();
        for (int k = 0; k + 1 < left.size(); k++) {
            // two to each length, since a bed that tilts more as it goes is not flat from edge to edge
            flats.add(new Flat(List.of(left.get(k), right.get(k), right.get(k + 1))));
            flats.add(new Flat(List.of(left.get(k), right.get(k + 1), left.get(k + 1))));
        }
        return flats;
    }

    /** Bed and sides. */
    public List<Flat> flats() {
        final List<Flat> flats = new ArrayList<>(bed());
        final List<Spot> round = round();
        final List<Spot> edge = edge();
        for (int k = 0; k < round.size(); k++) {
            final int next = (k + 1) % round.size();
            flats.add(new Flat(List.of(round.get(k), round.get(next), edge.get(next))));
            flats.add(new Flat(List.of(round.get(k), edge.get(next), edge.get(k))));
        }
        return flats;
    }

    /** The bed's corners, all round it: along its left edge and back along its right. */
    public List<Spot> round() {
        final List<Spot> round = new ArrayList<>(left);
        round.addAll(right.reversed());
        return round;
    }

    /** Where its sides end, a corner to each of the bed's. */
    public List<Spot> edge() {
        final List<Spot> round = round();
        // which way round the bed they go says on which hand of each edge the outside is
        final double hand = Math.signum(new Clip().twice(round));
        final List<Spot> edge = new ArrayList<>();
        for (int k = 0; k < round.size(); k++) {
            final Spot here = round.get(k);
            final Spot one = outward(round.get((k + round.size() - 1) % round.size()), here, hand);
            final Spot other = outward(here, round.get((k + 1) % round.size()), hand);
            // so far square to both the edges that meet there
            final Spot both = one.plus(other).times(out / (1 + one.dot(other)));
            edge.add(here.plus(new Spot(both.across(), rise * out, both.along())));
        }
        return edge;
    }

    /** The way out of the bed over the edge between two corners, level and one long. */
    private Spot outward(final Spot from, final Spot to, final double hand) {
        return new Spot(hand * (to.along() - from.along()), 0, hand * (from.across() - to.across())).unit();
    }
}
