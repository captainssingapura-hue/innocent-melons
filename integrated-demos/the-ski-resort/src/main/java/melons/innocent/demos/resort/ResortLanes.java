package melons.innocent.demos.resort;

import melons.innocent.grounds.core.Felled;
import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.grounds.real.MappedWaters;
import melons.innocent.grounds.real.Place;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The lanes cut through the woods under the resort's lifts: the ground within so far of the straight line between a
 * gondola's or a chairlift's two mapped ends, on which no tree is left, as a lift's line is kept clear.
 *
 * @param place the resort
 * @param half  how far to either side of a line its lane reaches, in centimetres
 */
public record ResortLanes(Place place, double half) {

    /** How far round a lift's end no tree is left, for its station, in centimetres. */
    private static final double STATION = 3_500;

    /** The lanes of every lift, 9 m to either side. */
    public ResortLanes(final Place place) {
        this(place, 900);
    }

    /** Whatever ground {@code otherwise} has clear, and the lanes. */
    public Felled.Clear with(final Felled.Clear otherwise) throws IOException {
        final List<double[]> lines = new ArrayList<>();
        for (final MappedPistes.Mapped lift : new MappedPistes(place).of(MappedPistes.Sort.LIFT)) {
            if (lift.kind().equals("gondola") || lift.kind().equals("chair_lift")) {
                final MappedWaters.At first = lift.points().getFirst();
                final MappedWaters.At last = lift.points().getLast();
                lines.add(new double[] {across(first), along(first), across(last), along(last)});
            }
        }
        return (across, along) -> otherwise.at(across, along) || lines.stream().anyMatch(line -> near(line, across,
                along));
    }

    private boolean near(final double[] line, final double across, final double along) {
        final double goesAcross = line[2] - line[0];
        final double goesAlong = line[3] - line[1];
        final double length = Math.hypot(goesAcross, goesAlong);
        final double far = Math.max(0, Math.min(length, ((across - line[0]) * goesAcross + (along - line[1])
                * goesAlong) / length));
        // and round each end, where a station stands and its ground is levelled
        return Math.hypot(across - line[0] - goesAcross * far / length, along - line[1] - goesAlong * far / length)
                <= half || Math.hypot(across - line[0], along - line[1]) <= STATION || Math.hypot(across - line[2],
                        along - line[3]) <= STATION;
    }

    private double across(final MappedWaters.At at) {
        return (at.east() - place.east()) * place.eastward() * 100;
    }

    private double along(final MappedWaters.At at) {
        return (at.north() - place.north()) * place.northward() * 100;
    }
}
