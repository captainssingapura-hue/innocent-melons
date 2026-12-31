package melons.innocent.grounds.roads.finding;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.core.Crossfall;
import melons.innocent.road.core.Curvature;
import melons.innocent.road.core.Grade;
import melons.innocent.road.sections.End;
import melons.innocent.road.sections.Lanes;
import melons.innocent.road.sections.Line;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.Step;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.tracing.Beside;
import melons.innocent.road.tracing.Loop;
import melons.innocent.road.tracing.LoopRise;
import melons.innocent.road.tracing.LoopTracer;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;

/**
 * Proposes a road that comes round to where it began, to be written down: out of its middle as a map has it, and the
 * land. Its line is found first, straights and curves as few as will do; then how it rises, on the land with slopes as
 * long as will do; and it falls across all to one side, inward in every bend. All of it is one section, to be divided
 * by what is to be under it.
 *
 * @param line   what makes its line of the map's
 * @param rise   and its slopes of the land's heights
 * @param lanes  what lies across it
 * @param camber how it falls across, to the one side or the other, in percent
 * @param over   how long it takes to turn over from the one to the other, in centimetres
 */
public record RoundRoad(LoopTracer line, LoopRise rise, Lanes lanes, double camber, double over) implements Scalar {

    /** How far apart along it the land is looked at, in centimetres. */
    private static final double APART = 500;
    private static final double PERCENT = 100;

    /** How high the land is at a place on the map, over whatever the road's heights are told over. */
    public interface Land {
        double high(double x, double z);
    }

    /** The road called {@code name} that has {@code middle}, on {@code land}. */
    public PlainSection road(final String name, final Trace middle, final Land land) {
        final double half = lanes.width() / 2;
        final Loop loop = line.traced(new Beside(middle).left(half));
        final Turning turning = new Turning(loop, camber, over);
        final double[] heights = loop.places((int) Math.round(loop.length() / APART)).stream().mapToDouble(at -> land
                .high(at.x() + half * Math.cos(at.heading()), at.z() - half * Math.sin(at.heading())) + half * turning
                        .fall(at.along()) / PERCENT).toArray();
        final LoopRise.Rising rising = rise.over(heights, loop.length());
        final End from = new End(new Pose(loop.x(), loop.z(), rising.high(), Math.toDegrees(loop.heading())),
                new Grade(PERCENT * rising.told().getFirst().slope()), new Crossfall(turning.first()),
                new Curvature(loop.anchors().getFirst().bend()), lanes);
        return new PlainSection(name, from, new Line(bends(loop), slopes(rising), turning.falls()), lanes);
    }

    private List<Step> bends(final Loop loop) {
        final List<Step> bends = new ArrayList<>();
        for (int k = 0; k < loop.anchors().size(); k++) {
            bends.add(new Step(loop.anchors().get(k).length(), loop.anchors().get((k + 1) % loop.anchors().size())
                    .bend()));
        }
        return bends;
    }

    private List<Step> slopes(final LoopRise.Rising rising) {
        final List<Step> slopes = new ArrayList<>();
        final List<LoopRise.Told> told = rising.told();
        for (int k = 0; k < told.size(); k++) {
            final double to = k + 1 < told.size() ? told.get(k + 1).along() : rising.length();
            slopes.add(new Step(to - told.get(k).along(), PERCENT * told.get((k + 1) % told.size()).slope()));
        }
        return slopes;
    }
}
