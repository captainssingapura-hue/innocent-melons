package melons.innocent.grounds.works.under;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Strip;
import melons.innocent.grounds.core.Trench;
import melons.innocent.towers.core.Glue;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether an earthwork, what it supports and the land fit, each as it is stated and none knowing the others: what it
 * supports is set into it as deep as anything built is, which is sure to be where its surface is had from that, and is
 * looked at where it is stated; its sides have met the land where they end, all round; its earth goes down to the land;
 * and it is dug no deeper and banked no higher than is done without a tunnel or a bridge.
 *
 * @param work  the earthwork
 * @param under the underside of each thing it supports, in centimetres and over the sea
 * @param land  the land as it lies
 * @param datum how high over the sea the land's height of nothing is, in centimetres
 */
public record Fitted(Earthwork work, List<Strip> under, Relief land, double datum) {

    private static final double METRE = 100;
    /** How far something may be from where it should be, in centimetres. */
    private static final double NEAR = 1;
    /** The deepest it may be dug, and the highest banked, in centimetres. */
    private static final double DEEPEST = 800;
    private static final double HIGHEST = 500;

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final Strip bed = new Bed(work, under).strip();
        final Rim rim = new Rim(land, datum);
        final Sided sided = new Sided(work);
        final double dug = rim.clear(sided.dug(bed), 1);
        if (dug < 0) {
            problems.add(String.format("where it is dug its sides end %.0f cm under the land", -dug));
        }
        final double banked = rim.clear(sided.banked(bed), -1);
        if (banked < 0) {
            problems.add(String.format("where it is banked up its sides end %.0f cm over the land", -banked));
        }
        for (final Spot corner : bed.round()) {
            final double high = rim.over(corner);
            final String where = String.format("at %.0f, %.0f", corner.across() / METRE, corner.along() / METRE);
            if (high < -DEEPEST || high > HIGHEST) {
                problems.add(String.format("its surface is %.1f m over the land %s", high / METRE, where));
            }
            if (high > work.deep() * METRE) {
                problems.add(String.format("its earth ends %.1f m over the land %s", high / METRE - work.deep(),
                        where));
            }
        }
        set(bed, problems);
        return problems;
    }

    /** That all it supports is set into it by as much as it is to be, all along both edges. */
    private void set(final Strip bed, final List<String> problems) {
        final Trench surface = new Trench(bed.flats());
        for (int k = 0; k < under.size(); k++) {
            for (final Spot corner : under.get(k).round()) {
                final double in = surface.high(corner.across(), corner.along()) - corner.up();
                if (!(Math.abs(in - new Glue().thick()) <= NEAR)) {
                    problems.add(String.format("%s is %.1f cm into it at %.0f, %.0f", work.supports().get(k).name(), in,
                            corner.across() / METRE, corner.along() / METRE));
                }
            }
        }
    }
}
