package melons.innocent.maps.aotai.road;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.core.Spiral;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.making.Corner;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Rising;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * The road as it winds up the mountain's side, in long legs with a hairpin between each and the next: both carriageways
 * go up it as one road, having come together before it, and part again after it. Told eastward along its left edge; in
 * metres, and over the sea.
 *
 * @param from     where it begins
 * @param legs     its legs, one after another
 * @param hairpins the hairpins, each after the leg of its number
 * @param to       where it ends
 * @param heights  the heights it comes to between, where its slope changes
 */
public record Winding(Stand from, List<Leg> legs, List<Hairpin> hairpins, Stand to, List<Carriageway.Height> heights)
        implements Joining {

    private static final double METRE = 100;
    private static final double PERCENT = 100;
    /** How far a bend is banked, in percent, and a hairpin. */
    private static final double BANKED = 2;
    private static final double TURNED = 5;
    /** For how much faster than it is driven its changes of slope are made, and how steep it may be along its edge. */
    private static final double GENTLY = 1.5;
    private static final double STEEPEST = 8;
    private static final double EASY = 1.02;
    /** How far round a bend goes that needs no banking, in centimetres. */
    private static final double WIDE = 30_000;
    /** How far by either end it is as steep as that, in metres. */
    private static final double RUN = 40;

    /** An end of it: where its left edge is, which way it goes, how high, and how steeply it rises, in percent. */
    public record Stand(double x, double z, double way, double up, double rises) {

        private End end(final double slope, final double high) {
            return new End(new Pose(x * METRE, z * METRE, high, way), new Grade(slope), new Crossfall(Ramp.CAMBER),
                    new Curvature(0), new RidgeStandard().bothWays());
        }
    }

    /** From one hairpin to the next: straight so far, by so many corners, and straight again so far before the end. */
    public record Leg(double after, List<Carriageway.Place> corners, double before) {

        public Leg {
            corners = List.copyOf(corners);
        }
    }

    /**
     * A hairpin.
     *
     * @param x      where its left edge begins it, east
     * @param z      and north
     * @param way    which way the road comes to it
     * @param radius how far round the middle of the road goes
     * @param turn   how far it turns in all, in degrees, to the right as it is more
     */
    public record Hairpin(double x, double z, double way, double radius, double turn) {

        /** How far round its left edge goes, in centimetres. */
        private double edge() {
            return radius * METRE + Math.signum(turn) * new RidgeStandard().bothWays().width() / 2;
        }

        /** How long it is eased into its bend, told along its left edge: as that asks and the middle of the road. */
        private double eased() {
            final double middle = radius * METRE;
            return EASY * Math.max(eased(edge()), eased(middle) * edge() / middle);
        }

        private double eased(final double round) {
            return new Spiral(new Curvature(0), new Curvature(1 / round)).length(new Design(RidgeRoad.HAIRPIN.speed(),
                    new RidgeStandard().bothWays().width()));
        }

        /** It from {@code in}: eased into the one bend, round, and out of it again. */
        private Trace trace(final String name, final End in, final Rising rising) {
            final double bend = Math.signum(turn) / edge();
            final double round = StrictMath.toRadians(Math.abs(turn)) * edge() - eased();
            final double bank = Math.signum(turn) * TURNED;
            final List<Step> bends = List.of(new Step(eased(), bend), new Step(round, bend), new Step(eased(), 0));
            final List<Step> falls = List.of(new Step(eased(), bank), new Step(round, bank), new Step(eased(),
                    Ramp.CAMBER));
            final Trace flat = new Trace(name, in, Side.RIGHT, bends, List.of(), falls);
            return new Trace(name, in, Side.RIGHT, bends, rising.slopes(flat), falls);
        }
    }

    public Winding {
        legs = List.copyOf(legs);
        hairpins = List.copyOf(hairpins);
        heights = List.copyOf(heights);
        if (legs.size() != hairpins.size() + 1) {
            throw new IllegalArgumentException("a hairpin between each leg and the next: " + legs.size() + " legs, "
                    + hairpins.size() + " hairpins");
        }
    }

    @Override
    public double way() {
        return from.way();
    }

    @Override
    public double wayEast() {
        return to.way();
    }

    @Override
    public boolean together() {
        return true;
    }

    /** Its pieces eastward, each called after {@code name}: a leg, a hairpin, and so on by turns. */
    public List<Trace> traces(final String name) {
        final double length = flat(name).stream().mapToDouble(Trace::length).sum();
        final List<Step> slopes = new Profile(GENTLY * RidgeRoad.CLIMBING.speed(), STEEPEST).through(met(length));
        return pieces(name, (gone, road) -> new Slice(slopes, from.rises()).between(gone, gone + road.length()));
    }

    /** Those as if they were level all along: for how long they are, and where they go. */
    public List<Trace> flat(final String name) {
        return pieces(name, (gone, road) -> List.of());
    }

    /** What says how a piece rises that begins so far along. */
    private interface Rises {

        List<Step> along(double gone, Trace road);
    }

    private List<Trace> pieces(final String name, final Rises rises) {
        final List<Trace> pieces = new ArrayList<>();
        double gone = 0;
        End at = from.end(from.rises(), from.up() * METRE);
        for (int k = 0; k < legs.size(); k++) {
            final double begun = gone;
            final Leg leg = legs.get(k);
            final Stand next = k < hairpins.size() ? new Stand(hairpins.get(k).x(), hairpins.get(k).z(), hairpins.get(k)
                    .way(), 0, 0) : to;
            final End there = next.end(0, 0);
            final List<Corner> corners = new ArrayList<>(List.of(on(at, leg.after())));
            leg.corners().forEach(corner -> corners.add(corner.corner()));
            corners.add(on(there, -leg.before()));
            final Trace up = new Drawn(name + " leg " + (k + 1), at, there, corners, 0, 0, 0, RidgeRoad.CLIMBING
                    .speed(), Ramp.CAMBER, BANKED, WIDE).trace(road -> rises.along(begun, road));
            pieces.add(up);
            gone += up.length();
            at = out(up);
            if (k < hairpins.size()) {
                final double turned = gone;
                final Trace round = hairpins.get(k).trace(name + " hairpin " + (k + 1), at, road -> rises.along(turned,
                        road));
                pieces.add(round);
                gone += round.length();
                at = out(round);
            }
        }
        return pieces;
    }

    private End out(final Trace piece) {
        return piece.whole().works().out(Way.MAIN);
    }

    private Corner on(final End end, final double metres) {
        final double way = StrictMath.toRadians(end.at().heading());
        return new Corner(end.at().x() + metres * METRE * StrictMath.sin(way), end.at().z() + metres * METRE
                * StrictMath.cos(way));
    }

    private List<Profile.Met> met(final double length) {
        final List<Profile.Met> met = new ArrayList<>(List.of(new Profile.Met(0, from.up() * METRE), new Profile.Met(RUN
                * METRE, (from.up() + RUN * from.rises() / PERCENT) * METRE)));
        heights.forEach(height -> met.add(new Profile.Met(height.along() * METRE, height.up() * METRE)));
        met.add(new Profile.Met(length - RUN * METRE, (to.up() - RUN * to.rises() / PERCENT) * METRE));
        met.add(new Profile.Met(length, to.up() * METRE));
        return met;
    }

    @Override
    public End westward(final boolean westbound) {
        return new Together(from.end(from.rises(), from.up() * METRE)).beside(westbound);
    }

    @Override
    public End eastward(final boolean westbound) {
        return new Together(to.end(to.rises(), to.up() * METRE)).beside(westbound);
    }

    @Override
    public double west(final boolean westbound) {
        return westward(westbound).at().up() / METRE;
    }

    @Override
    public double east(final boolean westbound) {
        return eastward(westbound).at().up() / METRE;
    }

    @Override
    public double rises(final boolean westbound) {
        return from.rises() / PERCENT;
    }

    @Override
    public double risesEast(final boolean westbound) {
        return to.rises() / PERCENT;
    }
}
