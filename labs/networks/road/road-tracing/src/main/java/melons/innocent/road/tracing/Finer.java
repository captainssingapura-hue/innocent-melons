package melons.innocent.road.tracing;

import hue.captains.singapura.tao.ontology.StatelessFunctionalObject;
import melons.innocent.road.spec.Bend;
import melons.innocent.road.spec.Pose;

import java.util.Optional;

/**
 * Makes a trace into the straights and curves of a small road as {@link Tracer} does of a large one: all of it is taken
 * so many times as large as it is, where what a piece is at least, and how gentle is as good as straight, is as much
 * finer for it, and made as small as it was again.
 *
 * @param easing how long the road takes to go from one curvature to another
 * @param within how far off its places the line may pass, in centimetres
 * @param times  how many times as fine it is
 */
public record Finer(Easing easing, double within, double times) implements StatelessFunctionalObject {

    /** {@code trace} made into a road's line, starting as {@code start} says and running into {@code finish}. */
    public Traced traced(final Trace trace, final Optional<Fixed> start, final Optional<Fixed> finish) {
        final Easing larger = (one, other) -> times * easing.length(one * times, other * times);
        final Trace sized = new Trace(trace.places().stream().map(place -> new Trace.Place(place.x() * times,
                place.z() * times)).toList());
        final Traced large = new Tracer(larger, within * times).traced(sized, start.map(this::large),
                finish.map(this::large));
        return new Traced(sized(large.start(), 1 / times), large.pieces().stream().map(piece -> new Traced.Piece(
                piece.length() / times, piece.bend() instanceof Bend.Curve(final double radius, final var side)
                        ? new Bend.Curve(radius / times, side) : piece.bend())).toList());
    }

    private Fixed large(final Fixed fixed) {
        return new Fixed(sized(fixed.at(), times), fixed.curvature() / times);
    }

    private Pose sized(final Pose pose, final double by) {
        return new Pose(pose.x() * by, pose.z() * by, pose.up(), pose.heading());
    }
}
