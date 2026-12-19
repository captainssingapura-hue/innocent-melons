package melons.innocent.grounds.core;

import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

/**
 * The surface between four of its points, as flat pieces with whatever is dug there taken out of it: the ground that is
 * left, cut to the pit's very edge, and the pit's own floor and sides where they are under the ground.
 */
record Cell(Surface top, int column, int row) {

    /** How far two edges may be apart and still be one, in centimetres. */
    private static final double TOUCH = 1e-7;

    /**
     * A flat piece: its corners in order round it, and the pit's face it is of; none, where it is of the ground.
     */
    record Flat(List<Spot> corners, Optional<Plane> dug) {
    }

    /** The two triangles between its points, and nothing dug. */
    private List<Flat> bare() {
        final Spot first = top.point(column, row);
        final Spot opposite = top.point(column + 1, row + 1);
        return List.of(new Flat(List.of(first, top.point(column + 1, row), opposite), Optional.empty()), new Flat(
                List.of(first, opposite, top.point(column, row + 1)), Optional.empty()));
    }

    /** All its pieces; nothing, where nothing is dug in it. */
    List<Flat> pieces() {
        final Spot first = top.point(column, row);
        final Spot opposite = top.point(column + 1, row + 1);
        List<Flat> pieces = bare();
        for (final Pad pit : top.pits()) {
            if (pit.holds(Math.clamp(pit.across(), first.across(), opposite.across()), Math.clamp(pit.along(), first
                    .along(), opposite.along()))) {
                pieces = pieces.stream().flatMap(piece -> dug(piece, pit).stream()).toList();
            }
        }
        return pieces.equals(bare()) ? List.of() : pieces;
    }

    /** A piece with a pit taken out of it: what is left of it, and what the pit has there instead. */
    private List<Flat> dug(final Flat piece, final Pad pit) {
        final List<Plane> faces = pit.faces();
        // within the pit's reach, and over every one of its faces, is what is gone
        final List<ToDoubleFunction<Spot>> sides = new ArrayList<>(List.of(
                spot -> pit.across() + pit.wide() + pit.out() - spot.across(),
                spot -> spot.across() - pit.across() + pit.wide() + pit.out(),
                spot -> pit.along() + pit.deep() + pit.out() - spot.along(),
                spot -> spot.along() - pit.along() + pit.deep() + pit.out()));
        faces.forEach(face -> sides.add(spot -> spot.up() - face.high(spot.across(), spot.along())));
        final List<Flat> made = new ArrayList<>();
        List<Spot> gone = piece.corners();
        for (final ToDoubleFunction<Spot> side : sides) {
            final List<Spot> left = part(gone, spot -> -side.applyAsDouble(spot));
            if (any(left)) {
                made.add(new Flat(left, piece.dug()));
            }
            gone = part(gone, side);
        }
        if (!any(gone)) {
            return List.of(piece);
        }
        for (final Plane face : faces) {
            List<Spot> under = gone;
            for (final Plane other : faces) {
                under = other.equals(face) ? under : part(under, spot -> face.high(spot.across(), spot.along()) - other
                        .high(spot.across(), spot.along()));
            }
            if (any(under)) {
                made.add(new Flat(under.stream().map(spot -> new Spot(spot.across(), face.high(spot.across(), spot
                        .along()), spot.along())).toList(), Optional.of(face)));
            }
        }
        return made;
    }

    /** As much of a flat piece as is on the side where {@code side} is over nothing. */
    private List<Spot> part(final List<Spot> corners, final ToDoubleFunction<Spot> side) {
        final List<Spot> part = new ArrayList<>();
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot here = corners.get(corner);
            final Spot next = corners.get((corner + 1) % corners.size());
            final double one = side.applyAsDouble(here);
            final double other = side.applyAsDouble(next);
            // a corner on the line itself is of both sides, or what is beyond it would be lost
            if (one >= -TOUCH) {
                part.add(here);
            }
            if (one > TOUCH && other < -TOUCH || one < -TOUCH && other > TOUCH) {
                part.add(here.plus(next.minus(here).times(one / (one - other))));
            }
        }
        return part;
    }

    /** Whether there is anything of a piece, seen from over it: more than a hair's breadth of a line. */
    private boolean any(final List<Spot> corners) {
        double twice = 0;
        for (int corner = 0; corner < corners.size(); corner++) {
            final Spot here = corners.get(corner);
            final Spot next = corners.get((corner + 1) % corners.size());
            twice += here.across() * next.along() - next.across() * here.along();
        }
        return Math.abs(twice) > 1e-3;
    }
}
