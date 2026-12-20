package melons.innocent.maps.aotai.road.finding;

import melons.innocent.grounds.core.Relief;
import melons.innocent.grounds.works.under.BoxTunnel;
import melons.innocent.grounds.works.under.Part;
import melons.innocent.road.sections.PlainSection;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.spec.Pose;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A section of the ridge's road divided by what is to be under it: a bridge where it is too high over the land to be
 * banked up, a tunnel where it is too deep under the land to be dug in, and an earthwork elsewhere. A tunnel is round
 * where there is rock enough over it, with a box at either end to where that is; and a box all along where there is
 * not. Nothing is said of what is beside a ramp, where the turns of that are under it.
 *
 * @param section the section
 * @param begins  how far from its beginning it is looked at, for what is before that is a ramp's, in metres
 * @param ends    and from its end
 * @param land    the land as it lies
 * @param datum   how high over the sea the land's height of nothing is, in centimetres
 */
record Divided(PlainSection section, int begins, int ends, Relief land, double datum) {

    private static final int METRE = 100;
    /** How high over the land it is banked up at most, and how deep it is dug, with something to spare; in metres. */
    private static final double BANKED = 4.2;
    private static final double DUG = -7.7;
    /** No bridge is shorter, and no earthwork between two bridges. */
    private static final int SHORTEST = 30;
    /** A road less deep under the land than this, at its deepest, lies in a box; and no box is shorter. In metres. */
    private static final double ROUND = 14;
    /** A round one has so much of the land over its road, as far as this to either side of its middle; in metres. */
    private static final double ROCK = 10.5;
    private static final double ASIDE = 5.5;
    private static final double ROAD = 6.75;
    private static final int BOXED = 20;
    /** How far a tunnel goes on past where it has to be: what is beside it is dug in a little beyond its own end. */
    private static final int PAST = 2;
    /** How far apart across it its height is looked at, in centimetres, and how far beside it. */
    private static final int ACROSS = 100;
    private static final double BESIDE = 0.1;

    /** What is under a piece of it. */
    enum Under { BRIDGE, EARTHWORK, BOX, ROUND }

    /** A piece of it, what is to be under that, and at which of its ends a round tunnel goes on from it. */
    record Piece(Part part, Under under, BoxTunnel.Behind behind) {
    }

    List<Piece> pieces() {
        // to the millimetre, which is how it is written down
        final double length = Math.floor(new PlainWorks(section).length() * 10) / 1_000;
        final Under[] metres = metres((int) Math.floor(length));
        mouths(metres);
        boxed(metres);
        spread(metres, Under.BOX, BOXED);
        spread(metres, Under.BRIDGE, SHORTEST);
        joined(metres);
        final List<Piece> pieces = new ArrayList<>();
        for (int from = begins; from < metres.length - ends;) {
            int to = from;
            while (to < metres.length - ends && metres[to] == metres[from]) {
                to++;
            }
            pieces.add(new Piece(new Part(section.name(), from, to == metres.length ? length : to), metres[from],
                    new BoxTunnel.Behind(from > 0 && metres[from - 1] == Under.ROUND, to < metres.length && metres[to]
                            == Under.ROUND)));
            from = to;
        }
        return pieces;
    }

    private Under[] metres(final int many) {
        final PlainWorks works = new PlainWorks(section);
        final Under[] metres = new Under[many];
        for (int metre = 0; metre < many; metre++) {
            double high = Double.NEGATIVE_INFINITY;
            double low = Double.POSITIVE_INFINITY;
            for (final double share : new double[] {-BESIDE, 0, 0.5, 1, 1 + BESIDE}) {
                final double over = over(works, metre, share);
                high = Math.max(high, over);
                low = Math.min(low, over);
            }
            metres[metre] = high > BANKED ? Under.BRIDGE : low < DUG ? Under.ROUND : Under.EARTHWORK;
        }
        return metres;
    }

    /** How high over the land it is there, so far across it, in metres. */
    private double over(final PlainWorks works, final int metre, final double share) {
        final List<List<Pose>> sides = works.sides(ACROSS, metre * METRE, (metre + 1) * METRE);
        final Pose left = sides.getFirst().getFirst();
        final Pose right = sides.getLast().getFirst();
        final double x = left.x() + share * (right.x() - left.x());
        final double z = left.z() + share * (right.z() - left.z());
        return (left.up() + share * (right.up() - left.up()) - datum - land.made(x, z)) / METRE;
    }

    private void mouths(final Under[] metres) {
        final Under[] were = metres.clone();
        for (int at = 0; at < were.length; at++) {
            if (were[at] == Under.ROUND) {
                Arrays.fill(metres, Math.max(0, at - PAST), Math.min(metres.length, at + PAST + 1), Under.ROUND);
            }
        }
    }

    /** A tunnel is round from where there is first rock enough over it to where there last is, and a box elsewhere. */
    private void boxed(final Under[] metres) {
        final PlainWorks works = new PlainWorks(section);
        for (int from = 0; from < metres.length; from++) {
            if (metres[from] == Under.ROUND) {
                int to = from;
                double deep = 0;
                int first = metres.length;
                int last = 0;
                while (to < metres.length && metres[to] == Under.ROUND) {
                    deep = Math.max(deep, -over(works, to, 0.5));
                    if (Math.min(-over(works, to, 0.5 - ASIDE / ROAD), -over(works, to, 0.5 + ASIDE / ROAD)) >= ROCK) {
                        first = Math.min(first, to);
                        last = to;
                    }
                    to++;
                }
                Arrays.fill(metres, from, to, Under.BOX);
                if (deep >= ROUND && last - first >= BOXED) {
                    Arrays.fill(metres, Math.max(first, from + BOXED / 2), Math.min(last, to - BOXED / 2), Under.ROUND);
                }
                from = to;
            }
        }
    }

    /** What is shorter than it may be goes on as far as it needs to, over the earthworks beside it. */
    private void spread(final Under[] metres, final Under what, final int shortest) {
        for (int from = 0; from < metres.length; from++) {
            if (metres[from] != what) {
                continue;
            }
            int to = from;
            while (to < metres.length && metres[to] == what) {
                to++;
            }
            int first = from;
            int last = to;
            while (last - first < shortest && (free(metres, first - 1) || free(metres, last))) {
                first -= free(metres, first - 1) ? 1 : 0;
                last += last - first < shortest && free(metres, last) ? 1 : 0;
            }
            Arrays.fill(metres, first, last, what);
            from = last - 1;
        }
    }

    private boolean free(final Under[] metres, final int at) {
        return at >= 0 && at < metres.length && metres[at] == Under.EARTHWORK;
    }

    /** Two bridges with little between them are one. */
    private void joined(final Under[] metres) {
        int last = -1;
        for (int at = 0; at < metres.length; at++) {
            if (metres[at] == Under.ROUND || metres[at] == Under.BOX) {
                last = -1;
            } else if (metres[at] == Under.BRIDGE) {
                if (last >= 0 && at - last - 1 < SHORTEST) {
                    Arrays.fill(metres, last, at, Under.BRIDGE);
                }
                last = at;
            }
        }
    }
}
