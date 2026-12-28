package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What of some flat pieces is above a land as nature left it, or under it, cut to the very line where they come to it:
 * what is seen of earth that is banked up on it, or what is in it. The land is taken as finely as it is ever drawn; a
 * piece is cut only as finely as it must be, and is left whole where all of it is to the one side. All in the land's
 * frame.
 */
public final class Above {

    private final Relief land;
    private final double step;
    private final Clip clip = new Clip();

    public Above(final Relief land) {
        this.land = land;
        this.step = land.finer(land.fine()).apart();
    }

    /** What of {@code flats} is above it. */
    public List<Flat> of(final List<Flat> flats) {
        return flats.stream().flatMap(flat -> new Piece(flat, 1).cut().stream()).toList();
    }

    /** What of {@code flats} is under it. */
    public List<Flat> under(final List<Flat> flats) {
        return flats.stream().flatMap(flat -> new Piece(flat, -1).cut().stream()).toList();
    }

    /** One flat piece, and the points the land's surface is made from round it. */
    private final class Piece {

        private final Plane plane;
        private final double side;
        private final List<Spot> all;
        private final int column;
        private final int row;
        private final Spot[][] points;

        /** {@code side} one, for what is above the land; less one, for what is under it. */
        private Piece(final Flat flat, final double side) {
            final Bounds round = flat.round();
            this.plane = flat.plane();
            this.side = side;
            this.all = flat.corners();
            this.column = at(round.least().across(), land.side());
            this.row = at(round.least().along(), land.deep());
            this.points = new Spot[at(round.most().across(), land.side()) - column + 2][at(round.most().along(), land
                    .deep()) - row + 2];
            for (int x = 0; x < points.length; x++) {
                for (int z = 0; z < points[x].length; z++) {
                    final double across = (column + x) * step - land.side() / 2;
                    final double along = (row + z) * step - land.deep() / 2;
                    points[x][z] = new Spot(across, land.natural(across, along), along);
                }
            }
        }

        private int at(final double far, final double whole) {
            return (int) Math.floor((far + whole / 2) / step);
        }

        private List<Flat> cut() {
            final List<Flat> seen = new ArrayList<>();
            cut(all, 0, points.length - 1, 0, points[0].length - 1, seen);
            return seen;
        }

        /** What of {@code left}, all that is of it between some of the points, is on the side asked for. */
        private void cut(final List<Spot> left, final int west, final int east, final int south, final int north,
                         final List<Flat> seen) {
            if (!clip.any(left)) {
                return;
            }
            double least = Double.POSITIVE_INFINITY;
            double most = Double.NEGATIVE_INFINITY;
            for (int x = west; x <= east; x++) {
                for (int z = south; z <= north; z++) {
                    final double over = over(points[x][z]);
                    least = Math.min(least, over);
                    most = Math.max(most, over);
                }
            }
            if (most <= 0) {
                return;
            }
            if (least >= 0) {
                seen.add(new Flat(left));
            } else if (east - west == 1 && north - south == 1) {
                final Spot first = points[west][south];
                final Spot opposite = points[east][north];
                within(left, new Flat(List.of(first, points[east][south], opposite)), seen);
                within(left, new Flat(List.of(first, opposite, points[west][north])), seen);
            } else if (east - west >= north - south) {
                final int middle = (west + east) / 2;
                final double line = points[middle][south].across();
                cut(clip.part(left, spot -> line - spot.across()), west, middle, south, north, seen);
                cut(clip.part(left, spot -> spot.across() - line), middle, east, south, north, seen);
            } else {
                final int middle = (south + north) / 2;
                final double line = points[west][middle].along();
                cut(clip.part(left, spot -> line - spot.along()), west, east, south, middle, seen);
                cut(clip.part(left, spot -> spot.along() - line), west, east, middle, north, seen);
            }
        }

        /** How far the piece is to the side asked for of a point of the land. */
        private double over(final Spot point) {
            return side * (plane.high(point.across(), point.along()) - point.up());
        }

        /** What of {@code left} is over or under one flat piece of the land, on the side asked for. */
        private void within(final List<Spot> left, final Flat ground, final List<Flat> seen) {
            final Plane under = ground.plane();
            List<Spot> part = left;
            for (int corner = 0; corner < ground.corners().size(); corner++) {
                final int edge = corner;
                part = clip.part(part, spot -> ground.within(edge, spot.across(), spot.along()));
            }
            part = clip.part(part, spot -> side * (spot.up() - under.high(spot.across(), spot.along())));
            if (clip.any(part)) {
                seen.add(new Flat(part));
            }
        }
    }
}
