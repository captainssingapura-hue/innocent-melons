package melons.innocent.maps.aotai.road;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Profile.Met;
import melons.innocent.road.sections.making.Rising;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.List;

/**
 * One carriageway from the road's west end to its first ramp, as specified: the corners its left edge goes by, round
 * each as widely as there is room for, and the heights it comes to. Told from the west, whichever way it goes; in
 * metres, and over the sea.
 *
 * @param name      what it is called
 * @param westbound whether it goes west, north of the crest; or east, south of it
 * @param begins    where its left edge is at the west end
 * @param corners   the corners of that, from the west, but for the last
 * @param straight  how far before the ramp the last is: it comes there straight
 * @param heights   the heights it comes to, where its slope changes, but for where it is to be as the ramp has it
 */
public record Carriageway(String name, boolean westbound, Place begins, List<Place> corners, double straight,
                          List<Height> heights) {

    /** How far before a ramp it is as steep as that, in metres. */
    public static final double RUN = 120;
    /** The steepest it is laid, told along its left edge: round a bend its lane may be a little steeper. */
    public static final double STEEPEST = 4.5;
    /** For how much faster than it is driven its changes of slope are made: it tilts into bends besides. */
    private static final double GENTLY = 1.1;
    private static final double METRE = 100;
    private static final double BANKED = 3;
    /** How far round a bend goes that needs no banking. */
    private static final double WIDE = 60_000;
    private static final double BACK = 180;

    /** A place on the map, east and north of its middle. */
    public record Place(double x, double z) {

        Corner corner() {
            return new Corner(x * METRE, z * METRE);
        }
    }

    /** A height it comes to, so far from the west end. */
    public record Height(double along, double up) {
    }

    public Carriageway {
        corners = List.copyOf(corners);
        heights = List.copyOf(heights);
    }

    /** It drawn, the way it goes, between the west end and {@code ramp}. */
    public Trace trace(final Ramp ramp) {
        return drawn(ramp, flat -> new Profile(GENTLY * RidgeRoad.ALONG.speed(), STEEPEST + 0.3).through(met(ramp, flat
                .length())));
    }

    /** It as if it were level all along: for how long it is, and where it goes. */
    public Trace flat(final Ramp ramp) {
        return drawn(ramp, flat -> List.of());
    }

    private Trace drawn(final Ramp ramp, final Rising rising) {
        final End there = ramp.westward(westbound);
        final List<Corner> line = new ArrayList<>(corners.stream().map(Place::corner).toList());
        final double way = StrictMath.toRadians(there.at().heading());
        final double before = westbound ? straight * METRE : -straight * METRE;
        line.add(new Corner(there.at().x() + before * StrictMath.sin(way), there.at().z() + before
                * StrictMath.cos(way)));
        final double heads = begins.corner().heading(line.getFirst()) + (westbound ? BACK : 0);
        final End here = new End(new Pose(begins.x() * METRE, begins.z() * METRE, heights.getFirst().up() * METRE,
                heads), new Grade((heights.get(1).up() - heights.get(0).up()) / (heights.get(1).along() - heights.get(0)
                        .along()) * (westbound ? -100 : 100)), new Crossfall(Ramp.CAMBER), new Curvature(0),
                                Ramp.LANES);
        return new Drawn(name, westbound ? there : here, westbound ? here : there, westbound ? line.reversed() : line,
                0, 0, 0, RidgeRoad.ALONG.speed(), Ramp.CAMBER, BANKED, WIDE).trace(rising);
    }

    /** The heights it comes to the way it goes, those by the ramp among them, {@code length} being how long it is. */
    private List<Met> met(final Ramp ramp, final double length) {
        final double run = RUN * METRE;
        final double up = ramp.west() * METRE;
        final double rises = (westbound ? -1 : 1) * ramp.slope(westbound) / 100;
        final List<Met> met = new ArrayList<>(heights.stream().map(height -> new Met(height.along() * METRE, height.up()
                * METRE)).toList());
        met.add(new Met(length - run, up - rises * run));
        met.add(new Met(length, up));
        return westbound ? met.reversed().stream().map(one -> new Met(length - one.along(), one.up())).toList() : met;
    }
}
