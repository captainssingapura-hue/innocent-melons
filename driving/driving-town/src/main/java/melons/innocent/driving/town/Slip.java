package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.design.Sweep;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;

import java.util.List;

/**
 * A road that leaves one road on its right and joins another on its right, turning right between them, where traffic
 * keeps right: past the corner of a junction, so that the turn never waits, or round a loop of three quarters, as a
 * cloverleaf turns left. It leaves the one's outer lane and joins the other's, each lane parting in two and coming
 * together again; it goes straight on from the one, round, and straight on into the other.
 *
 * @param street what it is, of its lanes; its name the road's own
 * @param from   the road it leaves
 * @param to     the road it joins
 * @param off    about where it leaves, across the map and along it, in metres
 * @param on     about where it joins
 * @param radius how far round its line goes, in centimetres
 */
record Slip(Street street, String from, String to, Sweep.Spot off, Sweep.Spot on, double radius) implements Scalar {

    private static final double METRE = 100;

    /** Where it leaves and where it joins, on the roads as they are laid out on {@code flat}: as near as can be. */
    List<Fork> forks(final Layout flat) {
        return List.of(new Fork(left(), from, new Along(flat.lines().get(from)).nearest(off), Side.RIGHT),
                new Fork(joined(), to, new Along(flat.lines().get(to)).nearest(on), Side.RIGHT));
    }

    /** It as it will do until it is known where its forks are: straight, as many lanes. */
    Road unknown() {
        return road(List.of(new Section(METRE * METRE, street.laid())));
    }

    /** It, its forks where they are on {@code layout}. */
    Road road(final Layout layout) {
        final Pose start = layout.forked(layout.network().fork(left()).orElseThrow()).orElseThrow().gate();
        final Pose finish = layout.forked(layout.network().fork(joined()).orElseThrow()).orElseThrow().gate();
        final double one = Math.toRadians(start.heading());
        final double other = Math.toRadians(finish.heading());
        final double turn = ((finish.heading() - start.heading()) % 360 + 360) % 360;
        final double end = Math.toRadians(start.heading() + turn);
        // round to the right from the one's way to the other's, and so far on straight from the one and into the other
        final double dx = finish.x() - start.x() - radius * (StrictMath.cos(one) - StrictMath.cos(end));
        final double dz = finish.z() - start.z() - radius * (StrictMath.sin(end) - StrictMath.sin(one));
        final double cross = StrictMath.sin(one) * StrictMath.cos(other) - StrictMath.cos(one) * StrictMath.sin(other);
        final double on = (dx * StrictMath.cos(other) - dz * StrictMath.sin(other)) / cross;
        final double into = (dz * StrictMath.sin(one) - dx * StrictMath.cos(one)) / cross;
        if (on < 0 || into < 0) {
            throw new IllegalArgumentException(street.name() + " has no room to go round " + radius + ": " + on
                    + " on and " + into + " into");
        }
        return road(List.of(new Section(on, street.laid()), new Course(List.of(), 0).curve(radius, turn,
                street.laid()), new Section(into, street.laid())));
    }

    private Road road(final List<Section> sections) {
        return new Road(street.name(), street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Gate(left(), Fork.GATE), new End.Gate(joined(), Fork.GATE), sections, List.of(), List.of());
    }

    private String left() {
        return street.name() + " off";
    }

    private String joined() {
        return street.name() + " on";
    }
}
