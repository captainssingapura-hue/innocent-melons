package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.core.Flat;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.works.under.Sheets;
import melons.innocent.grounds.works.under.Slab;
import melons.innocent.road.sections.dressing.Guard;

import java.util.ArrayList;
import java.util.Arrays;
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
record Railing(Guard.Rail said, Strip top, boolean right, double beyond, double deep, double begins)
        implements Guarding {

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

    private Beside beside() {
        return new Beside(top, right, beyond);
    }

    @Override
    public List<List<Cast>> casts() {
        final List<List<Cast>> rail = new Slab(beside().strip(NEAR, FAR).raised(said.high()), said.broad()).casts();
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
        final Strip strip = beside().strip(FAR, OUT);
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

    @Override
    public Sheet faces() {
        final List<Patch> patches = new ArrayList<>();
        beside().drawn(high(RIBBED), -1, patches);
        beside().drawn(high(BACK), 1, patches);
        posts().forEach(s -> patches.addAll(new Sheets().round(post(s))));
        return new Sheet(patches, new Cover(new Materials.Steel()));
    }

    /** A line across the rail, as high as the rail is. */
    private double[][] high(final double[][] line) {
        return Arrays.stream(line).map(corner -> new double[] {corner[0], said.high() - (1 - corner[1]) * said.broad()})
                .toArray(double[][]::new);
    }
}
