package melons.innocent.driving.town;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Given;
import melons.innocent.road.spec.Pose;
import melons.innocent.road.spec.Road;
import melons.innocent.road.spec.Section;
import melons.innocent.road.spec.Side;

import java.util.List;
import java.util.Map;

/**
 * A road that turns right before a junction and comes into the street it turns to after it, the junction kept to one
 * side: where traffic keeps right, a turn that never waits. It leaves its street's outer lane and joins the other's,
 * each lane parting in two and coming together again; it goes straight on from the one, round, and straight on into
 * the other.
 *
 * @param street what it is, of its lanes; its name the road's own
 * @param from   the road it leaves
 * @param to     the road it joins
 * @param before how far short of the end of the one it leaves, in centimetres
 * @param after  how far along the other it joins
 * @param radius how far round its line goes
 */
record Slip(Street street, String from, String to, double before, double after, double radius) implements Scalar {

    /** Where it leaves and where it joins, the roads it is between being {@code roads}. */
    List<Fork> forks(final Map<String, Road> roads) {
        return List.of(new Fork(off(), from, roads.get(from).length().orElseThrow() - before, Side.RIGHT),
                new Fork(on(), to, after, Side.RIGHT));
    }

    /** It as it will do until it is known where its forks are: straight, as many lanes. */
    Road unknown() {
        return road(List.of(new Section(before, street.laid())));
    }

    /** It, its forks where they are on {@code layout}. */
    Road road(final Layout layout) {
        final Pose start = layout.forked(layout.network().fork(off()).orElseThrow()).orElseThrow().gate();
        final Pose finish = layout.forked(layout.network().fork(on()).orElseThrow()).orElseThrow().gate();
        final double one = Math.toRadians(start.heading());
        final double other = Math.toRadians(finish.heading());
        final double dx = finish.x() - start.x();
        final double dz = finish.z() - start.z();
        // where the one goes on to meet the other: so far on from the one, and so far short of the other
        final double cross = StrictMath.sin(one) * StrictMath.cos(other) - StrictMath.cos(one) * StrictMath.sin(other);
        final double on = (dx * StrictMath.cos(other) - dz * StrictMath.sin(other)) / cross;
        final double shy = (dz * StrictMath.sin(one) - dx * StrictMath.cos(one)) / cross;
        final double turn = Math.IEEEremainder(finish.heading() - start.heading(), 360);
        final double taken = radius * StrictMath.tan(Math.toRadians(Math.abs(turn)) / 2);
        if (on < taken || shy < taken) {
            throw new IllegalArgumentException(street.name() + " has no room to go round " + radius);
        }
        final Course course = new Course(List.of(), 0);
        return road(List.of(new Section(on - taken, street.laid()), course.curve(radius, turn, street.laid()),
                new Section(shy - taken, street.laid())));
    }

    private Road road(final List<Section> sections) {
        return new Road(street.name(), street.asked(), new Given.Derived<>(), new Given.Derived<>(), street.strips(),
                new End.Gate(off(), Fork.GATE), new End.Gate(on(), Fork.GATE), sections, List.of(), List.of());
    }

    private String off() {
        return street.name() + " off";
    }

    private String on() {
        return street.name() + " on";
    }
}
