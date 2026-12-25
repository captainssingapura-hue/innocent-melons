package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * A building looked for near a spot, when which way it lies is known and where exactly it stands is not: a lift's
 * hall near the end of its cable. No colour is asked. Lines along the way it lies are tried to either side of the
 * spot, each a length of wall wherever along it the brightness changes most across it; the two strongest that are a
 * building's breadth apart and beside one another are its long walls. Lines square to those, between them, are then
 * tried the same way for its two ends. The four are last put on the edges the picture shows. Nothing is found where
 * the walls are faint, or what they hold is snow.
 *
 * @param seen  the ground as it is seen
 * @param reach how far from the spot a wall may be, in metres
 */
public record Aligned(Seen seen, double reach) {

    private static final double STEP = 0.5;
    /** How long a length of wall is tried, and how far to each side of a line the ground is compared. */
    private static final double WALL = 14;
    private static final double ACROSS = 0.6;
    /** The least and the most a building is broad and long, and how faint a wall may be, of 255. */
    private static final double NARROW = 7;
    private static final double BROAD = 32;
    private static final double SHORT = 9;
    private static final double LONG = 55;
    private static final double FAINT = 9;
    private static final Snow SNOW = new Snow(205, 25);

    /** Walls looked for within 28 m. */
    public Aligned(final Seen seen) {
        this(seen, 28);
    }

    /** The building's four corners, each so far east and north; nothing, where none is found. */
    public Optional<List<double[]>> near(final double east, final double north, final double goesEast,
                                         final double goesNorth) {
        final int many = (int) Math.round(2 * reach / STEP) + 1;
        final double[] strong = new double[many];
        final double[] where = new double[many];
        for (int at = 0; at < many; at++) {
            final double aside = -reach + at * STEP;
            for (double along = -reach; along <= reach; along += 1) {
                final double found = edge(east, north, goesEast, goesNorth, along - WALL / 2, along + WALL / 2, aside,
                        true);
                if (found > strong[at]) {
                    strong[at] = found;
                    where[at] = along;
                }
            }
        }
        final int[] long2 = pair(strong, where, NARROW, BROAD, 8);
        if (long2.length == 0) {
            return Optional.empty();
        }
        final double right = -reach + long2[0] * STEP;
        final double left = -reach + long2[1] * STEP;
        final double middle = (where[long2[0]] + where[long2[1]]) / 2;
        final int ends = (int) Math.round(2 * (reach + LONG / 2) / STEP) + 1;
        final double[] end = new double[ends];
        final double[] nowhere = new double[ends];
        for (int at = 0; at < ends; at++) {
            end[at] = edge(east, north, goesEast, goesNorth, right + 0.8, left - 0.8, middle - reach - LONG / 2 + at
                    * STEP, false);
        }
        final int[] short2 = pair(end, nowhere, SHORT, LONG, Double.MAX_VALUE);
        if (short2.length == 0) {
            return Optional.empty();
        }
        final double back = middle - reach - LONG / 2 + short2[0] * STEP;
        final double front = middle - reach - LONG / 2 + short2[1] * STEP;
        if (back > middle + WALL / 2 || front < middle - WALL / 2 || snowy(east, north, goesEast, goesNorth, back,
                front, right, left)) {
            return Optional.empty();
        }
        final List<double[]> corners = new ArrayList<>();
        for (final double[] corner : new double[][] {{back, right}, {front, right}, {front, left}, {back, left}}) {
            corners.add(new double[] {east + goesEast * corner[0] - goesNorth * corner[1], north + goesNorth
                    * corner[0] + goesEast * corner[1]});
        }
        return Optional.of(new Snapped(seen, 1.5, 3).of(corners));
    }

    /** The two strongest of {@code strong} that are so far apart and, by {@code where}, beside one another. */
    private int[] pair(final double[] strong, final double[] where, final double least, final double most,
                       final double beside) {
        int[] best = new int[0];
        double greatest = 0;
        for (int first = 0; first < strong.length; first++) {
            if (strong[first] < FAINT) {
                continue;
            }
            for (int second = first + (int) (least / STEP); second < strong.length && second <= first + most / STEP;
                 second++) {
                if (strong[second] >= FAINT && Math.abs(where[first] - where[second]) <= beside && strong[first]
                        + strong[second] > greatest) {
                    greatest = strong[first] + strong[second];
                    best = new int[] {first, second};
                }
            }
        }
        return best;
    }

    /**
     * How much the brightness changes across a line: one that goes along the way the building lies, from so far
     * along to so far, at {@code fixed} aside; or one square to that, from so far aside to so far, at {@code fixed}
     * along.
     */
    private double edge(final double east, final double north, final double goesEast, final double goesNorth,
                        final double from, final double to, final double fixed, final boolean lengthwise) {
        double sum = 0;
        int all = 0;
        for (double at = from; at <= to; at += STEP) {
            final double before = lengthwise ? bright(east, north, goesEast, goesNorth, at, fixed - ACROSS)
                    : bright(east, north, goesEast, goesNorth, fixed - ACROSS, at);
            final double after = lengthwise ? bright(east, north, goesEast, goesNorth, at, fixed + ACROSS)
                    : bright(east, north, goesEast, goesNorth, fixed + ACROSS, at);
            if (before >= 0 && after >= 0) {
                sum += before - after;
                all++;
            }
        }
        return all == 0 ? 0 : Math.abs(sum / all);
    }

    private double bright(final double east, final double north, final double goesEast, final double goesNorth,
                          final double along, final double aside) {
        return seen.bright(east + goesEast * along - goesNorth * aside, north + goesNorth * along + goesEast * aside);
    }

    /** Whether most of what the four walls hold is snow. */
    private boolean snowy(final double east, final double north, final double goesEast, final double goesNorth,
                          final double back, final double front, final double right, final double left) {
        int white = 0;
        int all = 0;
        for (double along = back + 1; along < front - 1; along += 1) {
            for (double aside = right + 1; aside < left - 1; aside += 1) {
                final int colour = seen.colour(east + goesEast * along - goesNorth * aside, north + goesNorth * along
                        + goesEast * aside);
                white += colour >= 0 && SNOW.is(colour) ? 1 : 0;
                all++;
            }
        }
        return all == 0 || white > 0.5 * all;
    }
}
