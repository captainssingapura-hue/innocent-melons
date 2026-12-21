package melons.innocent.demos.aotai.ride;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import melons.innocent.core.driving.Across;
import melons.innocent.core.driving.Sampled;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;

/**
 * A road as it states itself under a machine, from its sections' own specifications and nothing else: each section
 * gone through, in order, told across a metre apart by its own edges and by the middle of the rightmost lane it is gone
 * by, the other way round where it is gone against its traffic. Nothing is probed and nothing is asked of the land.
 *
 * @param map    the roads
 * @param course the sections gone through, one after another
 * @param datum  how high over the sea the land's height of nothing is, in centimetres
 */
public record Stated(MapWorks map, MapWorks.Course course, double datum) {

    private static final double APART = 100;
    private static final double METRE = 100;

    /**
     * A section gone through: what it is called, how far along the road it begins and ends, in metres, and whether
     * it is gone against the way it is told.
     *
     * @param section what it is called
     * @param from    how far along the road it begins
     * @param to      and ends
     * @param against whether it is gone the other way from how it is told
     * @param length  how long it is as it is told, along its edge, in metres
     */
    public record Leg(String section, double from, double to, boolean against, double length) {

        /** How far along the section, as it is told, a place {@code along} the road is. */
        public double within(final double along) {
            final double share = Math.clamp((along - from) / (to - from), 0, 1);
            return (against ? 1 - share : share) * length;
        }
    }

    /**
     * The road read: as it states itself under a machine, and each section gone through, where it is along it.
     *
     * @param sampled it, as it states itself
     * @param legs    each section gone through
     */
    public record Read(Sampled sampled, List<Leg> legs) {
    }

    /** It, read once. */
    public Read read() {
        final List<Across> all = new ArrayList<>();
        final List<Leg> legs = new ArrayList<>();
        double from = 0;
        for (final MapWorks.Course.Step step : course.steps()) {
            final List<Across> across = told(step);
            all.addAll(across);
            double gone = 0;
            for (int k = 1; k < across.size(); k++) {
                gone += Math.hypot(middle(across.get(k), true) - middle(across.get(k - 1), true), middle(across.get(k),
                        false) - middle(across.get(k - 1), false));
            }
            final Works works = map.works().get(step.section());
            legs.add(new Leg(step.section(), from, from + gone, step.comes().equals(Way.AGAINST), works.length(step
                    .comes(), step.goes()) / METRE));
            from += gone;
        }
        return new Read(new Sampled(all), List.copyOf(legs));
    }

    private double middle(final Across one, final boolean x) {
        return x ? (one.leftX() + one.rightX()) / 2 : (one.leftZ() + one.rightZ()) / 2;
    }

    /** One section, told across a metre apart, the way it is gone. */
    private List<Across> told(final MapWorks.Course.Step step) {
        if (!(map.works().get(step.section()) instanceof PlainWorks works)) {
            throw new IllegalArgumentException(step.section() + " is no section with two ends, which is all a machine"
                    + " is kept on so far");
        }
        final boolean against = step.comes().equals(Way.AGAINST);
        final Way way = works.ways().stream().filter(one -> one.comes().equals(step.comes()) && one.goes().equals(step
                .goes())).max(Comparator.comparingInt(Way::in)).orElseThrow();
        final List<List<Pose>> sides = works.sides(APART);
        final List<Pose> left = against ? sides.get(1).reversed() : sides.get(0);
        final List<Pose> right = against ? sides.get(0).reversed() : sides.get(1);
        final List<Pose> line = works.path(way, APART);
        final List<Across> told = new ArrayList<>();
        for (int k = 0; k < left.size(); k++) {
            final Pose l = left.get(k);
            final Pose r = right.get(k);
            final Pose m = line.get(Math.min(k, line.size() - 1));
            told.add(new Across(l.x() / METRE, l.z() / METRE, (l.up() - datum) / METRE, r.x() / METRE, r.z() / METRE,
                    (r.up() - datum) / METRE, m.x() / METRE, m.z() / METRE));
        }
        return told;
    }
}
