package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;

import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.grounds.core.Cast;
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
    private Posting posting() {
        return new Posting(beside(), begins, said.apart());
    }

    private Beside beside() {
        return new Beside(top, right, beyond);
    }

    @Override
    public List<List<Cast>> casts() {
        final List<List<Cast>> rail = new Slab(beside().strip(NEAR, FAR).raised(said.high()), said.broad()).casts();
        final List<List<Cast>> casts = new ArrayList<>();
        rail.forEach(some -> casts.add(new ArrayList<>(some)));
        final List<Double> along = top.along();
        for (final double s : posting().places()) {
            int piece = 0;
            while (piece + 1 < casts.size() && along.get(piece + 1) < s) {
                piece++;
            }
            casts.get(piece).add(post(s));
        }
        return casts;
    }

    /** The post so far along the part. */
    private Cast post(final double s) {
        return posting().post(s, FAR, OUT, HALF, said.high() - UNDER, said.high() - UNDER + deep);
    }

    @Override
    public Sheet faces() {
        final List<Patch> patches = new ArrayList<>();
        beside().drawn(high(RIBBED), -1, patches);
        beside().drawn(high(BACK), 1, patches);
        posting().places().forEach(s -> patches.addAll(new Sheets().round(post(s))));
        return new Sheet(patches, new Cover(new Materials.Steel()));
    }

    /** A line across the rail, as high as the rail is. */
    private double[][] high(final double[][] line) {
        return Arrays.stream(line).map(corner -> new double[] {corner[0], said.high() - (1 - corner[1]) * said.broad()})
                .toArray(double[][]::new);
    }
}
