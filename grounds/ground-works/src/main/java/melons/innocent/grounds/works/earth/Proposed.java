package melons.innocent.grounds.works.earth;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/**
 * Proposes an earthwork for something on a land, to be written down: its sides just as far out at each place as they
 * need to go to meet the land, and its earth as deep as it needs to be. It is a proposal; the specification is what is
 * written, and nobody asks this again.
 *
 * @param name     what the earthwork is to be called
 * @param supports what it is to support
 * @param under    the underside of each of those, in centimetres and over the sea
 * @param land     the land as it lies
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 */
public record Proposed(String name, List<Earthwork.Part> supports, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How steep its sides are: dug in, as much up as out; banked up, two down for three out. */
    private static final double DUG = 1;
    private static final double BANKED = 0.667;
    /** How far past the land its sides go, so that they surely meet it, in centimetres. */
    private static final double PAST = 30;
    /** How far apart along it its sides are told at most, by how much they are tried further out, and the furthest. */
    private static final double APART = 20;
    private static final double STEP = 0.5;
    private static final double FURTHEST = 40;

    public Earthwork found() {
        final Strip bed = new Bed(work(new double[] {0}, new double[2][1], new double[2][1], 1), under).strip();
        final List<Double> along = bed.along();
        final int many = (int) Math.max(1, Math.ceil(along.getLast() / METRE / APART)) + 1;
        final double[] told = new double[many];
        for (int k = 0; k < many; k++) {
            told[k] = Math.rint(along.getLast() / METRE * k / (many - 1) * 10) / 10;
        }
        final double[][] dug = new double[2][many];
        final double[][] banked = new double[2][many];
        settle(bed, told, dug, banked, dug, 1);
        settle(bed, told, dug, banked, banked, -1);
        double high = 0;
        for (final Spot corner : bed.round()) {
            high = Math.max(high, new Rim(land, datum).over(corner));
        }
        return work(told, dug, banked, Math.ceil(high / METRE) + 1);
    }

    /** Goes further out with {@code sides} wherever they do not meet the land, until they do everywhere. */
    private void settle(final Strip bed, final double[] told, final double[][] dug, final double[][] banked,
                        final double[][] sides, final int way) {
        final int places = bed.left().size();
        final List<Double> along = bed.along();
        while (true) {
            final Sided sided = new Sided(work(told, dug, banked, 1));
            final Formed formed = way > 0 ? sided.dug(bed) : sided.banked(bed);
            final boolean[][] more = new boolean[2][told.length];
            for (int corner = 0; corner < 2 * places; corner++) {
                if (new Rim(land, datum).clear(formed, corner, way) < PAST) {
                    for (final int end : new int[] {corner, (corner + 1) % (2 * places)}) {
                        final int side = end < places ? 0 : 1;
                        final double metres = along.get(side == 0 ? end : 2 * places - 1 - end) / METRE;
                        final int next = (int) Arrays.stream(told).filter(one -> one < metres).count();
                        more[side][Math.max(0, next - 1)] = true;
                        more[side][Math.min(told.length - 1, next)] = true;
                    }
                }
            }
            if (!further(sides, more)) {
                return;
            }
        }
    }

    private boolean further(final double[][] sides, final boolean[][] more) {
        boolean any = false;
        for (int side = 0; side < 2; side++) {
            for (int k = 0; k < sides[side].length; k++) {
                sides[side][k] += more[side][k] ? STEP : 0;
                any |= more[side][k];
                if (sides[side][k] > FURTHEST) {
                    throw new IllegalStateException("no side of " + name + " meets the land within " + FURTHEST + " m");
                }
            }
        }
        return any;
    }

    /** It with its sides so far beyond the least that is tried. */
    private Earthwork work(final double[] told, final double[][] dug, final double[][] banked, final double deep) {
        final List<Sides> sides = new ArrayList<>();
        for (int side = 0; side < 2; side++) {
            final List<Sides.At> all = new ArrayList<>();
            for (int k = 0; k < told.length; k++) {
                all.add(new Sides.At(told[k], new Sides.Side(DUG, STEP + dug[side][k]), new Sides.Side(BANKED, STEP
                        + banked[side][k])));
            }
            sides.add(new Sides(all));
        }
        return new Earthwork(name, supports, Optional.empty(), sides.getFirst(), sides.getLast(), deep);
    }
}
