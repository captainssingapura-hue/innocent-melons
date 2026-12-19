package melons.innocent.grounds.works;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.towers.core.Glue;

import java.util.ArrayList;
import java.util.List;

/**
 * Whether every building of a site is joined to its groundwork as it is to be, and to nothing else: set in it by the
 * {@link Glue} and no deeper, in no other's, and no groundwork in another.
 */
public record Joined(Sited sited) {

    private static final double NEAR = 0.01;

    /** What is wrong, in words; nothing, where all are joined so. */
    public List<String> problems() {
        final List<String> problems = new ArrayList<>();
        final List<Sited.Plot> borne = sited.plots().stream().filter(plot -> plot.filled().isPresent()).toList();
        for (final Sited.Plot plot : borne) {
            final List<Bounds> parts = parts(plot);
            final double lowest = parts.stream().mapToDouble(part -> part.least().up()).min().orElseThrow()
                    - plot.site().foot();
            if (Math.abs(lowest + new Glue().thick()) > NEAR) {
                problems.add(plot.name() + " goes " + -lowest + " cm into its groundwork");
            }
            for (final Sited.Plot other : borne) {
                if (!other.equals(plot) && parts.stream().anyMatch(part -> sited.work(other).put().stream().anyMatch(
                        one -> common(part, one.bounds())))) {
                    problems.add(plot.name() + " is in " + other.work());
                }
                if (other.name().compareTo(plot.name()) > 0 && common(block(plot), block(other))) {
                    problems.add(plot.work() + " is in " + other.work());
                }
            }
        }
        return problems;
    }

    /** The boxes of a building's parts, in the land's frame. */
    private List<Bounds> parts(final Sited.Plot plot) {
        final Umbrella whole = sited.stands().stream().filter(stand -> stand.matrix().stood().contains(plot.stood()))
                .findFirst().orElseThrow().umbrella(plot.stood());
        return whole.parts(whole.bounds()).stream().map(name -> onTheLand(plot, whole.part(name).round())).toList();
    }

    private Bounds block(final Sited.Plot plot) {
        return onTheLand(plot, sited.block(plot));
    }

    private Bounds onTheLand(final Sited.Plot plot, final Bounds box) {
        final Spot at = new Spot(plot.site().across(), plot.site().foot(), plot.site().along());
        return new Bounds(box.least().plus(at), box.most().plus(at));
    }

    /** Whether two boxes have any room in common, more than a hair. */
    private boolean common(final Bounds one, final Bounds other) {
        return Math.min(one.most().across(), other.most().across()) - Math.max(one.least().across(), other.least()
                .across()) > NEAR && Math.min(one.most().up(), other.most().up()) - Math.max(one.least().up(), other
                        .least().up()) > NEAR && Math.min(one.most().along(), other.most().along()) - Math.max(one
                                .least().along(), other.least().along()) > NEAR;
    }
}
