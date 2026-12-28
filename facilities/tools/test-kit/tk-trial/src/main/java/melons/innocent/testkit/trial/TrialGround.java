package melons.innocent.testkit.trial;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The test ground for whatever has the box {@code tried}: it stands on the level where it is, and to its left, side by
 * side, are a slope up and a steeper one down, a slope to one side, bumps under one side and then the other and then
 * both, a step and a higher one, and a ditch and a wider one, between banks since the ground is level. All of it goes
 * by the size of the thing: how long it is, how high, how far apart; so what is steep for a car is as steep for a
 * truck, and what is a step for a quad is not lost under a bus.
 *
 * @param tried the box round what is to be tried, where it stands
 */
public record TrialGround(Bounds tried) {

    /** The least a thing is taken to be long, in centimetres. */
    private static final double LEAST = 150;
    /** How wide a lane is for how wide the thing is, and the room there is between lanes. */
    private static final double WIDER = 1.5;
    private static final double BETWEEN = 80;
    /** How much level there is before what is in a lane, for how long the thing is. */
    private static final double BEFORE = 0.4;

    /** How steep the slopes up, down and across are, and the banks of the ditches, in degrees. */
    private static final double UP = 17;
    private static final double DOWN = 31;
    private static final double ACROSS = 15;
    private static final double BANK = 12;
    /** For a thing's length: how high the slope goes, the bumps, the steps and the banks; how wide the ditches. */
    private static final double CLIMB = 0.32;
    private static final double BUMP = 0.03;
    private static final double STEP = 0.035;
    private static final double HIGHER = 0.08;
    private static final double DEEP = 0.09;
    private static final double DITCH = 0.08;
    private static final double WIDE = 0.17;

    private double length() {
        return Math.max(LEAST, tried.most().along() - tried.least().along());
    }

    private double width() {
        return WIDER * (tried.most().across() - tried.least().across());
    }

    /** Where what is in each lane begins: ahead of the front of the thing by some of its length. */
    private double from() {
        return tried.least().along() + (1 + BEFORE) * length();
    }

    /** The middle of the lane that is so many to the left of the thing's own. */
    private double middle(final int lane) {
        return tried.middle().across() - lane * (width() + BETWEEN);
    }

    private Block wide(final int lane) {
        return new Block(middle(lane) - width() / 2, middle(lane) + width() / 2);
    }

    /** The lanes, the level one that the thing stands in first. */
    public List<Lane> lanes() {
        return List.of(lane("level", 0, 0), lane("slope", 1, slopeEnd()), lane("side slope", 2, sideEnd()),
                lane("bumps", 3, 3 * length()), lane("step", 4, 2.6 * length()), lane("ditch", 5, ditchEnd()));
    }

    private Lane lane(final String name, final int number, final double end) {
        return new Lane(name, new Spot(middle(number), 0, tried.middle().along()), new Spot(middle(number), 0,
                from() + end + length()));
    }

    /** It as a thing of a scene. */
    public Umbrella umbrella() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        slope(parts);
        parts.put("side slope", wide(2).across(from(), length(), 1.6 * length(), sideways()));
        bumps(parts);
        step(parts);
        ditch(parts);
        return new Made(parts);
    }

    private double run(final double high, final double degrees) {
        return high / Math.tan(Math.toRadians(degrees));
    }

    private double slopeEnd() {
        return run(CLIMB * length(), UP) + length() * 1.2 + run(CLIMB * length(), DOWN);
    }

    private void slope(final Map<String, Umbrella.Fitted> parts) {
        final double high = CLIMB * length();
        final double top = from() + run(high, UP);
        final double over = top + 1.2 * length();
        parts.put("slope", wide(1).of(new double[][] {{from(), 0}, {top, high}, {over, high},
            {over + run(high, DOWN), 0}}));
    }

    private double sideways() {
        return width() * Math.tan(Math.toRadians(ACROSS));
    }

    private double sideEnd() {
        return 3.6 * length();
    }

    /** Low ridges half a length apart: three under the left side, three under the right between them, two under both. */
    private void bumps(final Map<String, Umbrella.Fitted> parts) {
        final double left = middle(3) - width() / 2;
        final double right = middle(3) + width() / 2;
        for (int bump = 0; bump < 6; bump++) {
            final boolean first = bump % 2 == 0;
            ridge(parts, "bump " + (bump + 1), first ? new Block(left, middle(3)) : new Block(middle(3), right),
                    from() + bump * 0.3 * length());
        }
        ridge(parts, "bump 7", new Block(left, right), from() + 2.2 * length());
        ridge(parts, "bump 8", new Block(left, right), from() + 2.7 * length());
    }

    private void ridge(final Map<String, Umbrella.Fitted> parts, final String name, final Block wide,
                       final double at) {
        final double high = BUMP * length();
        parts.put(name, wide.of(new double[][] {{at, 0}, {at + 1.5 * high, high}, {at + 2.5 * high, high},
            {at + 4 * high, 0}}));
    }

    /** Up a step, along, up a higher one, along, and down both at once. */
    private void step(final Map<String, Umbrella.Fitted> parts) {
        final double low = STEP * length();
        final double high = low + HIGHER * length();
        final double second = from() + 1.3 * length();
        final double end = second + 1.3 * length();
        parts.put("step", wide(4).of(new double[][] {{from(), 0}, {from(), low}, {second, low}, {second, 0}}));
        parts.put("higher step", wide(4).of(new double[][] {{second, 0}, {second, high}, {end, high}, {end, 0}}));
    }

    private double ditchEnd() {
        return 2 * run(DEEP * length(), BANK) + (0.8 + DITCH + 1.2 + WIDE + 0.8) * length();
    }

    private void ditch(final Map<String, Umbrella.Fitted> parts) {
        final double high = DEEP * length();
        final double bank = run(high, BANK);
        final double edge = from() + bank + 0.8 * length();
        parts.put("bank before the ditch", wide(5).of(new double[][] {{from(), 0}, {from() + bank, high},
            {edge, high}, {edge, 0}}));
        final double between = edge + DITCH * length();
        final double next = between + 1.2 * length();
        parts.put("bank between the ditches", wide(5).of(new double[][] {{between, 0}, {between, high}, {next, high},
            {next, 0}}));
        final double after = next + WIDE * length();
        final double top = after + 0.8 * length();
        parts.put("bank after the ditch", wide(5).of(new double[][] {{after, 0}, {after, high}, {top, high},
            {top + bank, 0}}));
    }
}
