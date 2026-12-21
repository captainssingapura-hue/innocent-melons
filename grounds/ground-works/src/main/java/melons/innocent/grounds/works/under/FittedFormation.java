package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Area;
import melons.innocent.grounds.core.Relief;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a formation, what it supports and the land fit, each as it is stated and none knowing the others: its side
 * has met the land where it ends, all round, and its earth goes down to it.
 *
 * @param work  the formation
 * @param under the underside of what it supports, in centimetres and over the sea
 * @param land  the land as it lies
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record FittedFormation(Formation work, Area under, Relief land, double datum) {

    private static final double METRE = 100;

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final AreaBed bed = new AreaBed(work, under);
        final Area surface = bed.surface();
        final Rim rim = new Rim(land, datum);
        final double dug = rim.clear(surface.edge(bed.dug()), 1);
        if (dug < 0) {
            problems.add(String.format("where it is dug its side ends %.0f cm under the land", -dug));
        }
        final double banked = rim.clear(surface.edge(bed.banked()), -1);
        if (banked < 0) {
            problems.add(String.format("where it is banked up its side ends %.0f cm over the land", -banked));
        }
        for (final Spot corner : surface.round()) {
            if (rim.over(corner) > work.deep() * METRE) {
                problems.add(String.format("its earth ends %.1f m over the land at %.0f, %.0f", rim.over(corner) / METRE
                        - work.deep(), corner.across() / METRE, corner.along() / METRE));
            }
        }
        return problems;
    }
}
