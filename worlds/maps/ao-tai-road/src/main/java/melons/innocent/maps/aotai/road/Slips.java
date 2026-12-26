package melons.innocent.maps.aotai.road;

import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Design;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.BothWays;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.ForkSection;
import melons.innocent.road.sections.ForkWorks;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Run;
import melons.innocent.road.sections.Step;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.making.Drawn;
import melons.innocent.road.sections.making.Profile;
import melons.innocent.road.sections.making.Trace;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;

/**
 * Where a road to a lake leaves a road for both ways that winds up the mountain's side, by slips on its downhill side
 * alone: who comes down turns off to the right at one fork, and who comes from the lake joins them again at another
 * further down. Who goes up goes on past both, and turns back at the road's end. The slip off goes round to the right
 * to where the road to the lake begins; the slip on comes from there, from that road's other way. Each fork lies
 * where the winding road does not change or changes evenly, between two places where it begins to change otherwise: the
 * nearest to those it is said to be between. It is told the way who comes down goes. In centimetres.
 *
 * @param road  the winding road's first leg, as it is drawn, told up it
 * @param on    how far along that the fork where the slip comes on begins
 * @param onTo  and ends
 * @param off   how far along it the one where the slip goes off begins
 * @param offTo and ends
 * @param round how far round the slip off goes, along its middle
 * @param heads which way it heads where it ends, in degrees
 */
record Slips(Trace road, double on, double onTo, double off, double offTo, double round, double heads) {

    /** The forks' noses: how far apart the two roads' edges are there. */
    private static final double NOSE = 100;
    /** How fast the slips are driven, in km/h; how far they bank round, in percent. */
    private static final double SPEED = RidgeRoad.SLIP.speed();
    private static final double TURNED = 5;
    private static final double BANKED = 2;
    private static final double WIDE = 15_000;
    /** How far straight the slip off goes on, where it has come round; how far either end it is as steep as there. */
    private static final double TAIL = 1_000;
    private static final double RUN = 1_500;
    private static final double EASY = 1.02;
    /** How long the slip on is eased into the bend its fork's branch has. */
    private static final double ENDED = 1_600;
    /** How far straight on from either end the slip on turns. */
    private static final double SWUNG = 2_500;
    private static final double ROUND = 360;
    private static final double STEEPEST = 8;
    private static final double PERCENT = 100;
    /** How steeply the slip off goes down round its curve, in percent. */
    private static final double DOWN = 6;

    /** How far from it a place it is said to be at may be from where the winding road begins to change otherwise. */
    private static final double NEAR = 100;

    /** The winding road up to the fork where the slip comes on, all across it. */
    PlainSection before(final String name) {
        return part(name, 0, knot(on));
    }

    /** And between the two forks. */
    PlainSection between(final String name) {
        return part(name, knot(onTo), knot(off));
    }

    /** Where the winding road begins to change otherwise nearest to {@code near}: if none is near it, it is wrong. */
    private double knot(final double near) {
        final Line line = road.whole().line();
        double best = road.length();
        for (final List<Step> steps : List.of(line.bends(), line.slopes(), line.falls())) {
            double gone = 0;
            for (final Step step : steps) {
                gone += step.length();
                best = Math.abs(gone - near) < Math.abs(best - near) ? gone : best;
            }
        }
        if (Math.abs(best - near) > NEAR) {
            throw new IllegalArgumentException("the winding road does not begin to change otherwise near "
                    + near / 100 + " m along it");
        }
        return best;
    }

    /** The fork where who comes down turns off, the slip leaving it on the right. */
    ForkSection leaving(final String name) {
        return fork(name, ForkSection.Kind.PARTING, knot(off), knot(offTo), new RidgeStandard().sideShared().ahead());
    }

    /** And the one where who comes from the lake joins them. */
    ForkSection joining(final String name) {
        return fork(name, ForkSection.Kind.JOINING, knot(on), knot(onTo), new RidgeStandard().sideShared().against());
    }

    private ForkSection fork(final String name, final ForkSection.Kind kind, final double begins, final double ends,
                             final Lanes branch) {
        final End top = whole(ends).reversed();
        final End bottom = whole(begins).reversed();
        // its run along the downhill way's left edge: on a curve as much longer than the winding road's as it is round
        final double bend = whole(ends).bend().value();
        final double length = (ends - begins) * (bend == 0 ? 1 : -bend / top.bend().value());
        final Run run = new Run(length, bottom.bend(), bottom.slope(), bottom.fall());
        final ForkSection laid = new ForkSection(name, kind, top, run, top.lanes(), Side.RIGHT, branch, bottom.fall(),
                NOSE).shared(new RidgeStandard().shared());
        // its branch banked at the nose as the winding road lies across it there, so that it falls on from it evenly
        final ForkWorks works = (ForkWorks) laid.works();
        final End nose = works.branch();
        final End road = kind == ForkSection.Kind.PARTING ? works.out() : works.in();
        final Pose right = nose.across(nose.lanes().width());
        final double fall = (road.height(nose.at().x(), nose.at().z()) - road.height(right.x(), right.z())) / nose
                .lanes().width() * PERCENT;
        return new ForkSection(name, kind, top, run, top.lanes(), Side.RIGHT, branch, new Crossfall(fall), NOSE)
                .shared(new RidgeStandard().shared());
    }

    /** The slip off: from the fork, round to the right, and straight on a little to where the road to the lake is. */
    Trace slipOff(final String name) {
        final End from = ((ForkWorks) leaving("the fork").works()).branch();
        final double width = from.lanes().width();
        final double bend = 1 / (round + width / 2);
        final double into = eased(from.bend().value(), bend, width);
        final double out = eased(bend, 0, width);
        final double turn = StrictMath.toRadians(((heads - from.at().heading()) % ROUND + ROUND) % ROUND);
        final double arc = (turn - (from.bend().value() + bend) / 2 * into - bend / 2 * out) / bend;
        if (arc < 0) {
            throw new IllegalArgumentException(name + " turns too little to go round " + round / 100 + " m");
        }
        final List<Step> bends = List.of(new Step(into, bend), new Step(arc, bend), new Step(out, 0), new Step(TAIL,
                0));
        final List<Step> falls = List.of(new Step(into, TURNED), new Step(arc, TURNED), new Step(out, Ramp.CAMBER),
                new Step(TAIL, Ramp.CAMBER));
        final Trace flat = new Trace(name, from, Side.RIGHT, bends, List.of(), falls);
        final double length = flat.length();
        final double up = from.at().up();
        final double rises = from.slope().percent();
        // as steep as the fork at first, then down round the curve, and level where it comes to the road to the lake
        final double down = up + RUN * rises / PERCENT - (length - 2 * RUN) * DOWN / PERCENT;
        final List<Step> slopes = new Profile(SPEED, STEEPEST).through(List.of(new Profile.Met(0, up), new Profile
                .Met(RUN, up + RUN * rises / PERCENT), new Profile.Met(length - RUN, down), new Profile.Met(length,
                        down)));
        return new Trace(name, from, Side.RIGHT, bends, new Slice(slopes, rises).between(0, length), falls);
    }

    private double eased(final double one, final double other, final double width) {
        return EASY * new melons.innocent.road.core.Spiral(new Curvature(Math.min(one, other)), new Curvature(Math
                .max(one, other))).length(new Design(SPEED, width));
    }

    /** Where the road to the lake begins, all across it: its way up beside where the slip off comes to. */
    End begins(final String name) {
        final End came = slipOff(name).whole().works().out(Way.MAIN);
        final BothWays ways = new RidgeStandard().sideShared();
        final Pose left = came.across(-(ways.against().width() + ways.apart()));
        return new End(left, came.slope(), came.fall(), came.bend(), new RidgeStandard().sideRoad());
    }

    /** The slip on: from the road to the lake's way down, straight a little, across, and into the fork further down. */
    Trace slipOn(final String name, final End begins) {
        final BothWays ways = new RidgeStandard().sideShared();
        final End from = new End(begins.at(), begins.slope(), begins.fall(), begins.bend(), ways.against().reversed())
                .reversed();
        final End to = ((ForkWorks) joining("the fork").works()).branch();
        final Drawn drawn = new Drawn(name, from, to, List.of(), 0, 0, ENDED, SPEED, Ramp.CAMBER, BANKED, WIDE)
                .swung(SWUNG);
        final double length = drawn.trace(road -> List.of()).length();
        final double first = from.at().up();
        final double last = to.at().up();
        final List<Step> slopes = new Profile(SPEED, STEEPEST).through(List.of(new Profile.Met(0, first), new Profile
                .Met(RUN, first + RUN * from.slope().percent() / PERCENT), new Profile.Met(length - RUN, last - RUN * to
                        .slope().percent() / PERCENT), new Profile.Met(length, last)));
        return drawn.trace(road -> new Slice(slopes, from.slope().percent()).between(0, road.length()));
    }

    /** The winding road where it is so far along, all across it, told up it. */
    End whole(final double along) {
        return part("up to there", 0, along).works().out(Way.MAIN);
    }

    private PlainSection part(final String name, final double begins, final double ends) {
        final Line line = road.whole().line();
        final End start = road.from();
        final End from = begins == 0 ? start : whole(begins);
        return new PlainSection(name, from, new Line(said(line.bends(), start.bend().value(), begins, ends), said(
                line.slopes(), start.slope().percent(), begins, ends), said(line.falls(), start.fall().percent(),
                        begins, ends)), road.whole().along(), start.lanes());
    }

    /** What {@code steps} say from the one place to the other: as they last said, where they say nothing more. */
    private List<Step> said(final List<Step> steps, final double first, final double begins, final double ends) {
        final List<Step> all = new ArrayList<>(steps);
        double told = 0;
        for (final Step step : steps) {
            told += step.length();
        }
        if (told < road.length()) {
            all.add(new Step(road.length() - told, steps.isEmpty() ? first : steps.getLast().to()));
        }
        return new Slice(all, first).between(begins, ends);
    }
}
