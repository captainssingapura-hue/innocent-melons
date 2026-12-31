package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The top of a piece of earthwork: a bed, and from all round it a side that leans outward, up for something dug or down
 * for something banked. How it leans and how far out it goes may change along the bed; at either end it is as it is at
 * the corners there.
 *
 * @param bed    the bed
 * @param lefts  how the side at its left edge goes, at each of the bed's places
 * @param rights and at its right
 */
public record Formed(Strip bed, List<Slant> lefts, List<Slant> rights) {

    public Formed {
        lefts = List.copyOf(lefts);
        rights = List.copyOf(rights);
        if (lefts.size() != bed.left().size() || rights.size() != bed.left().size()) {
            throw new IllegalArgumentException("how a side goes is told at each of the bed's places");
        }
    }

    /** One whose sides go alike all round. */
    public Formed(final Strip bed, final Slant alike) {
        this(bed, Collections.nCopies(bed.left().size(), alike), Collections.nCopies(bed.left().size(), alike));
    }

    /** Bed and sides. */
    public List<Flat> flats() {
        return lengths().stream().flatMap(List::stream).toList();
    }

    /** Bed and sides, length by length along it; the sides at its ends are of the first and the last. */
    public List<List<Flat>> lengths() {
        final List<Spot> left = edge(true);
        final List<Spot> right = edge(false);
        final int last = bed.left().size() - 2;
        final List<List<Flat>> lengths = new ArrayList<>();
        for (int k = 0; k <= last; k++) {
            final List<Flat> flats = new ArrayList<>(bed.flats(k));
            flats.addAll(side(bed.left().get(k), bed.left().get(k + 1), left.get(k + 1), left.get(k)));
            flats.addAll(side(bed.right().get(k), bed.right().get(k + 1), right.get(k + 1), right.get(k)));
            if (k == 0) {
                flats.addAll(side(bed.right().getFirst(), bed.left().getFirst(), left.getFirst(), right.getFirst()));
            }
            if (k == last) {
                flats.addAll(side(bed.left().getLast(), bed.right().getLast(), right.getLast(), left.getLast()));
            }
            lengths.add(flats);
        }
        return lengths;
    }

    /** All its sides, without the bed: along the left and the right, and at both ends. */
    public List<Flat> sides() {
        final List<Flat> sides = new ArrayList<>();
        side(true).forEach(sides::addAll);
        side(false).forEach(sides::addAll);
        sides.addAll(end(true));
        sides.addAll(end(false));
        return sides;
    }

    /** One of its sides alone, length by length: the left one, or the right. */
    public List<List<Flat>> side(final boolean left) {
        final List<Spot> along = left ? bed.left() : bed.right();
        final List<Spot> edge = edge(left);
        final List<List<Flat>> lengths = new ArrayList<>();
        for (int k = 0; k + 1 < along.size(); k++) {
            lengths.add(side(along.get(k), along.get(k + 1), edge.get(k + 1), edge.get(k)));
        }
        return lengths;
    }

    /** Its side at one of its ends alone: where it begins, or where it ends. */
    public List<Flat> end(final boolean first) {
        final List<Spot> left = edge(true);
        final List<Spot> right = edge(false);
        return first ? side(bed.right().getFirst(), bed.left().getFirst(), left.getFirst(), right.getFirst()) : side(bed
                .left().getLast(), bed.right().getLast(), right.getLast(), left.getLast());
    }

    private List<Flat> side(final Spot one, final Spot other, final Spot beyond, final Spot out) {
        return List.of(new Flat(List.of(one, other, beyond)), new Flat(List.of(one, beyond, out)));
    }

    /** Where its sides end, all round, a corner to each of the bed's: along the left and back along the right. */
    public List<Spot> edge() {
        final List<Spot> edge = new ArrayList<>(edge(true));
        edge.addAll(edge(false).reversed());
        return edge;
    }

    /** Where its side on the left ends, or on the right. */
    private List<Spot> edge(final boolean left) {
        final List<Spot> along = left ? bed.left() : bed.right();
        final List<Spot> other = left ? bed.right() : bed.left();
        final List<Slant> slants = left ? lefts : rights;
        final double hand = left ? -1 : 1;
        final int last = along.size() - 1;
        final List<Spot> edge = new ArrayList<>();
        for (int k = 0; k <= last; k++) {
            // square to both the edges that meet there: at an end, the one along it and the one across
            final Spot one = k > 0 ? outward(along.get(k - 1), along.get(k), hand) : outward(other.get(0), along.get(0),
                    hand);
            final Spot next = k < last ? outward(along.get(k), along.get(k + 1), hand) : outward(along.get(last), other
                    .get(last), hand);
            final Slant slant = slants.get(k);
            final Spot both = one.plus(next).times(slant.out() / (1 + one.dot(next)));
            edge.add(along.get(k).plus(new Spot(both.across(), slant.rise() * slant.out(), both.along())));
        }
        return edge;
    }

    /** The way to that hand of whoever goes from one corner to another, level and one long. */
    private Spot outward(final Spot from, final Spot to, final double hand) {
        return new Spot(hand * (to.along() - from.along()), 0, hand * (from.across() - to.across())).unit();
    }
}
