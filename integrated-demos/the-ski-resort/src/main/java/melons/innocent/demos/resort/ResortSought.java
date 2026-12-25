package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.pictures.Sought;
import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.grounds.real.MappedWaters;

import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleBinaryOperator;

/**
 * The resort's ski runs searched for on its open ground, between where its lifts end. The top is wherever a lift ends
 * within a few metres of the highest any lift goes; the foot is every lift's lower end taken together. From the top
 * it is searched downward, no lower than the lowest foot; from the foot upward, no higher than the top. What both
 * reach can be skied from the top to a lift.
 *
 * @param resort the resort's open ground and where it lies
 * @param open   that ground, found
 * @param land   how high the land is so far east and north of the place's middle, in metres
 */
public record ResortSought(ResortOpen resort, Open open, DoubleBinaryOperator land) {

    /** How near the highest a lift's upper end is to be a top, how far a step may go against its way, and how far
     * past its last level a search goes on, all in metres. */
    private static final double TOPS = 15;
    private static final double SLACK = 10;
    private static final double PAST = 5;
    private static final double GAPS = 15;

    /** A lift's two ends: the higher and the lower, each so far east and north, and how high each is. */
    public record Ends(double[] upper, double[] lower, double top, double foot) {
    }

    /** Each lift's ends. */
    public List<Ends> lifts() {
        final List<Ends> all = new ArrayList<>();
        for (final MappedPistes.Mapped lift : new MappedPistes(resort.place()).of(MappedPistes.Sort.LIFT)) {
            final double[] first = spot(lift.points().getFirst());
            final double[] last = spot(lift.points().getLast());
            final double firstHigh = land.applyAsDouble(first[0], first[1]);
            final double lastHigh = land.applyAsDouble(last[0], last[1]);
            all.add(firstHigh > lastHigh ? new Ends(first, last, firstHigh, lastHigh) : new Ends(last, first,
                    lastHigh, firstHigh));
        }
        return all;
    }

    private double[] spot(final MappedWaters.At at) {
        return new double[] {resort.east(at.east()), resort.north(at.north())};
    }

    /** How far a wave is from the one before it at the most, in metres. */
    public double step() {
        return Math.max(open.side(), GAPS);
    }

    /** How high the top is. */
    public double top() {
        return lifts().stream().mapToDouble(Ends::top).max().orElseThrow();
    }

    /** How high the lowest foot is. */
    public double foot() {
        return lifts().stream().mapToDouble(Ends::foot).min().orElseThrow();
    }

    /** What is reached going down from the top, wave by wave. */
    public List<int[]> down() {
        final double top = top();
        return new Sought(open, land, true, SLACK, foot() - PAST, GAPS).waves(lifts().stream().filter(lift -> lift.top()
                > top - TOPS).map(Ends::upper).toList());
    }

    /** What is reached going up from the feet, wave by wave. */
    public List<int[]> up() {
        return new Sought(open, land, false, SLACK, top() + PAST, GAPS).waves(lifts().stream().map(Ends::lower)
                .toList());
    }
}
