package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A line roughly drawn along a strip of open ground, a mapped ski run say, put in the strip's middle and given its
 * width. Every so far along the line the ground is looked across, square to the line: the open stretch the line is
 * in, or the nearest to it, is the strip there, its middle the strip's middle and its length the strip's width. A
 * little ground that is not open, a shadow across a run, does not end a stretch. The middles are then evened along
 * the line, so it does not jump from side to side.
 *
 * @param open    the open ground
 * @param reach   how far to each side of the line it is looked, in metres
 * @param bridges how much ground that is not open a stretch may go on across
 * @param apart   how far apart along the line it is looked
 */
public record Centred(Open open, double reach, double bridges, double apart) {

    /** How fine the look across is, and how far off the line a stretch may begin, in metres. */
    private static final double FINE = 1.25;
    private static final double ASIDE = 30;

    /**
     * The strip at one place along a line.
     *
     * @param east  its middle, so far east of the place's middle, in metres
     * @param north and north
     * @param wide  how wide it is; nothing where no open ground was found
     * @param left  which way its left is from its middle, east and north, as a unit
     * @param ended whether both its edges were found within reach: not, where it opens out into wider ground
     */
    public record Across(double east, double north, double wide, double[] left, boolean ended) {
    }

    /** Looked 60 m to each side, across gaps of 7.5 m, every 10 m. */
    public Centred(final Open open) {
        this(open, 60, 7.5, 10);
    }

    /** The strip along the line through the points given, each so far east and north. */
    public List<Across> of(final double[] east, final double[] north) {
        final List<double[]> places = places(east, north);
        final int many = places.size();
        final double[] offset = new double[many];
        final double[] wide = new double[many];
        final boolean[] ended = new boolean[many];
        for (int at = 0; at < many; at++) {
            final double[] place = places.get(at);
            final double[] span = span(place);
            offset[at] = span.length == 0 ? Double.NaN : (span[0] + span[1]) / 2;
            wide[at] = span.length == 0 ? Double.NaN : span[1] - span[0];
            ended[at] = span.length > 0 && span[0] > -reach + FINE && span[1] < reach - FINE;
        }
        final List<Across> all = new ArrayList<>();
        for (int at = 0; at < many; at++) {
            final double[] place = places.get(at);
            final double off = evened(offset, at, 3);
            all.add(new Across(place[0] + place[2] * off, place[1] + place[3] * off, Double.isNaN(wide[at]) ? 0 : evened(
                    wide, at, 2), new double[] {place[2], place[3]}, ended[at]));
        }
        return all;
    }

    /** The middle one of the values about a place that are any, as far as so many to each side; nothing if none. */
    private double evened(final double[] values, final int at, final int out) {
        final double[] near = Arrays.stream(values, Math.max(0, at - out), Math.min(values.length, at + out + 1))
                .filter(one -> !Double.isNaN(one)).sorted().toArray();
        return near.length == 0 ? 0 : near[near.length / 2];
    }

    /** Places along the line: where each is, and which way its left is. */
    private List<double[]> places(final double[] east, final double[] north) {
        final double[] far = new double[east.length];
        for (int at = 1; at < east.length; at++) {
            far[at] = far[at - 1] + Math.hypot(east[at] - east[at - 1], north[at] - north[at - 1]);
        }
        final List<double[]> spots = new ArrayList<>();
        int piece = 1;
        for (double along = 0; east.length > 1 && along <= far[far.length - 1]; along += apart) {
            while (piece < far.length - 1 && far[piece] < along) {
                piece++;
            }
            final double share = far[piece] == far[piece - 1] ? 0 : (along - far[piece - 1]) / (far[piece]
                    - far[piece - 1]);
            spots.add(new double[] {east[piece - 1] + (east[piece] - east[piece - 1]) * share, north[piece - 1]
                    + (north[piece] - north[piece - 1]) * share});
        }
        final List<double[]> places = new ArrayList<>();
        for (int at = 0; at < spots.size(); at++) {
            final double[] before = spots.get(Math.max(0, at - 2));
            final double[] after = spots.get(Math.min(spots.size() - 1, at + 2));
            final double length = Math.max(1e-9, Math.hypot(after[0] - before[0], after[1] - before[1]));
            places.add(new double[] {spots.get(at)[0], spots.get(at)[1], -(after[1] - before[1]) / length,
                    (after[0] - before[0]) / length});
        }
        return places;
    }

    /** The open stretch across a place: from how far to its left to how far, the right being less than nothing. */
    private double[] span(final double[] place) {
        final int half = (int) Math.round(reach / FINE);
        final boolean[] clear = new boolean[2 * half + 1];
        for (int at = -half; at <= half; at++) {
            clear[at + half] = open.at(place[0] + place[2] * at * FINE, place[1] + place[3] * at * FINE);
        }
        final int gap = (int) Math.round(bridges / FINE);
        int last = -1;
        for (int at = 0; at < clear.length; at++) {
            if (clear[at]) {
                if (last >= 0 && at - last - 1 <= gap) {
                    Arrays.fill(clear, last, at, true);
                }
                last = at;
            }
        }
        int from = -1;
        for (int out = 0; out <= ASIDE / FINE && from < 0; out++) {
            from = clear[half + out] ? half + out : clear[half - out] ? half - out : -1;
        }
        if (from < 0) {
            return new double[0];
        }
        int least = from;
        int most = from;
        while (least > 0 && clear[least - 1]) {
            least--;
        }
        while (most < clear.length - 1 && clear[most + 1]) {
            most++;
        }
        return new double[] {(least - half) * FINE, (most - half) * FINE};
    }
}
