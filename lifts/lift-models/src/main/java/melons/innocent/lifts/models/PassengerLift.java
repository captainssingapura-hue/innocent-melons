package melons.innocent.lifts.models;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.moving.Freedom;
import melons.innocent.core.moving.Jointed;
import melons.innocent.core.moving.Pose;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.lifts.spec.Car;
import melons.innocent.lifts.spec.Doors;
import melons.innocent.lifts.spec.Doorway;
import melons.innocent.lifts.spec.Landing;
import melons.innocent.lifts.spec.Lift;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;

/**
 * The passenger lift as it is built, at whatever size its shaft gives it: its car, with a front of its own and two
 * leaves that slide before it; and at each landing a sill and two leaves, behind the shaft's front wall. It says which
 * of these slide and how far, and how it stands in a pose; of how it comes to move, how fast, or who asks, it knows
 * nothing.
 *
 * <p>Its frame has the middle of its shaft at nothing across and along, its doors toward along, and heights as its
 * landings have them.
 *
 * @param lift what is to be built
 */
public record PassengerLift(Lift lift) {

    /** What the car is called, and a leaf of the car or of a landing. */
    public static final String CAR = "car";
    /** How far the car is from its shaft's front wall, and its sill out over that; a landing's sill the other way. */
    private static final double CLEAR = 10;
    private static final double SILL = 4.3;
    /** How thick a leaf is, how far from the car's front or the wall, and how far behind that the other one is. */
    private static final double LEAF = 1.5;
    private static final double OFF = 0.5;
    private static final double BEHIND = 2;
    /** How much a leaf is off the sill it slides over, and how thick a landing's sill is. */
    private static final double UNDER = 0.5;
    private static final double THICK = 5;
    /** How far beside its shaft one may stand and still be before its doors. */
    private static final double ASIDE = 60;

    /**
     * A leaf of a doorway, shut.
     *
     * @param name   what it is called
     * @param left   where it is from, across
     * @param right  and to
     * @param slides how far it slides to open, less than nothing to the left
     * @param plane  how far behind the front one it is
     */
    private record Leaf(String name, double left, double right, double slides, double plane) {
    }

    private List<Leaf> leaves(final Doorway door) {
        final double left = door.middle() - door.wide() / 2;
        final double right = door.middle() + door.wide() / 2;
        // where the shaft is too narrow for leaves as wide as these to part wholly, they part as far as there is room
        final double slides = Math.min(door.wide() / 2, (lift.shaft().wide() - door.wide()) / 2);
        return door.doors() == Doors.PARTING
                ? List.of(new Leaf("left leaf", left, door.middle(), -slides, 0),
                        new Leaf("right leaf", door.middle(), right, slides, 0))
                : List.of(new Leaf("left leaf", left, door.middle(), -door.wide() / 2, 0),
                        new Leaf("right leaf", door.middle(), right, -door.wide(), BEHIND));
    }

    private Umbrella.Fitted box(final double left, final double right, final double low, final double high,
                                final double back, final double front) {
        return new Umbrella.Fitted(new Frame(), new Plain(new Bounds(new Spot(left, low, back),
                new Spot(right, high, front))));
    }

    /** A leaf, in a frame of its own at its foot, so that all that are as wide and as high are one thing. */
    private Umbrella.Fitted hung(final Leaf leaf, final double low, final double high, final double back) {
        final double half = (leaf.right() - leaf.left()) / 2;
        return new Umbrella.Fitted(new Frame(new Spot(leaf.left() + half, low, back)), new Plain(new Bounds(
                new Spot(-half, 0, 0), new Spot(half, high, LEAF))));
    }

    private Freedom freedom(final Leaf leaf) {
        return new Freedom.Slides(new Spot(Math.signum(leaf.slides()), 0, 0), 0, Math.abs(leaf.slides()));
    }

    private String landing(final Landing landing) {
        return "landing " + landing.name();
    }

    /** It built, its car at its lowest landing and every door shut. */
    public Jointed made() {
        final double low = lift.landings().getFirst().high();
        final double front = lift.shaft().deep() / 2;
        final Doorway door = lift.opening();
        final Map<String, Umbrella.Fitted> parts = new HashMap<>();
        final Map<String, Freedom> free = new HashMap<>();
        parts.put(CAR, new Umbrella.Fitted(new Frame(new Spot(0, low, 0)), car()));
        free.put(CAR, new Freedom.Slides(new Spot(0, 1, 0), 0, lift.travel()));
        for (final Landing landing : lift.landings()) {
            final double high = landing.high();
            parts.put(landing(landing) + ", sill", box(door.middle() - door.wide() / 2, door.middle() + door.wide() / 2,
                    high - THICK, high, front - SILL, front));
            for (final Leaf leaf : leaves(door)) {
                final String name = landing(landing) + ", " + leaf.name();
                final double face = front - OFF - leaf.plane();
                parts.put(name, hung(leaf, high + UNDER, door.high() - UNDER, face - LEAF));
                free.put(name, freedom(leaf));
            }
        }
        return new Jointed(parts, free);
    }

    /** The car, its floor's top at nothing. */
    private Jointed car() {
        final Car car = lift.car();
        final Doorway door = lift.doorway();
        final double a = car.wide() / 2;
        final double back = -lift.shaft().deep() / 2 + CLEAR;
        final double front = back + car.deep();
        final double in = front - Car.WALL;
        final double left = door.middle() - door.wide() / 2;
        final double right = door.middle() + door.wide() / 2;
        final Map<String, Umbrella.Fitted> parts = new HashMap<>(Map.of(
                "floor", box(-a, a, -Car.FLOOR, 0, back, front),
                "sill", box(left, right, -THICK, 0, front, front + SILL),
                "roof", box(-a, a, car.high(), car.high() + Car.ROOF, back, front),
                "back wall", box(-a, a, 0, car.high(), back, back + Car.WALL),
                "left wall", box(-a, -a + Car.WALL, 0, car.high(), back + Car.WALL, front),
                "right wall", box(a - Car.WALL, a, 0, car.high(), back + Car.WALL, front),
                "over the doors", box(-a + Car.WALL, a - Car.WALL, door.high(), car.high(), in, front)));
        if (left > -a + Car.WALL) {
            parts.put("front, left", box(-a + Car.WALL, left, 0, door.high(), in, front));
        }
        if (right < a - Car.WALL) {
            parts.put("front, right", box(right, a - Car.WALL, 0, door.high(), in, front));
        }
        final Map<String, Freedom> free = new HashMap<>();
        for (final Leaf leaf : leaves(door)) {
            final double face = front + OFF + leaf.plane();
            parts.put(leaf.name(), hung(leaf, UNDER, door.high() - UNDER, face));
            free.put(leaf.name(), freedom(leaf));
        }
        return new Jointed(parts, free);
    }

    /**
     * Its pose with the car {@code far} over its lowest landing and its doors so far open, of one; and the doors of the
     * landing {@code at} with them, where it stands at one.
     */
    public Pose posed(final double far, final double open, final OptionalInt at) {
        final Map<String, Double> moved = new HashMap<>(Map.of(CAR, far));
        // eased at both ends, as whoever pushes a door pushes it
        final double share = open * open * (3 - 2 * open);
        leaves(lift.doorway()).forEach(leaf -> moved.put(CAR + "/" + leaf.name(), share * Math.abs(leaf.slides())));
        at.ifPresent(landing -> leaves(lift.opening()).forEach(leaf -> moved.put(landing(lift.landings().get(landing))
                + ", " + leaf.name(), share * Math.abs(leaf.slides()))));
        return new Pose(moved);
    }

    /** Whether {@code part} is a leaf of a door, by the name a pose has for it. */
    public boolean leaf(final String part) {
        return part.endsWith(" leaf");
    }

    /** Whether the spot of its frame is in the car, where that is {@code far} over the lowest landing. */
    public boolean within(final Spot spot, final double far) {
        final double up = spot.up() - lift.landings().getFirst().high() - far;
        return up >= 0 && up <= lift.car().high() && Math.abs(spot.across()) <= lift.car().wide() / 2
                && Math.abs(spot.along()) <= lift.car().deep() / 2;
    }

    /** The landing before whose doors {@code spot} of its frame is, if any. */
    public OptionalInt before(final Spot spot) {
        final OptionalInt none = OptionalInt.empty();
        if (spot.along() < lift.shaft().deep() / 2 || Math.abs(spot.across()) > lift.shaft().wide() / 2 + ASIDE) {
            return none;
        }
        for (int at = lift.landings().size() - 1; at >= 0; at--) {
            final double up = spot.up() - lift.landings().get(at).high();
            if (up >= 0) {
                return up <= lift.doorway().high() ? OptionalInt.of(at) : none;
            }
        }
        return none;
    }
}
