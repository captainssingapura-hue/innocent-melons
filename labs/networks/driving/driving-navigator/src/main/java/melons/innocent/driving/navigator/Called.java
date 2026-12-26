package melons.innocent.driving.navigator;

import hue.captains.singapura.tao.ontology.Scalar;
import melons.innocent.road.design.Alignment;
import melons.innocent.road.design.Layout;
import melons.innocent.road.spec.End;
import melons.innocent.road.spec.Fork;
import melons.innocent.road.spec.Junction;
import melons.innocent.road.spec.Pose;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Says in words where a road goes and where on it a spot is.
 *
 * @param layout the roads
 * @param place  what a run calls the place they are in
 */
record Called(Layout layout, String place) implements Scalar {

    private static final double METRE = 100;
    private static final double KM = 1_000 * METRE;
    private static final List<String> WAYS = List.of("north", "north-east", "east", "south-east", "south",
            "south-west", "west", "north-west");

    /** Where {@code road} goes: which way, or which way round, or from which road to which. */
    String going(final String road) {
        final Optional<Junction> junction = layout.network().junction(road);
        if (junction.isPresent()) {
            return "a junction of " + junction.get().arms().size() + " ways";
        }
        final Alignment line = layout.lines().get(road);
        if (!road.startsWith("slip ")) {
            if (line.road().road().finish() instanceof End.Round) {
                return line.road().turned(line.road().length()) > 0 ? "clockwise" : "anticlockwise";
            }
            final Pose end = line.end();
            final double across = end.x() - line.start().x();
            final double along = end.z() - line.start().z();
            return (Math.abs(across) > Math.abs(along) ? across > 0 ? "east" : "west" : along > 0 ? "north" : "south")
                    + "bound";
        }
        final String from = on(line.road().road().start()).map(name -> "from " + name).orElse("from a street");
        return from + on(line.road().road().finish()).map(name -> " to " + name).orElse(" to a street");
    }

    /** How far along its road {@code spot} is, and in which lane. */
    String along(final Spot spot) {
        if (!layout.lines().containsKey(spot.road())) {
            return "at " + Math.round(layout.network().junction(spot.road()).orElseThrow().x() / METRE) + " m east, "
                    + Math.round(layout.network().junction(spot.road()).orElseThrow().z() / METRE) + " m north";
        }
        final double length = layout.lines().get(spot.road()).road().length();
        final String along = length < KM ? String.format(Locale.ROOT, "%.0f m of %.0f m", spot.along() / METRE, length
                / METRE) : String.format(Locale.ROOT, "%.2f km of %.2f km", spot.along() / KM, length / KM);
        return along + (spot.off() > 0 ? String.format(Locale.ROOT, ", %.0f m off the road", Math.ceil(spot.off()
                / METRE)) : spot.lane() > 0 ? ", lane " + spot.lane() + " of " + spot.lanes() + " from the right"
                : ", on the shoulder");
    }

    /** How fast {@code fix} goes, and which way. */
    String moving(final Fix fix) {
        final double round = (fix.yaw() % 360 + 360) % 360;
        return String.format(Locale.ROOT, "%.0f km/h, heading %s (%03.0f\u00b0)", fix.speed() / METRE * 3.6,
                WAYS.get((int) Math.round(round / 45) % 8), Math.floor(round));
    }

    /** How the road lies at {@code spot}. */
    String lying(final Spot spot) {
        final double up = spot.up() / METRE;
        return switch (spot.lies()) {
            case TUNNEL -> String.format(Locale.ROOT, "In a tunnel, %.1f m down", -up);
            case TRENCH -> String.format(Locale.ROOT, "Below the ground, %.1f m down", -up);
            case GROUND -> String.format(Locale.ROOT, "On the ground, raised %.1f m", up);
            case FLYOVER -> String.format(Locale.ROOT, "On a flyover, %.1f m up", up);
        };
    }

    /** {@code spot} as it can be told to someone else, and as a run is told to start there. */
    String told(final Spot spot) {
        if (!layout.lines().containsKey(spot.road())) {
            return spot.road() + ", " + going(spot.road()) + ", " + along(spot);
        }
        final long metres = Math.round(spot.along() / METRE);
        return String.format(Locale.ROOT, "%s at %d m, lane %d of %d (\"-D%s.road=%s\" -D%s.at=%d)",
                spot.road(), metres, spot.lane(), spot.lanes(), place, spot.road(), place, metres);
    }

    /** The road that {@code end} is on. */
    private Optional<String> on(final End end) {
        return end instanceof End.Gate gate ? layout.network().forks().stream().filter(fork -> fork.name()
                .equals(gate.piece())).map(Fork::road).findFirst() : Optional.empty();
    }
}
