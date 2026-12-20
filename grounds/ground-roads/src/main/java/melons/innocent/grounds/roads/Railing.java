package melons.innocent.grounds.roads;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;
import melons.innocent.road.sections.dressing.Guard;

import java.util.ArrayList;
import java.util.List;

/**
 * A steel rail on posts beyond an edge of a part of a road, as its specification has it: its posts counted from where
 * the section begins, and one where the part begins and ends besides, their feet as deep as the pavement's.
 *
 * @param said   the rail
 * @param top    the pavement's top
 * @param right  whether it is beyond the right edge
 * @param beyond how far beyond that it begins, in centimetres
 * @param deep   how far down its posts go
 * @param begins how far along the section the part begins
 */
record Railing(Guard.Rail said, Strip top, boolean right, double beyond, double deep, double begins) {

    /** The rail cut across, its inner face and its back: so far out, and so much of its breadth up, each corner. */
    private static final double[][] RIBBED = {{8, 0}, {2, 0.26}, {6, 0.5}, {2, 0.74}, {8, 1}};
    private static final double[][] BACK = {{8, 1}, {8, 0}};
    /** As it is met: from where to where out. */
    private static final double NEAR = 2;
    private static final double FAR = 8;
    /** A post: how far out it goes, half as wide as it is along the road, and how far it ends under the rail's top. */
    private static final double OUT = 22;
    private static final double HALF = 5;
    private static final double UNDER = 3;
    /** A post nearer the part's end than this does for that too. */
    private static final double BY = 50;

    private Strip beside(final double from, final double to) {
        return right ? top.rightward(beyond + from, beyond + to) : top.leftward(beyond + from, beyond + to);
    }

    /** It as solid pieces, those beside each piece of the pavement together. */
    List<List<Cast>> casts() {
        final List<List<Cast>> rail = new Slab(beside(NEAR, FAR).raised(said.high()), said.broad()).casts();
        final List<List<Cast>> casts = new ArrayList<>();
        rail.forEach(some -> casts.add(new ArrayList<>(some)));
        final List<Double> along = top.along();
        for (final double s : posts()) {
            int piece = 0;
            while (piece + 1 < casts.size() && along.get(piece + 1) < s) {
                piece++;
            }
            casts.get(piece).add(post(s));
        }
        return casts;
    }

    /** How far along the part each post is. */
    private List<Double> posts() {
        final double length = top.along().getLast();
        final List<Double> posts = new ArrayList<>();
        for (double s = Math.ceil(begins / said.apart()) * said.apart() - begins; s <= length; s += said.apart()) {
            posts.add(s);
        }
        if (posts.isEmpty() || posts.getFirst() > BY) {
            posts.addFirst(0.0);
        }
        if (posts.getLast() < length - BY) {
            posts.add(length);
        }
        return posts;
    }

    /** The post so far along the part. */
    private Cast post(final double s) {
        final Strip strip = beside(FAR, OUT);
        // told along its own edge, which is as much longer or shorter than the road's middle as it lies out of a bend
        final double there = s * strip.along().getLast() / top.along().getLast();
        final Spot inner = right ? strip.leftAt(there) : strip.rightAt(there);
        final Spot outer = right ? strip.rightAt(there) : strip.leftAt(there);
        final Spot out = outer.minus(inner);
        final Spot half = new Spot(-out.along(), 0, out.across()).unit().times(HALF);
        final double up = inner.up() + said.high() - UNDER;
        return new Cast(new Flat(List.of(level(inner.minus(half), up), level(inner.plus(half), up), level(outer.plus(
                half), up), level(outer.minus(half), up))), said.high() - UNDER + deep);
    }

    private Spot level(final Spot spot, final double up) {
        return new Spot(spot.across(), up, spot.along());
    }

    /** What is seen of it. */
    Sheet faces(final Cover cover) {
        final List<Patch> patches = new ArrayList<>();
        ribbed(RIBBED, -1, patches);
        ribbed(BACK, 1, patches);
        for (final double s : posts()) {
            final Cast post = post(s);
            for (final List<Spot> face : post.top().thick(post.thick())) {
                patches.add(facing(face, middle(post)));
            }
        }
        return new Sheet(patches, cover);
    }

    /** A line across it drawn along it: facing the road where {@code way} is less than nothing, and else away. */
    private void ribbed(final double[][] line, final int way, final List<Patch> patches) {
        for (int k = 0; k + 1 < line.length; k++) {
            final List<Spot> low = edge(line[k]);
            final List<Spot> high = edge(line[k + 1]);
            final List<Spot> from = edge(new double[] {line[k][0] - way * 100, line[k][1]});
            for (int at = 0; at + 1 < low.size(); at++) {
                patches.add(facing(List.of(low.get(at), low.get(at + 1), high.get(at + 1), high.get(at)), from
                        .get(at)));
            }
        }
    }

    private List<Spot> edge(final double[] corner) {
        final Strip strip = beside(corner[0], corner[0] + 1).raised(said.high() - (1 - corner[1]) * said.broad());
        return right ? strip.left() : strip.right();
    }

    /** A four-cornered face that faces away from {@code behind}. */
    private Patch facing(final List<Spot> corners, final Spot behind) {
        final Spot square = corners.get(1).minus(corners.get(0)).cross(corners.get(3).minus(corners.get(0))).unit();
        final Spot out = square.dot(corners.getFirst().minus(behind)) < 0 ? square.times(-1) : square;
        return new Patch(corners, List.of(out, out, out, out));
    }

    private Spot middle(final Cast post) {
        return post.top().corners().stream().reduce(Spot::plus).orElseThrow().times(0.25).minus(new Spot(0, post.thick()
                / 2, 0));
    }
}
