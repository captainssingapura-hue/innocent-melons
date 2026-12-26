package melons.innocent.grounds.roads;

import com.example.fxsuite.texture.materials.Materials;
import melons.innocent.core.faces.Cover;
import melons.innocent.core.faces.Patch;
import melons.innocent.core.faces.Sheet;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Cast;
import melons.innocent.grounds.works.under.Sheets;
import melons.innocent.grounds.works.under.Slab;
import melons.innocent.road.sections.dressing.Guard;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A concrete barrier beyond an edge of a part of a road, as its specification has it: upright behind, and its inner
 * face sloping in to a foot wider than its top.
 *
 * @param said   the barrier
 * @param beside where it stands
 * @param deep   how far down it goes under the pavement's edge
 */
record Parapet(Guard.Concrete said, Beside beside, double deep) implements Guarding {

    /** It cut across, round from its foot's inner corner: so much of its width out, and so much of its height up. */
    private static final double[][] CUT = {{0, 0}, {0, 0.09}, {0.4, 0.36}, {0.53, 1}, {1, 1}};

    @Override
    public List<List<Cast>> casts() {
        // its foot, and what stands on that: the slope between the two is let go
        final List<List<Cast>> foot = new Slab(beside.strip(0, said.wide()).raised(CUT[1][1] * said.high()), CUT[1][1]
                * said.high() + deep).casts();
        final List<List<Cast>> stem = new Slab(beside.strip(CUT[2][0] * said.wide(), said.wide()).raised(said.high()),
                said.high()).casts();
        final List<List<Cast>> casts = new ArrayList<>();
        for (int k = 0; k < foot.size(); k++) {
            casts.add(new ArrayList<>(foot.get(k)));
            casts.getLast().addAll(stem.get(k));
        }
        return casts;
    }

    private double[][] cut(final int from, final int to) {
        return Arrays.stream(CUT, from, to).map(corner -> new double[] {corner[0] * said.wide(), corner[1] * said
                .high()}).toArray(double[][]::new);
    }

    @Override
    public Sheet faces() {
        final List<Patch> patches = new ArrayList<>();
        beside.drawn(new double[][] {{0, -deep}, {0, 0}}, -1, patches);
        beside.drawn(cut(0, 4), -1, patches);
        patches.addAll(new Sheets().of(beside.strip(CUT[3][0] * said.wide(), said.wide()).raised(said.high()).flats(),
                new Cover(new Materials.Concrete())).patches());
        beside.drawn(new double[][] {{said.wide(), -deep}, {said.wide(), said.high()}}, 1, patches);
        ended(true, patches);
        ended(false, patches);
        return new Sheet(patches, new Cover(new Materials.Concrete()));
    }

    /** Its end, cut square across. */
    private void ended(final boolean first, final List<Patch> patches) {
        final List<double[]> round = new ArrayList<>(List.of(new double[] {0, -deep}));
        round.addAll(List.of(cut(0, 5)));
        round.add(new double[] {said.wide(), -deep});
        final List<Spot> corners = round.stream().map(corner -> {
            final List<Spot> line = beside.line(corner[0], corner[1]);
            return first ? line.getFirst() : line.getLast();
        }).toList();
        final List<Spot> foot = beside.line(0, 0);
        final Spot behind = first ? foot.get(1) : foot.get(foot.size() - 2);
        // from its back, whence all of it is in sight
        final Spot back = corners.getLast();
        for (int k = 0; k + 2 < corners.size(); k++) {
            final List<Spot> face = List.of(back, corners.get(k), corners.get(k + 1));
            patches.addAll(new Sheets().patches(face, new Sheets().away(face, behind)));
        }
    }
}
