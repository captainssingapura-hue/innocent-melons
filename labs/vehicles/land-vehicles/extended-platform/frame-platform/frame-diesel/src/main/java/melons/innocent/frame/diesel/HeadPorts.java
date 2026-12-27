package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.engine.ValveSeat;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Duct;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The ports cast in a diesel's head: from over each valve's seat up, round and out to its side, narrowing to go between
 * two bolts beside the port of the valve next to it, and growing as much taller.
 *
 * @param plan where all is in the head
 */
record HeadPorts(HeadPlan plan) {

    private static final int ROUND = 24;
    private static final int BENDS = 10;
    /** How square a port is at the head's side. */
    private static final double SQUARE = 6;

    /** All of them. */
    List<Mesh> meshes() {
        final List<Mesh> all = new ArrayList<>();
        for (final boolean in : List.of(true, false)) {
            for (int k = 0; k < plan.figures().cylinders().count(); k++) {
                all.add(port(in, k, 1));
                all.add(port(in, k, -1));
            }
        }
        return all;
    }

    /**
     * The holes in the inlets' or the exhausts' side of the head: along the engine, and up from its face; theirs, and
     * on the inlets' side those the fuel comes in by.
     */
    List<List<Spot>> openings(final boolean in) {
        final HeadCasting.Port port = plan.top().head().port();
        final List<List<Spot>> all = new ArrayList<>();
        for (int k = 0; k < plan.figures().cylinders().count(); k++) {
            for (final int end : List.of(1, -1)) {
                final List<Spot> hole = new ArrayList<>();
                for (int i = 0; i < ROUND; i++) {
                    final double[] at = outlet().at(2 * Math.PI * i / ROUND);
                    hole.add(new Spot(plan.figures().along(k) + end * port.off() + at[0],
                            port.from() + port.bend() + at[1]));
                }
                all.add(hole);
            }
            if (in) {
                final HeadCasting.Feed feed = plan.top().head().injector().feed();
                all.add(new Outlines(ROUND).circle(new Spot(plan.figures().along(k), feed.high()), feed.hole()));
            }
        }
        return all;
    }

    /** Where cylinder {@code k}'s two ports come out of the head's side, half way between them. */
    Point outside(final boolean in, final int k) {
        final HeadCasting head = plan.top().head();
        return new Point((in ? "inlet" : "exhaust") + " port " + (k + 1), plan.at(in, new Spot(head.half(),
                head.port().from() + head.port().bend()), plan.figures().along(k)));
    }

    private Section outlet() {
        return new Section(plan.top().head().port().wide(), plan.top().head().port().high(), SQUARE);
    }

    private Mesh port(final boolean in, final int k, final int end) {
        final HeadCasting head = plan.top().head();
        final HeadCasting.Port port = head.port();
        final ValveSeat seat = plan.top().row(in).seat();
        final Section round = new Section(2 * seat.inner());
        final double let = seat.outer() - seat.inner();
        final List<Duct.Station> stations = new ArrayList<>(List.of(
                station(in, k, end, 0, new Spot(0, seat.high()), round, let),
                station(in, k, end, 0, new Spot(0, head.fire()), round, let),
                station(in, k, end, 0, new Spot(0, port.from()), round, port.wall())));
        for (int i = 1; i <= BENDS; i++) {
            final double share = (double) i / BENDS;
            final double a = Math.PI / 2 * share;
            stations.add(station(in, k, end, share, new Spot(port.bend() * (1 - Math.cos(a)),
                    port.from() + port.bend() * Math.sin(a)), round.toward(outlet(), share), port.wall()));
        }
        stations.add(station(in, k, end, 1, new Spot(head.half() - head.walls().u() - plan.top().valves().out(),
                port.from() + port.bend()), outlet(), port.wall()));
        return new Duct(stations, ROUND).mesh();
    }

    /** One {@code share} of the way round its bend, {@code at} out from its valve's stem and up from the face. */
    private Duct.Station station(final boolean in, final int k, final int end, final double share, final Spot at,
                                 final Section section, final double wall) {
        final double a = Math.PI / 2 * share;
        final int side = plan.side(in);
        final double apart = plan.top().valves().bridge().apart();
        final double off = end * (apart + (plan.top().head().port().off() - apart) * share);
        return new Duct.Station(plan.at(in, new Spot(plan.top().valves().out() + at.u(), at.v()),
                plan.figures().along(k) + off), new Vec3(0, 0, -side),
                new Vec3(-side * Math.cos(a), Math.sin(a), 0), section, wall);
    }
}
