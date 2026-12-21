package melons.innocent.grounds.works.under;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.grounds.core.Slant;

import java.util.ArrayList;
import java.util.List;

/**
 * How the side of an earthwork goes, told at places along it: up where it is dug in, and down where it is banked up.
 * Between two places it goes over evenly from the one to the other, and beyond the last it is as it is there.
 */
public record Sides(List<At> all) implements Scalar {

    private static final double METRE = 100;

    /**
     * How it goes.
     *
     * @param steep how far up or down for a metre out
     * @param out   how far out at most, in metres: it has met the land by then
     */
    public record Side(double steep, double out) implements Scalar {

        public Side {
            if (!(steep > 0 && out > 0)) {
                throw new IllegalArgumentException("a side goes out, and up or down");
            }
        }

        private Side toward(final Side other, final double share) {
            return new Side(steep + (other.steep - steep) * share, out + (other.out - out) * share);
        }
    }

    /** How it goes so far along it, in metres, where it is dug in and where it is banked up. */
    public record At(double along, Side dug, Side banked) implements Scalar {
    }

    public Sides {
        all = List.copyOf(all);
        for (int k = 1; k < all.size(); k++) {
            if (!(all.get(k).along() > all.get(k - 1).along())) {
                throw new IllegalArgumentException("told at places one after another, and not so: " + all);
            }
        }
        if (all.isEmpty()) {
            throw new IllegalArgumentException("a side goes somehow, and nothing is said of it");
        }
    }

    /** The same, told at no place that is as the one before it and the one after it are. */
    public Sides simpler() {
        final List<At> kept = new ArrayList<>();
        for (int k = 0; k < all.size(); k++) {
            final At here = all.get(k);
            if (k == 0 || k + 1 == all.size() || !alike(here, all.get(k - 1)) || !alike(here, all.get(k + 1))) {
                kept.add(here);
            }
        }
        return new Sides(kept.size() == 2 && alike(kept.getFirst(), kept.getLast()) ? kept.subList(0, 1) : kept);
    }

    private boolean alike(final At one, final At other) {
        return one.dug().equals(other.dug()) && one.banked().equals(other.banked());
    }

    /** How it is dug in at each of some places so far along it, in centimetres: up. */
    List<Slant> dug(final List<Double> along) {
        return at(along).stream().map(one -> new Slant(one.dug().steep(), one.dug().out() * METRE)).toList();
    }

    /** And banked up: down. */
    List<Slant> banked(final List<Double> along) {
        return at(along).stream().map(one -> new Slant(-one.banked().steep(), one.banked().out() * METRE)).toList();
    }

    private List<At> at(final List<Double> along) {
        final List<At> at = new ArrayList<>();
        for (final double one : along) {
            final double metres = one / METRE;
            int next = 0;
            while (next < all.size() && all.get(next).along() <= metres) {
                next++;
            }
            if (next == 0 || next == all.size()) {
                at.add(next == 0 ? all.getFirst() : all.getLast());
            } else {
                final At before = all.get(next - 1);
                final At after = all.get(next);
                final double share = (metres - before.along()) / (after.along() - before.along());
                at.add(new At(metres, before.dug().toward(after.dug(), share), before.banked().toward(after.banked(),
                        share)));
            }
        }
        return at;
    }
}
