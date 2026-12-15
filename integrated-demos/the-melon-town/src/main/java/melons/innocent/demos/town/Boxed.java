package melons.innocent.demos.town;

import com.example.fxsuite.avatar.sim.Prism;
import com.example.fxsuite.avatar.sim.Vec2;
import com.example.fxsuite.avatar.sim.Volume;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * What of a built thing is in the way, as upright boxes, which is what the index and a sub-world's pieces are made
 * of. A piece whose outline is square to the world is the one box round it. A piece that is not, a stretch of a
 * spiral's deck, its round core, a parapet lying askew, is cut into strips a hand wide, each a box as long as the
 * piece is there, so no box reaches far past what it stands for, as the one box round a round core would, its
 * corners over the road beside it.
 *
 * @param volumes what is in the way
 */
record Boxed(List<Volume> volumes) {

    /** How wide a strip a piece not square to the world is cut into, in centimetres. */
    private static final double GRAIN = 25;
    /** How much of the box round it a piece fills, of one, to be taken as that box. */
    private static final double SQUARE = 0.98;

    /** Every piece. */
    List<Bounds> all() {
        return but(piece -> false);
    }

    /** Every piece but those {@code left} says are to be left out. */
    List<Bounds> but(final Predicate<Prism> left) {
        final List<Bounds> boxes = new ArrayList<>();
        for (final Volume volume : volumes) {
            if (volume instanceof Prism prism) {
                final Volume.Bounds flat = prism.bounds();
                if (left.test(prism)) {
                    continue;
                }
                if (square(prism)) {
                    boxes.add(new Bounds(new Spot(flat.minX(), prism.bottom(), flat.minZ()),
                            new Spot(flat.maxX(), prism.top(), flat.maxZ())));
                } else {
                    boxes.addAll(strips(prism));
                }
            }
        }
        return boxes;
    }

    /** Whether the piece fills the box round its outline, near enough, and has no hole. */
    private boolean square(final Prism prism) {
        final List<Vec2> outline = prism.outline();
        double twice = 0;
        for (int point = 0; point < outline.size(); point++) {
            final Vec2 here = outline.get(point);
            final Vec2 next = outline.get((point + 1) % outline.size());
            twice += here.x() * next.z() - next.x() * here.z();
        }
        final Volume.Bounds flat = prism.bounds();
        return prism.holes().isEmpty() && Math.abs(twice) / 2
                >= SQUARE * (flat.maxX() - flat.minX()) * (flat.maxZ() - flat.minZ());
    }

    /** The piece in strips along the world's across, each as long as the piece covers without a break. */
    private List<Bounds> strips(final Prism prism) {
        final Volume.Bounds flat = prism.bounds();
        final List<Bounds> strips = new ArrayList<>();
        for (double along = flat.minZ(); along < flat.maxZ(); along += GRAIN) {
            final double far = Math.min(along + GRAIN, flat.maxZ());
            double begun = Double.NaN;
            for (double across = flat.minX(); across < flat.maxX() + GRAIN; across += GRAIN) {
                final boolean covered = across < flat.maxX()
                        && prism.covers(Math.min(across + GRAIN / 2, flat.maxX()), (along + far) / 2, 0);
                if (covered && Double.isNaN(begun)) {
                    begun = across;
                } else if (!covered && !Double.isNaN(begun)) {
                    strips.add(new Bounds(new Spot(begun, prism.bottom(), along),
                            new Spot(Math.min(across, flat.maxX()), prism.top(), far)));
                    begun = Double.NaN;
                }
            }
        }
        return strips;
    }
}
