package melons.innocent.grounds.roads;

import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Formed;
import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.core.Trench;
import melons.innocent.road.sections.Section;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether a section, its groundwork and the land fit, each as it is stated and none knowing the others: the section is
 * set in its groundwork as deep as anything built is, everywhere; the groundwork's sides have met the land where they
 * end, all round; and it is dug no deeper and banked no higher than is done without a tunnel or a bridge.
 *
 * @param section the section
 * @param bed     its groundwork
 * @param land    the land as it lies
 * @param datum   how high over the sea the land's height of nothing is, in centimetres
 */
public record Bedded(Section section, Bed bed, Relief land, double datum) {

    private static final double METRE = 100;
    /** How far the two may be from as they should be, in centimetres. */
    private static final double NEAR = 1;
    /** The deepest it may be dug, and the highest banked, in centimetres. */
    private static final double DEEPEST = 800;
    private static final double HIGHEST = 500;

    /** What is wrong, in words; nothing, where all fits. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        if (!section.name().equals(bed.name())) {
            problems.add("the groundwork of " + bed.name() + " is under " + section.name());
        }
        set(problems);
        final Rim rim = new Rim(land, datum);
        final double dug = rim.over(formed(bed.dug().steep(), bed.dug().out())).stream().min(Double::compare)
                .orElseThrow();
        if (dug < 0) {
            problems.add(String.format("where it is dug its sides end %.0f cm under the land", -dug));
        }
        final Formed banked = formed(-bed.banked().steep(), bed.banked().out());
        final double over = rim.over(banked).stream().max(Double::compare).orElseThrow();
        if (over > 0) {
            problems.add(String.format("where it is banked up its sides end %.0f cm over the land", over));
        }
        if (banked.edge().stream().anyMatch(spot -> spot.up() < bed.foot() * METRE)) {
            problems.add("its sides go down past its foot");
        }
        for (final Spot spot : banked.round()) {
            final double high = rim.over(spot);
            if (high < -DEEPEST || high > HIGHEST) {
                problems.add(String.format("its bed is %.1f m over the land at %.0f, %.0f", high / METRE, spot.across()
                        / METRE, spot.along() / METRE));
            }
        }
        return problems;
    }

    /** That the section is set in it by as much as it is to be, all along both its edges. */
    private void set(final List<String> problems) {
        final Trench top = new Trench(formed(1, 0).bed());
        final Edges edges = new Edges(section);
        for (final List<Spot> side : List.of(edges.left(), edges.right())) {
            for (final Spot own : side) {
                final Spot at = own.plus(edges.begins());
                final double proud = at.up() - top.high(at.across(), at.along());
                if (!(Math.abs(proud - new Pavement().proud()) <= NEAR)) {
                    problems.add(String.format("the road stands %.1f cm over its groundwork at %.0f, %.0f", proud, at
                            .across() / METRE, at.along() / METRE));
                }
            }
        }
    }

    private Formed formed(final double rise, final double out) {
        return new Formed(bed.crosses().stream().map(cross -> cross.left().spot()).toList(), bed.crosses().stream()
                .map(cross -> cross.right().spot()).toList(), rise, out * METRE);
    }
}
