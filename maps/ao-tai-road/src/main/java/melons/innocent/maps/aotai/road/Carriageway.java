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
import java.util.Optional;

/**
 * One carriageway along a stretch of the mountain, as specified: the corners its left edge goes by, round each as
 * widely as there is room for, and the heights it comes to. It ends to the east at a ramp, or where the road turns
 * back, and begins at one to the west or where the road does. Told from the west, whichever way it goes; in metres, and
 * over the sea.
 *
 * @param name      what it is called
 * @param westbound whether it goes west, north of the crest; or east, south of it
 * @param begins    where its left edge is at the west end, if the road begins there and no ramp is
 * @param after     how far from the ramp to the west its first corner is: it goes straight from there
 * @param corners   the corners of its left edge, from the west, but for those straight from the ramps
 * @param before    how far before the ramp to the east the last is: it comes there straight
 * @param heights   the heights it comes to, where its slope changes, but for where it is to be as the ramps have it
 */
public record Carriageway(String name, boolean westbound, Optional<Place> begins, double after, List<Place> corners,
                          double before, List<Height> heights) {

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
    private static final double PERCENT = 100;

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

    /** It drawn, the way it goes, between {@code west}, if there is a ramp there, and {@code east}. */
    public Trace trace(final Optional<Joining> west, final Landing east) {
        return drawn(west, east, flat -> new Profile(GENTLY * RidgeRoad.ALONG.speed(), STEEPEST + 0.3).through(met(west,
                east, flat.length())));
    }

    /** It as if it were level all along: for how long it is, and where it goes. */
    public Trace flat(final Optional<Joining> west, final Landing east) {
        return drawn(west, east, flat -> List.of());
    }

    private Trace drawn(final Optional<Joining> west, final Landing east, final Rising rising) {
        final List<Corner> line = new ArrayList<>(corners.stream().map(Place::corner).toList());
        final End there = east.westward(westbound);
        line.add(on(there, -before));
        final Optional<End> ramp = west.map(one -> one.eastward(westbound));
        ramp.ifPresent(end -> line.addFirst(on(end, after)));
        final End here = ramp.orElseGet(() -> open(line.getFirst()));
        return new Drawn(name, westbound ? there : here, westbound ? here : there, westbound ? line.reversed() : line,
                0, 0, 0, RidgeRoad.ALONG.speed(), Ramp.CAMBER, BANKED, WIDE).trace(rising);
    }

    /** A place so many metres on eastward from {@code end}, along the line that heads or comes by. */
    private Corner on(final End end, final double metres) {
        final double way = StrictMath.toRadians(end.at().heading());
        final double far = (westbound ? -metres : metres) * METRE;
        return new Corner(end.at().x() + far * StrictMath.sin(way), end.at().z() + far * StrictMath.cos(way));
    }

    /** Its end where the road begins, {@code next} being the first corner from there. */
    private End open(final Corner next) {
        final Corner at = begins.orElseThrow(() -> new IllegalStateException(name + " begins neither at a ramp nor"
                + " anywhere said")).corner();
        final double rises = (heights.get(1).up() - heights.get(0).up()) / (heights.get(1).along() - heights.get(0)
                .along());
        return new End(new Pose(at.x(), at.z(), heights.getFirst().up() * METRE, at.heading(next) + (westbound ? BACK
                : 0)), new Grade(rises * (westbound ? -PERCENT : PERCENT)), new Crossfall(Ramp.CAMBER), new
                        Curvature(0),
                new RidgeStandard().lanes());
    }

    /** The heights it comes to the way it goes, those by the ramps among them, {@code length} being how long it is. */
    private List<Met> met(final Optional<Joining> west, final Landing east, final double length) {
        final double run = RUN * METRE;
        final List<Met> met = new ArrayList<>(heights.stream().map(height -> new Met(height.along() * METRE, height.up()
                * METRE)).toList());
        west.ifPresent(ramp -> {
            met.addFirst(new Met(run, ramp.east(westbound) * METRE + ramp.risesEast(westbound) * run));
            met.addFirst(new Met(0, ramp.east(westbound) * METRE));
        });
        met.add(new Met(length - run, east.west(westbound) * METRE - east.rises(westbound) * run));
        met.add(new Met(length, east.west(westbound) * METRE));
        return westbound ? met.reversed().stream().map(one -> new Met(length - one.along(), one.up())).toList() : met;
    }
}
