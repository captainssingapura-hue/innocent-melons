package melons.innocent.grounds.core;

import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.ToDoubleFunction;

/**
 * The surface between four of its points, as flat pieces with whatever is dug there taken out of it: the ground that is
 * left, cut to the pit's very edge, and what the pit leaves there where that is under the ground.
 */
record Cell(Surface top, int column, int row) {

    /** A flat piece: its corners in order round it, and the pit's face it is of; none, where it is of the ground. */
    record Part(List<Spot> corners, Optional<Plane> dug) {
    }

    /** The two triangles between its points, and nothing dug. */
    private List<Part> bare() {
        final Spot first = top.point(column, row);
        final Spot opposite = top.point(column + 1, row + 1);
        return List.of(new Part(List.of(first, top.point(column + 1, row), opposite), Optional.empty()), new Part(
                List.of(first, opposite, top.point(column, row + 1)), Optional.empty()));
    }

    /** All its pieces; nothing, where nothing is dug in it. */
    List<Part> pieces() {
        final Spot first = top.point(column, row);
        final Spot opposite = top.point(column + 1, row + 1);
        List<Part> pieces = bare();
        final Bounds over = new Bounds(new Spot(first.across(), 0, first.along()), new Spot(opposite.across(), 0,
                opposite.along()));
        for (final Dug pit : top.pits()) {
            if (pit.over(over)) {
                for (final Flat flat : pit.flats()) {
                    pieces = pieces.stream().flatMap(piece -> dug(piece, flat).stream()).toList();
                }
            }
        }
        return pieces.equals(bare()) ? List.of() : pieces;
    }

    /** A piece with all that is over {@code flat} taken out of it: what is left of it, and {@code flat} instead. */
    private List<Part> dug(final Part piece, final Flat flat) {
        final Clip clip = new Clip();
        final Plane plane = flat.plane();
        final List<ToDoubleFunction<Spot>> sides = new ArrayList<>();
        for (int corner = 0; corner < flat.corners().size(); corner++) {
            final int side = corner;
            sides.add(spot -> flat.within(side, spot.across(), spot.along()));
        }
        sides.add(spot -> spot.up() - plane.high(spot.across(), spot.along()));
        final List<Part> made = new ArrayList<>();
        List<Spot> gone = piece.corners();
        for (final ToDoubleFunction<Spot> side : sides) {
            final List<Spot> left = clip.part(gone, spot -> -side.applyAsDouble(spot));
            if (clip.any(left)) {
                made.add(new Part(left, piece.dug()));
            }
            gone = clip.part(gone, side);
            if (!clip.any(gone)) {
                return List.of(piece);
            }
        }
        made.add(new Part(gone.stream().map(spot -> new Spot(spot.across(), plane.high(spot.across(), spot.along()),
                spot.along())).toList(), Optional.of(plane)));
        return made;
    }
}
