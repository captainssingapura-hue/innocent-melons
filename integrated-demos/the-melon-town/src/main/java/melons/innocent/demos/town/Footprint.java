package melons.innocent.demos.town;

import com.example.fxsuite.avatar.build.Point;
import com.example.fxsuite.avatar.sim.Prism;
import com.example.fxsuite.avatar.sim.Vec2;
import com.example.fxsuite.avatar.sim.Volume;
import com.example.fxsuite.building.Structure;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.demos.village.Built;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.function.ToDoubleFunction;

/**
 * Where a building stands on the ground, seen from above: the least and the most it reaches across and along, in
 * centimetres.
 *
 * @param across0 its least across
 * @param across1 its most across
 * @param along0  its least along
 * @param along1  its most along
 */
record Footprint(double across0, double across1, double along0, double along1) {

    /** Where {@code built} stands, worked out from what of it is in the way, wherever it stands and however turned. */
    Footprint(final Built built) {
        this(new Corners(built.inTheWay()));
    }

    /** What {@code structure} covers of the ground in its own frame, by all that it is made of. */
    Footprint(final Structure structure) {
        this(new Reaching(structure).over(Point::across), new Reaching(structure).over(Point::along));
    }

    private Footprint(final DoubleSummaryStatistics across, final DoubleSummaryStatistics along) {
        this(across.getMin(), across.getMax(), along.getMin(), along.getMax());
    }

    /** How far the corners of a structure reach, one way or another. */
    private record Reaching(Structure structure) {

        DoubleSummaryStatistics over(final ToDoubleFunction<Point> way) {
            return structure.solids().stream().flatMap(solid -> solid.corners().stream()).mapToDouble(way)
                    .summaryStatistics();
        }
    }

    private Footprint(final Corners corners) {
        this(corners.least(true), corners.most(true), corners.least(false), corners.most(false));
    }

    /** The same footprint, of a thing in its own frame, standing where {@code placed} takes that frame. */
    Footprint placed(final Mat4 placed) {
        double x0 = Double.POSITIVE_INFINITY;
        double x1 = Double.NEGATIVE_INFINITY;
        double z0 = Double.POSITIVE_INFINITY;
        double z1 = Double.NEGATIVE_INFINITY;
        for (final double across : new double[] {across0, across1}) {
            for (final double along : new double[] {along0, along1}) {
                final Vec3 at = placed.clip(new Vec3(across, 0, along)).shown();
                x0 = Math.min(x0, at.x());
                x1 = Math.max(x1, at.x());
                z0 = Math.min(z0, at.z());
                z1 = Math.max(z1, at.z());
            }
        }
        return new Footprint(x0, x1, z0, z1);
    }

    /** How far across it reaches. */
    double wide() {
        return across1 - across0;
    }

    /** How far along it reaches. */
    double deep() {
        return along1 - along0;
    }

    /** Whether it and {@code other} overlap, each grown by {@code apart} all round. */
    boolean meets(final Footprint other, final double apart) {
        return across0 - apart < other.across1 && other.across0 - apart < across1
                && along0 - apart < other.along1 && other.along0 - apart < along1;
    }

    /** The same moved so far across and along. */
    Footprint moved(final double across, final double along) {
        return new Footprint(across0 + across, across1 + across, along0 + along, along1 + along);
    }

    /**
     * The corners of what of a building is in the way, read for the least and the most of them.
     *
     * @param volumes what of it is in the way, standing
     */
    private record Corners(List<Volume> volumes) {

        double least(final boolean across) {
            double least = Double.POSITIVE_INFINITY;
            for (final Volume volume : volumes) {
                for (final Vec2 corner : ((Prism) volume).outline()) {
                    least = Math.min(least, across ? corner.x() : corner.z());
                }
            }
            return least;
        }

        double most(final boolean across) {
            double most = Double.NEGATIVE_INFINITY;
            for (final Volume volume : volumes) {
                for (final Vec2 corner : ((Prism) volume).outline()) {
                    most = Math.max(most, across ? corner.x() : corner.z());
                }
            }
            return most;
        }
    }
}
