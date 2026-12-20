package melons.innocent.grounds.works.under;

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
 * need to go to meet the land, steeper where the land itself is too steep for that, and its earth as deep as it needs
 * to be. It is a proposal; the specification is what is
 * written, and nobody asks this again.
 *
 * @param name     what the earthwork is to be called
 * @param supports what it is to support
 * @param under    the underside of each of those, in centimetres and over the sea
 * @param land     the land as it lies
 * @param datum    how high over the sea the land's height of nothing is, in centimetres
 */
public record Proposed(String name, List<Part> supports, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How steep its sides are, gentle before steep: as much up as out, or rock, or a wall; and banked up likewise. */
    private static final List<Tried.Lean> DUG = List.of(new Tried.Lean(1, 20), new Tried.Lean(2, 20), new Tried.Lean(4,
            20));
    private static final List<Tried.Lean> BANKED = List.of(new Tried.Lean(0.667, 20), new Tried.Lean(1, 15), new Tried
            .Lean(4, 20));
    /** How far past the land its sides go, so that they surely meet it, in centimetres. */
    private static final double PAST = 30;
    /** How far apart along it its sides are told at most. */
    private static final double APART = 20;

    public Earthwork found() {
        final Strip bed = new Bed(work(new double[] {0}, new Tried(DUG, 1), new Tried(BANKED, 1), 1), under).strip();
        final List<Double> along = bed.along();
        final int many = (int) Math.max(1, Math.ceil(along.getLast() / METRE / APART)) + 1;
        final double[] told = new double[many];
        for (int k = 0; k < many; k++) {
            told[k] = Math.rint(along.getLast() / METRE * k / (many - 1) * 10) / 10;
        }
        final Tried dug = new Tried(DUG, many);
        final Tried banked = new Tried(BANKED, many);
        settle(bed, told, dug, banked, dug, 1);
        settle(bed, told, dug, banked, banked, -1);
        double high = 0;
        for (final Spot corner : bed.round()) {
            high = Math.max(high, new Rim(land, datum).over(corner));
        }
        return work(told, dug, banked, Math.ceil(high / METRE) + 1);
    }

    /** Goes on with {@code sides} wherever they do not meet the land, until they do everywhere. */
    private void settle(final Strip bed, final double[] told, final Tried dug, final Tried banked,
                        final Tried sides, final int way) {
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
            if (!sides.further(more)) {
                return;
            }
        }
    }

    /** It with its sides as they are tried. */
    private Earthwork work(final double[] told, final Tried dug, final Tried banked, final double deep) {
        final List<Sides> sides = new ArrayList<>();
        for (int side = 0; side < 2; side++) {
            final List<Sides.At> all = new ArrayList<>();
            for (int k = 0; k < told.length; k++) {
                all.add(new Sides.At(told[k], dug.at(side, k), banked.at(side, k)));
            }
            sides.add(new Sides(all));
        }
        return new Earthwork(name, supports, Optional.empty(), sides.getFirst(), sides.getLast(), deep);
    }
}
