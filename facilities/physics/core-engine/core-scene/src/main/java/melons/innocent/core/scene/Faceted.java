package melons.innocent.core.scene;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * A solid with flat faces that bulges everywhere and is hollow nowhere, however many faces it has and however they
 * lean: a roof's board, a wall under a slope, a battered rampart, a wedge. It is given by its faces, each the corners
 * of one in order round it.
 */
public final class Faceted implements Form {

    /** The least a face's area is for it to be a face, in square centimetres, and a length that is none. */
    private static final double AREA = 1e-6;
    private static final double NONE = 1e-9;

    /**
     * A face.
     *
     * @param corners its corners in order round it
     * @param out     the way it faces, one long
     */
    private record Face(List<Spot> corners, Spot out) {

        double over(final Spot spot) {
            return spot.minus(corners.getFirst()).dot(out);
        }

        /** Whether the spot of its plane that is straight under {@code spot} is on it. */
        boolean under(final Spot spot) {
            for (int corner = 0; corner < corners.size(); corner++) {
                final Spot from = corners.get(corner);
                final Spot along = corners.get((corner + 1) % corners.size()).minus(from);
                if (along.cross(spot.minus(from)).dot(out) < 0) {
                    return false;
                }
            }
            return true;
        }

        /** The nearest of the face to {@code spot}. */
        Spot nearest(final Spot spot) {
            final Spot flat = spot.minus(out.times(over(spot)));
            boolean within = true;
            Spot best = corners.getFirst();
            double least = Double.POSITIVE_INFINITY;
            for (int corner = 0; corner < corners.size(); corner++) {
                final Spot from = corners.get(corner);
                final Spot along = corners.get((corner + 1) % corners.size()).minus(from);
                if (along.length() < NONE) {
                    continue;
                }
                within &= along.cross(flat.minus(from)).dot(out) >= -NONE;
                final Spot there = from.plus(along.times(Math.clamp(spot.minus(from).dot(along) / along.dot(along),
                        0, 1)));
                final double far = there.minus(spot).length();
                if (far < least) {
                    least = far;
                    best = there;
                }
            }
            return within ? flat : best;
        }
    }

    private final List<Face> faces = new ArrayList<>();
    private final Bounds bounds;

    /** The solid that {@code faces} close, each given by its corners round it, either way round. */
    public Faceted(final List<List<Spot>> faces) {
        final List<Spot> all = faces.stream().flatMap(List::stream).toList();
        this.bounds = all.stream().map(corner -> new Bounds(corner, corner)).reduce(Bounds::and).orElseThrow();
        final Spot middle = all.stream().reduce(Spot::plus).orElseThrow().times(1.0 / all.size());
        for (final List<Spot> corners : faces) {
            final Spot square = square(corners);
            if (square.length() > AREA) {
                final boolean outward = square.dot(corners.getFirst().minus(middle)) > 0;
                this.faces.add(new Face(outward ? List.copyOf(corners) : corners.reversed(),
                        square.unit().times(outward ? 1 : -1)));
            }
        }
        if (this.faces.size() < 4) {
            throw new IllegalArgumentException("a solid has four faces at least, not " + this.faces.size());
        }
    }

    /** What stands square to a face, twice as long as the face is big. */
    private Spot square(final List<Spot> corners) {
        Spot square = new Spot(0, 0, 0);
        for (int corner = 1; corner + 1 < corners.size(); corner++) {
            square = square.plus(corners.get(corner).minus(corners.getFirst())
                    .cross(corners.get(corner + 1).minus(corners.getFirst())));
        }
        return square;
    }

    /** Its faces, each its corners in order round it, to the left seen from outside, as it is asked by them. */
    public List<List<Spot>> faces() {
        return faces.stream().map(Face::corners).toList();
    }

    /** The box round it. */
    public Bounds bounds() {
        return bounds;
    }

    /** How far it is before {@code spot} at the least: how far that is in front of the face it is furthest before. */
    public double least(final Spot spot) {
        double most = Double.NEGATIVE_INFINITY;
        for (final Face face : faces) {
            most = Math.max(most, face.over(spot));
        }
        return most;
    }

    @Override
    public boolean bulges() {
        return true;
    }

    @Override
    public Off off(final Spot spot) {
        Face most = faces.getFirst();
        double over = Double.NEGATIVE_INFINITY;
        for (final Face face : faces) {
            final double here = face.over(spot);
            if (here > over) {
                over = here;
                most = face;
            }
        }
        if (over <= NONE) {
            return new Off(over, most.out());
        }
        if (most.under(spot)) {
            // all of it is behind that face, so nothing of it is nearer than straight down to it
            return new Off(over, most.out());
        }
        Spot near = spot;
        double least = Double.POSITIVE_INFINITY;
        for (final Face face : faces) {
            // the nearest of it is on a face that it is in front of
            if (face.over(spot) > 0) {
                final Spot there = face.nearest(spot);
                final double far = there.minus(spot).length();
                if (far < least) {
                    least = far;
                    near = there;
                }
            }
        }
        return least > NONE ? new Off(least, spot.minus(near).times(1 / least)) : new Off(least, most.out());
    }
}
