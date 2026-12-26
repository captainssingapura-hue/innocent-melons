package melons.innocent.road.design;

import hue.captains.singapura.tao.ontology.Scalar;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Where two roads are near each other: from where to where along each, for as long as they are, on and on.
 *
 * @param road  the one, by name
 * @param other the other
 * @param spots places where they are, in order along the one
 */
public record Meeting(String road, String other, List<Spot> spots) implements Scalar {

    /** Two that turn from each other by less than this run along each other. */
    private static final double ALONG = StrictMath.sin(Math.toRadians(25));

    /**
     * A place of each, abreast.
     *
     * @param s      how far along the one
     * @param t      how far along the other
     * @param gap    how far apart their edges are; over each other, below nothing
     * @param turned how much they turn from each other, whichever way each goes: the sine of it
     * @param meets  whether the middle of the one goes over the middle of the other there
     */
    public record Spot(double s, double t, double gap, double turned, boolean meets) implements Scalar {
    }

    public Meeting {
        spots = List.copyOf(spots);
    }

    double from() {
        return spots.stream().mapToDouble(Spot::s).min().orElseThrow();
    }

    double to() {
        return spots.stream().mapToDouble(Spot::s).max().orElseThrow();
    }

    /** From where to where along the other. */
    double otherFrom() {
        return spots.stream().mapToDouble(Spot::t).min().orElseThrow();
    }

    double otherTo() {
        return spots.stream().mapToDouble(Spot::t).max().orElseThrow();
    }

    /** How near their edges come; the furthest over each other, below nothing. */
    double nearest() {
        return spots.stream().mapToDouble(Spot::gap).min().orElseThrow();
    }

    /**
     * Whether the one goes across the other: at an angle, or little by little. Two that run along each other and go
     * over to each other's other side and back again do not.
     */
    boolean across() {
        return spots.stream().anyMatch(spot -> spot.meets() && spot.turned() > ALONG)
                || spots.stream().filter(Spot::meets).count() % 2 == 1;
    }

    /** Whether one lies over the other at an angle, if only where it begins or ends. */
    boolean onto() {
        return spots.stream().anyMatch(spot -> spot.gap() < 0 && spot.turned() > ALONG);
    }

    /** Only those places that {@code are} so; nothing, if none is. */
    Optional<Meeting> where(final Predicate<Spot> are) {
        final List<Spot> some = spots.stream().filter(are).toList();
        return some.isEmpty() ? Optional.empty() : Optional.of(new Meeting(road, other, some));
    }
}
