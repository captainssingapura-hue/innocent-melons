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
import java.util.stream.IntStream;

/**
 * A part of a building by its own shape: a box where it stands square, and else the solid its eight corners make, as a
 * roof's board on its slope or a stair's, or a wedge of three where two of them are one, so nothing is taken to stand
 * straight up to its highest.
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
        final Faceted faceted = new Faceted(new Bulging(corners()).faces());
        return new Plain(faceted.bounds(), faceted);
    }

    /** Whether it has no room in it at all, its corners all in one plane: then it is nothing to anyone. */
    boolean empty() {
        return !square() && new Bulging(corners()).faces().size() < 4;
    }

    private List<Spot> corners() {
        return IntStream.range(0, 8).mapToObj(this::corner).toList();
    }
}
