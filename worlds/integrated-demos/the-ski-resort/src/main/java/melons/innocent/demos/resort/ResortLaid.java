package melons.innocent.demos.resort;

import melons.innocent.grounds.pictures.Centred;
import melons.innocent.grounds.pictures.Open;
import melons.innocent.grounds.pictures.Strip;
import melons.innocent.grounds.real.MappedPistes;
import melons.innocent.road.runs.Followed;

import java.util.ArrayList;
import java.util.List;

/**
 * The resort's known runs as they are to be laid: each mapped run put in the middle of its own strip of open ground
 * and given the width found for it, as a run that follows the land. Where no open ground was found for a place it
 * keeps the mapped line and the run's usual width, and has no edge of its own there.
 *
 * @param resort the resort's open ground and where it lies
 * @param open   that ground, found
 */
public record ResortLaid(ResortOpen resort, Open open) {

    /** How many places to each side a run is evened over, and how many times. */
    private static final int OVER = 3;
    private static final int TIMES = 3;

    /** Every one of them, those with no name among them. */
    public List<Followed> runs() {
        return new MappedPistes(resort.place()).of(MappedPistes.Sort.RUN).stream().map(this::of).toList();
    }

    /** The runs whose names begin with any of {@code named}. */
    public List<Followed> runs(final List<String> named) {
        final List<Followed> all = new ArrayList<>();
        for (final MappedPistes.Mapped run : new MappedPistes(resort.place()).of(MappedPistes.Sort.RUN)) {
            if (named.stream().anyMatch(begins -> !run.name().isEmpty() && run.name().startsWith(begins))) {
                all.add(of(run));
            }
        }
        return all;
    }

    /** One mapped run as it follows the land. */
    public Followed of(final MappedPistes.Mapped run) {
        final Strip strip = new Strip(new Centred(open).of(run.points().stream().mapToDouble(at -> resort.east(
                at.east())).toArray(), run.points().stream().mapToDouble(at -> resort.north(at.north())).toArray()));
        final double usual = strip.typical() == 0 ? 30 : strip.typical();
        return new Followed(run.name(), strip.along().stream().map(one -> new Followed.At(one.east(), one.north(),
                one.wide() > 0 && one.ended() ? one.wide() : usual, one.wide() > 0 && one.ended())).toList()).evened(
                        OVER, TIMES);
    }
}
