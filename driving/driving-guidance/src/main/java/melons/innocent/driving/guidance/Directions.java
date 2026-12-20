package melons.innocent.driving.guidance;

import melons.innocent.road.sections.ForkWorks;
import melons.innocent.road.sections.JunctionWorks;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.Owned;
import melons.innocent.road.sections.Routes;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.Works;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Says what to do along a route, as a driver is told: which way to head; where roads part, which side to keep to and
 * for which road; at a junction which way to turn, or at a roundabout which exit to take; and where it ends. Going on
 * by the road one is on, where others leave it or join it, there is nothing to do and nothing is said.
 */
public final class Directions {

    private static final List<String> WAYS = List.of("north", "north-east", "east", "south-east", "south",
            "south-west", "west", "north-west");
    private static final double EIGHTH = 45;
    private static final double ROUND = 360;
    /** How far apart places along a lane are at which it is looked at, in centimetres. */
    private static final double APART = 500;

    private final MapWorks map;
    private final Circles circles;
    private final Turns turns = new Turns();

    public Directions(final MapWorks map) {
        this.map = map;
        this.circles = new Circles(map);
    }

    /** What to do along {@code route}, in order. */
    public List<Direction> of(final Routes.Route route) {
        final List<Routes.Leg> legs = route.legs();
        final List<Direction> told = new ArrayList<>();
        final Routes.Leg first = legs.getFirst();
        told.add(new Direction(0, "Head " + WAYS.get((int) Math.round(((heading(first) % ROUND + ROUND) % ROUND)
                / EIGHTH) % WAYS.size()) + " on " + owner(first)));
        double at = 0;
        for (int k = 0; k < legs.size(); k++) {
            final double here = at;
            if (k < legs.size() - 1) {
                said(legs, k).ifPresent(says -> told.add(new Direction(here, says)));
            }
            at += legs.get(k).length();
        }
        told.add(new Direction(route.length(), "Arrive, on " + owner(legs.getLast())));
        return List.copyOf(told);
    }

    /** Which way the road heads where {@code leg} begins, in degrees. */
    private double heading(final Routes.Leg leg) {
        final Works works = map.works().get(leg.section());
        final List<Pose> path = works.path(works.ways().stream().filter(way -> way.comes().equals(leg.comes()) && way
                .goes().equals(leg.goes())).findFirst().orElseThrow(), APART);
        final double share = leg.from() / works.length(leg.comes(), leg.goes());
        final int at = Math.clamp((int) (share * (path.size() - 1)), 0, path.size() - 2);
        return Math.toDegrees(StrictMath.atan2(path.get(at + 1).x() - path.get(at).x(), path.get(at + 1).z() - path.get(
                at).z()));
    }

    /** What to do where the {@code k}th leg begins: maybe nothing. */
    private Optional<String> said(final List<Routes.Leg> legs, final int k) {
        final Routes.Leg leg = legs.get(k);
        final Works works = map.works().get(leg.section());
        if (works instanceof ForkWorks fork) {
            if (leg.goes().equals(Way.BRANCH)) {
                return Optional.of("Keep " + (fork.spec().side() == Side.RIGHT ? "right" : "left") + onto(legs, k));
            }
            // who was told to keep to a side for a road has been told of it already
            return leg.comes().equals(Way.BRANCH) && !turned(legs, k) ? Optional.of("Join" + onto(legs, k).replaceFirst(
                    " for", "")) : Optional.empty();
        }
        if (!(works instanceof JunctionWorks)) {
            return Optional.empty();
        }
        if (circles.on(leg.section())) {
            return k > 0 && round(legs, k - 1) ? Optional.empty() : Optional.of("At " + owner(leg) + ", take the "
                    + turns.ordinal(exit(legs, k)) + " exit" + onto(legs, k));
        }
        final double from = works.in(leg.comes()).at().heading();
        final double to = works.out(leg.goes()).at().heading();
        return Optional.of(turns.turn(Math.IEEEremainder(to - from, ROUND)) + " at " + owner(leg) + onto(legs, k));
    }

    /** Whether a leg goes on round a roundabout: it, or the one before it, is one of its junctions. */
    private boolean round(final List<Routes.Leg> legs, final int k) {
        return circles.on(legs.get(k).section()) || k > 0 && owner(legs.get(k - 1)).equals(owner(legs.get(k)))
                && circles.on(legs.get(k - 1).section());
    }

    /** Which exit is taken of the roundabout come into by the {@code k}th leg: how many of its junctions are after. */
    private int exit(final List<Routes.Leg> legs, final int k) {
        int exits = 0;
        for (int j = k + 1; j < legs.size() && owner(legs.get(j)).equals(owner(legs.get(k))); j++) {
            exits += circles.on(legs.get(j).section()) ? 1 : 0;
        }
        return Math.max(1, exits);
    }

    /** Whether the road that is come on to by the {@code k}th leg was said where an earlier one left another. */
    private boolean turned(final List<Routes.Leg> legs, final int k) {
        for (int j = k - 1; j >= 0 && !road(legs.get(j)); j--) {
            if (legs.get(j).goes().equals(Way.BRANCH) || map.works().get(legs.get(j).section()) instanceof
                    JunctionWorks) {
                return true;
            }
        }
        return false;
    }

    /** For which road: the first after the {@code k}th leg that is one; or where, if it ends before any. */
    private String onto(final List<Routes.Leg> legs, final int k) {
        return legs.subList(k + 1, legs.size()).stream().filter(this::road).findFirst().map(leg -> " for "
                + owner(leg)).orElseGet(() -> map.works().get(legs.get(k).section()) instanceof ForkWorks ? " at "
                        + owner(legs.get(k)) : "");
    }

    /** Whether a leg is a road's own, and no intersection's. */
    private boolean road(final Routes.Leg leg) {
        return map.owned(leg.section()).of() instanceof Owned.Owner.OfRoad;
    }

    private String owner(final Routes.Leg leg) {
        return map.owned(leg.section()).of().name();
    }
}
