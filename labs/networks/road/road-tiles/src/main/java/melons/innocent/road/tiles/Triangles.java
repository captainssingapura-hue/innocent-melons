package melons.innocent.road.tiles;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Outline;
import melons.innocent.road.design.Sweep;

import java.util.ArrayList;
import java.util.List;

/**
 * A piece of ground parted into triangles, whatever its edge is like so long as it does not go over itself: one corner
 * cut off after another, the one least sharp that nothing else is in.
 *
 * @param outline its edge
 */
record Triangles(Outline outline) implements Scalar {

    /** Less than this is no corner, but a place on the way from one to the next: twice what it takes in. */
    private static final double FLAT = 1e-6;

    /** Them all, three places each. */
    List<Sweep.Spot[]> all() {
        final List<Sweep.Spot> left = new ArrayList<>(outline.points());
        final List<Sweep.Spot[]> triangles = new ArrayList<>();
        while (left.size() > 2) {
            final int cut = cut(left);
            final Sweep.Spot[] corners = corners(left, cut);
            if (Math.abs(taken(corners)) > FLAT) {
                triangles.add(corners);
            }
            left.remove(cut);
        }
        return triangles;
    }

    /** Which corner is cut off next: the one whose triangle is the best shaped. */
    private int cut(final List<Sweep.Spot> left) {
        int best = -1;
        double most = -1;
        for (int k = 0; k < left.size(); k++) {
            final Sweep.Spot[] corners = corners(left, k);
            final double taken = taken(corners);
            if (taken >= -FLAT) {
                final double shape = taken / (square(corners[0], corners[1]) + square(corners[1], corners[2])
                        + square(corners[2], corners[0]));
                if (shape > most && empty(left, corners)) {
                    most = shape;
                    best = k;
                }
            }
        }
        return best < 0 ? 0 : best;
    }

    private Sweep.Spot[] corners(final List<Sweep.Spot> left, final int k) {
        final int many = left.size();
        return new Sweep.Spot[] {left.get((k + many - 1) % many), left.get(k), left.get((k + 1) % many)};
    }

    private boolean empty(final List<Sweep.Spot> left, final Sweep.Spot[] corners) {
        return left.stream().noneMatch(spot -> spot != corners[0] && spot != corners[1] && spot != corners[2]
                && turned(corners[0], corners[1], spot) > 0 && turned(corners[1], corners[2], spot) > 0
                && turned(corners[2], corners[0], spot) > 0);
    }

    /** Twice what three places take in between them, going round with the clock. */
    private double taken(final Sweep.Spot[] corners) {
        return turned(corners[0], corners[1], corners[2]);
    }

    private double turned(final Sweep.Spot a, final Sweep.Spot b, final Sweep.Spot c) {
        return (b.z() - a.z()) * (c.x() - a.x()) - (b.x() - a.x()) * (c.z() - a.z());
    }

    private double square(final Sweep.Spot a, final Sweep.Spot b) {
        return (a.x() - b.x()) * (a.x() - b.x()) + (a.z() - b.z()) * (a.z() - b.z());
    }
}
