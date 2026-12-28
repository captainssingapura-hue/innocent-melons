package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.core.collision.Body;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Made;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Umbrella;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.PartAt;

/**
 * The room a machine fills, found from the parts it is put together of: a box to each length of it as high as its parts
 * are there, so a car's bonnet is low and its roof is high; lengths about as high as each other are one. In the frame of
 * where its middle meets the road, ahead along and its right across. A mirror is not counted: it folds.
 *
 * @param body that
 */
record Filled(Body body) {

    /** How many lengths it is looked at in; how much two may differ and be one; how far off the road it is, in all. */
    private static final int LENGTHS = 10;
    private static final double ALIKE = 15;
    private static final double CLEAR = 25;
    /** How far off the road it is taken to be where it stands: under it there is no way for anyone. */
    private static final double STANDS = 5;

    /** Of {@code built}, which {@code carried} takes to that frame, reaching {@code reach} metres either side. */
    Filled(final Assembled built, final Mat4 carried, final double reach) {
        this(new Body(new Lengths(built, carried).boxes(reach * 100)));
    }

    /** A machine's parts, length by length. */
    private static final class Lengths {

        private final double[] high = new double[LENGTHS];
        private double back = Double.POSITIVE_INFINITY;
        private double front = Double.NEGATIVE_INFINITY;

        private Lengths(final Assembled built, final Mat4 carried) {
            final List<double[]> spots = new ArrayList<>();
            for (final Map.Entry<PartAt, Vec3> one : built.placed().entrySet()) {
                for (final Vec3 corner : one.getKey().shape().form().points()) {
                    final Vec3 at = corner.plus(one.getValue());
                    final double[] spot = {along(carried, 1, at), along(carried, 2, at)};
                    spots.add(spot);
                    back = Math.min(back, spot[1]);
                    front = Math.max(front, spot[1]);
                }
            }
            for (final double[] spot : spots) {
                final int length = (int) Math.min(LENGTHS - 1, LENGTHS * (spot[1] - back) / (front - back));
                high[length] = Math.max(high[length], spot[0]);
            }
        }

        private double along(final Mat4 carried, final int way, final Vec3 at) {
            return carried.at(way, 0) * at.x() + carried.at(way, 1) * at.y() + carried.at(way, 2) * at.z() + carried
                    .at(way, 3);
        }

        private List<Bounds> boxes(final double reach) {
            final List<Bounds> boxes = new ArrayList<>();
            int from = 0;
            for (int length = 1; length <= LENGTHS; length++) {
                if (length == LENGTHS || Math.abs(high[length] - high[from]) > ALIKE) {
                    double top = CLEAR + 1;
                    for (int one = from; one < length; one++) {
                        top = Math.max(top, high[one]);
                    }
                    boxes.add(new Bounds(new Spot(-reach, CLEAR, at(from)), new Spot(reach, top, at(length))));
                    from = length;
                }
            }
            return boxes;
        }

        private double at(final int length) {
            return back + (front - back) * length / LENGTHS;
        }
    }

    /** It standing, as a thing of the scene: whoever goes about is barred by it as by anything else. */
    Umbrella standing() {
        final Map<String, Umbrella.Fitted> parts = new TreeMap<>();
        for (final Bounds box : body.boxes()) {
            parts.put("length " + (parts.size() + 1), new Umbrella.Fitted(new Frame(), new Plain(new Bounds(new Spot(box
                    .least().across(), STANDS, box.least().along()), box.most()))));
        }
        return new Made(parts);
    }
}
