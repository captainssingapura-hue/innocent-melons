package melons.innocent.driving.navigator;

import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Network;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Side;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Says what to do along a route, as a driver is told: which way to head; at each fork, to keep to the side the road
 * to take leaves on, and towards where; to join a road where the way on comes on to it; at each junction which way to
 * turn, or at a roundabout which exit to take; and where it ends. Where a way off joins another, there is nothing to
 * do, and nothing is said.
 */
public final class Directions {

    private static final List<String> WAYS = List.of("north", "north-east", "east", "south-east", "south",
            "south-west", "west", "north-west");
    private static final double EIGHTH = 45;

    private final Layout layout;
    private final Network network;
    private final Turns turns = new Turns();
    private final Exits exits;
    private final Circles circles;

    /** For the roads of {@code layout}. */
    public Directions(final Layout layout) {
        this.layout = layout;
        this.network = layout.network();
        this.circles = new Circles(network);
        this.exits = new Exits(layout, circles::round);
    }

    /** What to do along {@code route}, in order. */
    public List<Direction> of(final Route route) {
        final List<Direction> told = new ArrayList<>();
        final Leg first = route.legs().getFirst();
        final double heading = layout.lines().get(first.road()).at(first.from()).heading();
        told.add(new Direction(0, "Head " + WAYS.get((int) Math.round(((heading % 360 + 360) % 360) / EIGHTH) % 8)
                + " on " + name(first.road())));
        double at = 0;
        for (int k = 0; k < route.via().size(); k++) {
            at += route.legs().get(k).length();
            final double here = at;
            final Optional<Fork> fork = network.fork(route.via().get(k));
            if (fork.isPresent()) {
                forked(route, k, fork.get()).ifPresent(says -> told.add(new Direction(here, says)));
            } else if (circle(route.legs().get(k).road())) {
                continue;
            } else {
                told.add(new Direction(at, through(route, k)));
            }
        }
        told.add(new Direction(route.length(), "Arrive, on " + name(route.legs().getLast().road())));
        return List.copyOf(told);
    }

    /** What to do at {@code fork}, going from the {@code k}th leg of {@code route} on to the next: maybe nothing. */
    private Optional<String> forked(final Route route, final int k, final Fork fork) {
        final Road next = network.road(route.legs().get(k + 1).road()).orElseThrow();
        if (next.start().equals(fork.gate())) {
            final String side = "Keep " + (fork.side() == Side.RIGHT ? "right" : "left");
            return Optional.of(towards(route, k + 1).map(where -> side + ", towards " + where).orElse(side + " onto "
                    + name(next.name())));
        }
        // nothing to do where a way off goes on into another, or joins the road it was said to go towards
        final Road coming = network.road(route.legs().get(k).road()).orElseThrow();
        return branch(next) || forks(coming.start()) ? Optional.empty() : Optional.of("Join " + name(next.name()));
    }

    /** What to do at the junction the {@code k}th leg of {@code route} ends at: a turn, or a roundabout's exit. */
    private String through(final Route route, final int k) {
        final String junction = route.via().get(k);
        final Leg in = route.legs().get(k);
        int out = k + 1;
        while (out < route.legs().size() - 1 && circle(route.legs().get(out).road())) {
            out++;
        }
        final Road exit = network.road(route.legs().get(out).road()).orElseThrow();
        final String onto = branch(exit) ? towards(route, out).map(where -> ", towards " + where).orElse(" onto "
                + name(exit.name())) : " onto " + name(exit.name());
        if (round(junction)) {
            final int taken = exits.taken(route, k, out);
            return "At " + roundabout(route, k, out) + ", take the " + turns.ordinal(taken) + " exit" + onto;
        }
        final double from = layout.lines().get(in.road()).end().heading();
        final double to = layout.lines().get(route.legs().get(k + 1).road()).start().heading();
        return turns.turn(Math.IEEEremainder(to - from, 360)) + " at " + junction + onto;
    }

    /** What the roundabout is called that the {@code k}th to the {@code out}th legs of {@code route} go round. */
    private String roundabout(final Route route, final int k, final int out) {
        String common = route.via().get(k);
        for (int j = k + 1; j < out; j++) {
            final String other = route.via().get(j);
            int same = 0;
            while (same < Math.min(common.length(), other.length()) && common.charAt(same) == other.charAt(same)) {
                same++;
            }
            common = common.substring(0, same);
        }
        final String trimmed = common.replaceAll("[\\s,]+\\S*$", "").strip();
        return trimmed.isEmpty() ? route.via().get(k) : trimmed;
    }

    /** Where a way off goes: the first road on from it that it joins or turns on to, if any. */
    private Optional<String> towards(final Route route, final int k) {
        for (int j = k + 1; j < route.legs().size(); j++) {
            final Road road = network.road(route.legs().get(j).road()).orElseThrow();
            if (!branch(road)) {
                return Optional.of(name(road.name()));
            }
        }
        return Optional.empty();
    }

    /** Whether {@code road} leaves another or joins it. */
    private boolean branch(final Road road) {
        return forks(road.start()) || forks(road.finish());
    }

    private boolean forks(final End end) {
        return end instanceof End.Gate gate && network.fork(gate.piece()).isPresent();
    }

    /** Whether {@code road} goes round a roundabout, from one of its junctions to the next. */
    private boolean circle(final String road) {
        return circles.round(road);
    }

    private boolean round(final String junction) {
        return circles.on(junction);
    }

    /** What a road is called: one carriageway of two as the road they are. */
    private String name(final String road) {
        final String bare = road.replaceAll(" [12]$", "");
        final boolean paired = !bare.equals(road) && network.road(bare + " 1").isPresent() && network.road(bare + " 2")
                .isPresent();
        return paired ? bare : road;
    }
}
