package melons.innocent.grounds.pictures;

import java.util.ArrayList;
import java.util.List;

/**
 * A rough outline drawn round something seen from above, a building say, put on its edges. Each side of the outline
 * is tried a little to either side of where it was drawn and turned a little either way; where the ground's
 * brightness changes most across it, all along it, is where the thing's edge is taken to be. The corners are then
 * where neighbouring sides, so moved, meet. No colour is asked: a pale roof beside pale paving has an edge all the
 * same, a line of shade under its eaves or a change of light, too faint at any one spot and plain along a whole side.
 *
 * @param seen   the ground as it is seen
 * @param aside  how far to either side of where it was drawn a side is tried, in metres
 * @param turned how far either way it is turned, in degrees
 */
public record Snapped(Seen seen, double aside, double turned) {

    /** How far apart the places along a side are, how far to each side of it the ground is compared, in metres. */
    private static final double ALONG = 0.5;
    private static final double ACROSS = 0.6;
    private static final double STEP = 0.25;

    /** Tried 6 m to either side, turned 10 degrees either way. */
    public Snapped(final Seen seen) {
        this(seen, 6, 10);
    }

    /** A side as it lies: a spot on it, and which way it goes, as a unit. */
    private record Side(double east, double north, double goesEast, double goesNorth, double length) {
    }

    /** The outline through the corners given, each so far east and north, with every side on its edge. */
    public List<double[]> of(final List<double[]> corners) {
        final List<Side> sides = new ArrayList<>();
        for (int at = 0; at < corners.size(); at++) {
            sides.add(moved(corners.get(at), corners.get((at + 1) % corners.size())));
        }
        final List<double[]> met = new ArrayList<>();
        for (int at = 0; at < sides.size(); at++) {
            final Side before = sides.get((at + sides.size() - 1) % sides.size());
            final Side here = sides.get(at);
            final double cross = before.goesEast() * here.goesNorth() - before.goesNorth() * here.goesEast();
            if (Math.abs(cross) < 0.05) {
                met.add(corners.get(at));
            } else {
                final double along = ((here.east() - before.east()) * here.goesNorth() - (here.north() - before
                        .north()) * here.goesEast()) / cross;
                met.add(new double[] {before.east() + before.goesEast() * along, before.north() + before.goesNorth()
                        * along});
            }
        }
        return met;
    }

    /** How sharp the edge under each side of an outline is: the brightness's change across it, evened along it. */
    public double sharp(final double[] from, final double[] to) {
        final double length = Math.hypot(to[0] - from[0], to[1] - from[1]);
        return edge(new Side((from[0] + to[0]) / 2, (from[1] + to[1]) / 2, (to[0] - from[0]) / length, (to[1]
                - from[1]) / length, length));
    }

    private Side moved(final double[] from, final double[] to) {
        final double length = Math.hypot(to[0] - from[0], to[1] - from[1]);
        final double goes = Math.atan2(to[1] - from[1], to[0] - from[0]);
        double most = -1;
        double best = goes;
        for (double turn = -turned; turn <= turned; turn += 0.5) {
            final double way = goes + Math.toRadians(turn);
            for (double off = -aside; off <= aside; off += STEP) {
                // a side is only a little more likely to be where it was drawn than further off
                final double found = edge(at(from, to, way, off, length)) * (1 - 0.25 * Math.abs(off) / aside);
                if (found > most) {
                    most = found;
                    best = way;
                }
            }
        }
        // across an edge the change is as great anywhere within reach of it: the middle of where it is greatest
        double sum = 0;
        int all = 0;
        double greatest = 0;
        for (double off = -aside; off <= aside; off += STEP) {
            greatest = Math.max(greatest, edge(at(from, to, best, off, length)));
        }
        for (double off = -aside; off <= aside; off += STEP) {
            if (edge(at(from, to, best, off, length)) >= 0.9 * greatest) {
                sum += off;
                all++;
            }
        }
        return at(from, to, best, all == 0 ? 0 : sum / all, length);
    }

    private Side at(final double[] from, final double[] to, final double way, final double off,
                    final double length) {
        return new Side((from[0] + to[0]) / 2 - Math.sin(way) * off, (from[1] + to[1]) / 2 + Math.cos(way) * off,
                Math.cos(way), Math.sin(way), length);
    }

    /** The change of brightness across a side, evened along its middle four fifths, one way and never both. */
    private double edge(final Side side) {
        double sum = 0;
        int all = 0;
        for (double along = -side.length() * 0.4; along <= side.length() * 0.4; along += ALONG) {
            final double east = side.east() + side.goesEast() * along;
            final double north = side.north() + side.goesNorth() * along;
            final double left = seen.bright(east - side.goesNorth() * ACROSS, north + side.goesEast() * ACROSS);
            final double right = seen.bright(east + side.goesNorth() * ACROSS, north - side.goesEast() * ACROSS);
            if (left >= 0 && right >= 0) {
                sum += left - right;
                all++;
            }
        }
        return all == 0 ? 0 : Math.abs(sum / all);
    }
}
