package melons.innocent.building.scene;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.avatar.build.Solid;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Boxed;
import melons.innocent.core.scene.Faceted;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;

import java.util.List;
import java.util.stream.Stream;

/**
 * A part of a building by its own shape: a box where it stands square, and else the solid its eight corners make, as a
 * roof's board on its slope or a stair's, so nothing is taken to stand straight up to its highest.
 *
 * @param solid the part, as it is drawn
 */
public record PartShape(Solid solid) {

    /** How far off a corner of the box round it a corner may be for it to be that box, in centimetres. */
    private static final double SQUARE = 1e-6;

    private Spot corner(final int corner) {
        final Point point = solid.corners().get(corner);
        return new Spot(point.across(), point.up(), point.along());
    }

    private Bounds round() {
        Bounds round = new Bounds(corner(0), corner(0));
        for (int corner = 1; corner < 8; corner++) {
            round = round.and(new Bounds(corner(corner), corner(corner)));
        }
        return round;
    }

    private boolean square() {
        final Boxed box = new Boxed(round());
        for (int corner = 0; corner < 8; corner++) {
            final Spot from = corner(corner).minus(round().middle());
            final Spot half = round().most().minus(round().least()).times(0.5);
            if (Math.abs(Math.abs(from.across()) - half.across()) > SQUARE || Math.abs(Math.abs(from.up()) - half.up())
                    > SQUARE || Math.abs(Math.abs(from.along()) - half.along()) > SQUARE
                    || Math.abs(box.off(corner(corner)).far()) > SQUARE) {
                return false;
            }
        }
        return true;
    }

    /** It as an umbrella object. */
    public Umbrella umbrella() {
        if (square()) {
            return new Plain(round());
        }
        // a corner's number says, a bit for each of its three edges, at which end of that it is
        final Faceted faceted = new Faceted(Stream.of(face(0, 1, 2), face(4, 1, 2), face(0, 1, 4), face(2, 1, 4),
                face(0, 2, 4), face(1, 2, 4)).flatMap(this::flat).toList());
        return new Plain(faceted.bounds(), faceted);
    }

    /**
     * A face as flat ones: itself, or where its corners lie in no one plane, as a piece of a spiral's deck has it, the two
     * triangles it bulges outward by.
     */
    private Stream<List<Spot>> flat(final List<Spot> face) {
        final Spot out = face.get(1).minus(face.get(0)).cross(face.get(2).minus(face.get(0)));
        final double off = face.get(3).minus(face.get(0)).dot(out);
        if (Math.abs(off) <= SQUARE * out.length()) {
            return Stream.of(face);
        }
        final boolean outward = out.dot(face.get(0).minus(round().middle())) > 0;
        final int from = outward == off < 0 ? 0 : 1;
        return Stream.of(List.of(face.get(from), face.get(from + 1), face.get(from + 2)),
                List.of(face.get(from + 2), face.get((from + 3) % 4), face.get(from)));
    }

    private List<Spot> face(final int from, final int one, final int other) {
        return List.of(corner(from), corner(from | one), corner(from | one | other), corner(from | other));
    }
}
