package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import melons.innocent.core.driving.Sampled;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;

/**
 * A road as it states itself under a machine, from its sections' own specifications and nothing else: each section
 * gone through, in order, told across about a metre apart, by the lane that goes on into the one that is wanted next,
 * the other way round where it is gone against its traffic. Nothing is asked of the land.
 *
 * @param map    the roads
 * @param course the sections gone through, one after another
 * @param datum  how high the land's height of nothing is as the roads are told, in centimetres
 */
public record Stated(MapWorks map, MapWorks.Course course, double datum) {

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

        /** The section that is gone through so far along; the last, at its end. */
        public Leg at(final double along) {
            return legs.stream().filter(leg -> along <= leg.to()).findFirst().orElse(legs.getLast());
        }
    }

    /** It, read once. */
    public Read read() {
        final List<Way> ways = new LanesKept(map, course).ways();
        final Through through = new Through(map, datum);
        final List<Eased.Gone> gone = new ArrayList<>();
        for (int k = 0; k < ways.size(); k++) {
            gone.add(through.gone(course, k, ways.get(k)));
        }
        final List<List<Place>> eased = new Eased(gone).places();
        final List<Leg> legs = new ArrayList<>();
        double from = 0;
        Place before = eased.getFirst().getFirst();
        for (int k = 0; k < eased.size(); k++) {
            double to = from;
            for (final Place place : eased.get(k)) {
                to += place.off(before);
                before = place;
            }
            final MapWorks.Course.Step step = course.steps().get(k);
            final Works works = map.works().get(step.section());
            legs.add(new Leg(step.section(), from, to, step.comes().equals(Way.AGAINST), works.length(step.comes(),
                    step.goes()) / METRE));
            from = to;
        }
        return new Read(new Sampled(eased.stream().flatMap(List::stream).map(Place::across).toList()), List.copyOf(
                legs));
    }
}
