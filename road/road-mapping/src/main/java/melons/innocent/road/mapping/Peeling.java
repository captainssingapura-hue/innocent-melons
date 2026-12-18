package melons.innocent.road.mapping;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Side;
import melons.innocent.road.tracing.Fixed;
import melons.innocent.road.tracing.Trace;

import java.util.ArrayList;
import java.util.List;

/**
 * Where one road leaves another, or joins it: the map has it start from the other's middle, wherever whoever drew it
 * put that; on the ground it starts as the other's outermost lanes, and peels away. Where it must have begun to is
 * found from where the map has it once it is clear.
 *
 * @param on      the road it leaves or joins
 * @param meeting where the map has the two meet
 * @param leaving whether it leaves; or it joins
 * @param lanes   how many lanes it has there
 * @param mostly  how many it has most of the way: what its line is beside the middle of
 * @param far     how far along it it is looked at: as far as it is surely still beside the other
 */
record Peeling(Line on, Meetings.Meeting meeting, boolean leaving, int lanes, int mostly, double far)
        implements StatelessFunctionalObject {

    /** How far out from where it starts it is told to be apart. */
    private static final double APART = 100;
    /** How far along a road made for speed it is looked at. */
    static final double FAR = 30_000;
    /** How far apart the two roads' middles are where it is plain which side it is on. */
    private static final double CLEAR = 1_000;
    /** How far from where the map has them meet they may. */
    private static final double MOST = 25_000;
    /** How gentle a curve takes a road away, where nothing says. */
    private static final double GENTLE = 60_000;
    /** Both for one that turns as streets do, which part and come together in much less room. */
    private static final double NEARER = 4_000;
    private static final double SHARPER = 8_000;
    /** How far from where another stretch's lanes change this one's may. */
    private static final double ROOM = 200;
    /** How near such a change is just where it starts. */
    private static final double ASIDE = 25;

    /**
     * Where it starts or ends on the other.
     *
     * @param at      how far along the other
     * @param side    on which side
     * @param stretch which of the other's stretches' lanes change there for it; below nothing, none's
     * @param end     its line there
     */
    record Peeled(double at, Side side, int stretch, Fixed end) {
    }

    /** Where, {@code real} being its line as the map has it, moved {@code by} along the other from where it seems. */
    Peeled peeled(final Trace real, final double by) {
        final List<Trace.Place> out = leaving ? real.places() : real.places().reversed();
        final double node = node();
        final int stretch = on.change(meeting.place(), leaving, lanes);
        final double beyond = leaving ? -1 : 1;
        final int most = stretch >= 0 ? Math.max(on.chain().ways().get(stretch).lanes(),
                on.chain().ways().get(stretch + 1).lanes()) : on.lanes(Math.clamp(node + beyond, 0, on.length() - 1));
        final Side side = side(out, node, most, mostly);
        final double[] between = stretch < 0 ? new double[] {0, on.length()} : on.between(stretch);
        final double room = stretch < 0 ? 0 : Math.min(ROOM, (between[1] - between[0]) / 3);
        final double about = Math.clamp(began(out, node, side, across(side, most)) + by,
                Math.max(between[0] + room, Math.min(node - most(), between[1] - room)),
                Math.min(between[1] - room, Math.max(node + most(), between[0] + room)));
        final double at = stretch < 0 ? off(about, beyond) : about;
        return new Peeled(at, side, stretch, end(at, across(side, stretch >= 0 ? most
                : on.lanes(Math.clamp(at + beyond, 0, on.length() - 1)))));
    }

    /** The same, looked at only so far along it. */
    Peeling within(final double along) {
        return new Peeling(on, meeting, leaving, lanes, mostly, along);
    }

    private boolean sharp() {
        return far < FAR;
    }

    private double most() {
        return sharp() ? NEARER : MOST;
    }

    /** {@code at}, or a little on from it to where the two run together, if lanes not its own change just there. */
    private double off(final double at, final double beyond) {
        final double last = on.length() - 1;
        final boolean changing = on.lanes(Math.clamp(at - ASIDE, 0, last)) != on.lanes(Math.clamp(at + ASIDE, 0, last));
        return changing ? Math.clamp(at + 2 * beyond * ASIDE, 0, last) : at;
    }

    /** How far across from the other's line its own is where it is the other's outermost lanes, of so many. */
    private double across(final Side side, final int most) {
        return side == Side.RIGHT ? 0 : -Math.max(0, most - lanes) * Carriageways.LANE;
    }

    /** Its places on the map once it has peeled away from {@code peeled}: what is left for it to pass. */
    List<Trace.Place> clear(final Trace real, final Peeled peeled) {
        final List<Trace.Place> out = leaving ? real.places() : real.places().reversed();
        final List<Trace.Place> clear = new ArrayList<>();
        double along = peeled.at();
        boolean apart = false;
        for (final Trace.Place place : out) {
            if (!apart) {
                along = on.beside(place, along);
                final double off = peeled.side().sign() * (on.across(place, along) - across(peeled));
                final double gone = leaving ? along - peeled.at() : peeled.at() - along;
                apart = off > APART && gone > 1_000 || Math.hypot(place.x() - peeled.end().at().x(),
                        place.z() - peeled.end().at().z()) > far;
            }
            if (apart) {
                clear.add(place);
            }
        }
        return leaving ? clear : clear.reversed();
    }

    private double across(final Peeled peeled) {
        return on.across(new Trace.Place(peeled.end().at().x(), peeled.end().at().z()), peeled.at());
    }

    private double node() {
        return switch (meeting.where()) {
            case START -> 0;
            case FINISH -> on.length();
            case PAST -> {
                double near = 0;
                final double[] ends = on.ends();
                for (int k = 0; k < ends.length; k++) {
                    if (on.chain().ways().get(k).places().getLast().equals(meeting.place())) {
                        near = ends[k];
                    }
                }
                yield on.beside(meeting.place(), near);
            }
        };
    }

    /**
     * Which side of the other's middle it goes out on: where the two middles are first well apart, or the furthest
     * apart they come while it is beside the other.
     */
    private Side side(final List<Trace.Place> out, final double node, final int most, final int mostly) {
        final Carriageways carriageways = new Carriageways();
        double along = node;
        double furthest = 0;
        for (final Trace.Place place : out) {
            along = on.beside(place, along);
            final double across = on.across(place, along) - carriageways.beside(mostly) + carriageways.beside(most);
            furthest = Math.abs(across) > Math.abs(furthest) ? across : furthest;
            if (Math.abs(furthest) > CLEAR || Math.abs(along - node) > far) {
                break;
            }
        }
        return furthest > 0 ? Side.RIGHT : Side.LEFT;
    }

    /**
     * Where it began to peel away: so far back from two places it is clear at that it goes out as the square of how
     * far it has gone, as a road does going into a curve.
     */
    private double began(final List<Trace.Place> out, final double node, final Side side, final double across) {
        double along = node;
        double[] first = null;
        final double way = leaving ? 1 : -1;
        for (final Trace.Place place : out) {
            along = on.beside(place, along);
            final double off = side.sign() * (on.across(place, along) - across);
            final double gone = way * (along - node);
            if (gone > far) {
                break;
            }
            if (first != null && off > 1.5 * first[1] && gone > first[0] + 500) {
                final double a = Math.sqrt(first[1]);
                final double b = Math.sqrt(off);
                return node + way * (first[0] * b - gone * a) / (b - a);
            }
            if (first == null && off > APART) {
                first = new double[] {gone, off};
            }
        }
        return first == null ? node : node + way * (first[0] - Math.sqrt(2 * first[1] * (sharp() ? SHARPER
                : GENTLE)));
    }

    private Fixed end(final double at, final double across) {
        final Pose line = on.alignment().at(at);
        final double heading = Math.toRadians(line.heading());
        final double bend = on.alignment().road().bend().at(at).value();
        return new Fixed(new Pose(line.x() + across * Math.cos(heading), line.z() - across * Math.sin(heading), 0,
                line.heading()), bend / (1 - bend * across));
    }
}
