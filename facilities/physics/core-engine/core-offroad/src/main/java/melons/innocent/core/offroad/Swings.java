package melons.innocent.core.offroad;

import melons.innocent.core.motion.Spot;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Sheet;

import java.util.ArrayList;
import java.util.List;

/**
 * How far round what is drawn may swing, seen from over both: till a box of the one comes to a box of the other that
 * reaches as high and as low, and was clear of it standing straight behind.
 *
 * @param ahead  the sheet of the one that draws
 * @param draws  what it draws by
 * @param behind the sheet of the one it draws
 * @param drawn  what that is drawn by
 */
record Swings(Sheet ahead, Hitch draws, Sheet behind, Hitch drawn) {

    /** Two boxes, one of either, that may come to each other. */
    private record Two(Block one, Block other) {
    }

    /** In radians: all the way round but a little, where nothing is in the way. */
    double most() {
        final List<Two> all = new ArrayList<>();
        for (final Block one : ahead.blocks()) {
            for (final Block other : behind.blocks()) {
                final Two two = new Two(one, other);
                if (level(two) && !meet(two, 0)) {
                    all.add(two);
                }
            }
        }
        int degrees = 1;
        while (degrees < 170 && meetNowhere(all, degrees)) {
            degrees++;
        }
        return Math.toRadians(degrees - 1);
    }

    private boolean meetNowhere(final List<Two> all, final int degrees) {
        return all.stream().noneMatch(two -> meet(two, Math.toRadians(degrees)) || meet(two, -Math.toRadians(degrees)));
    }

    /** Whether the one reaches as high as the other does, the two coupled. */
    private boolean level(final Two two) {
        final double up = draws.up() - drawn.up();
        return two.one().least().up() < two.other().most().up() + up && two.other().least().up() + up < two.one().most()
                .up();
    }

    /** Whether they are in each other, seen from over them, the one behind swung so. */
    private boolean meet(final Two two, final double swung) {
        final Spot[] one = corners(two.one(), draws.behind(), 0);
        final Spot[] other = corners(two.other(), drawn.behind(), swung);
        return !apart(one, other, 0) && !apart(one, other, swung);
    }

    /** Whether a line lies between them, square to either's own two ways, those of one swung so. */
    private boolean apart(final Spot[] one, final Spot[] other, final double swung) {
        for (final Spot way : new Spot[] {turned(new Spot(1, 0, 0), swung), turned(new Spot(0, 0, 1), swung)}) {
            final double[] its = reach(one, way);
            final double[] others = reach(other, way);
            if (its[0] > others[1] || others[0] > its[1]) {
                return true;
            }
        }
        return false;
    }

    private double[] reach(final Spot[] corners, final Spot way) {
        final double[] reach = {Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (final Spot corner : corners) {
            reach[0] = Math.min(reach[0], corner.dot(way));
            reach[1] = Math.max(reach[1], corner.dot(way));
        }
        return reach;
    }

    /** A box's four corners from where the two are joined, {@code behind} its nought, swung so about that. */
    private Spot[] corners(final Block block, final double at, final double swung) {
        final Spot[] corners = new Spot[4];
        for (int corner = 0; corner < 4; corner++) {
            corners[corner] = turned(new Spot(corner % 2 == 0 ? block.least().across() : block.most().across(), 0,
                    (corner < 2 ? block.least().along() : block.most().along()) + at), swung);
        }
        return corners;
    }

    private Spot turned(final Spot spot, final double by) {
        return new Spot(spot.across() * Math.cos(by) + spot.along() * Math.sin(by), 0, spot.along() * Math.cos(by) -
                spot .across() * Math.sin(by));
    }
}
