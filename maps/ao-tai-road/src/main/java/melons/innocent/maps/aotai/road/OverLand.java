package melons.innocent.maps.aotai.road;

import melons.innocent.grounds.core.Relief;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * What tells how a carriageway lies over the land: from the road's specification and from the land, neither of which
 * knows of the other.
 *
 * @param land  the land
 * @param datum how high over the sea its height of nothing is, in centimetres
 */
public record OverLand(Relief land, double datum) {

    private static final double METRE = 100;
    private static final double APART = 1_000;
    /** Places nearer each other than this, where one section goes on from another, are one. */
    private static final double SAME = 1;

    /** How a carriageway called {@code name} lies, gone along {@code road} one after another. */
    public Deck deck(final String name, final List<Trace> road) {
        final List<Deck.Stop> stops = new ArrayList<>();
        double gone = 0;
        for (final Owned one : road.stream().flatMap(trace -> trace.cut(List.of(), new Owned.Owner.OfRoad(
                RidgeRoads.NAME)).sections().stream()).toList()) {
            for (final Pose at : one.section().works().path(new Way(Way.MAIN, 1, Way.MAIN, 1), APART)) {
                final double x = at.x() / METRE;
                final double z = at.z() / METRE;
                final double on = stops.isEmpty() ? 0 : Math.hypot(x - stops.getLast().x(), z - stops.getLast().z());
                if (stops.isEmpty() || on >= SAME) {
                    gone += on;
                    stops.add(new Deck.Stop(gone, x, z, at.up() / METRE, (land.high(at.x(), at.z()) + datum) / METRE));
                }
            }
        }
        return new Deck(name, stops);
    }
}
