package melons.innocent.demos.roads.ride;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import com.example.fxsuite.vulkan.device.Card;
import com.example.fxsuite.vulkan.device.Pass;
import com.example.fxsuite.vulkan.shade.Laid;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import com.example.fxsuite.vulkan.view.Camera;
import melons.innocent.core.motion.Spot;
import melons.innocent.glm.bench.OnShow;
import melons.innocent.glm.bench.PlatformDrawn;
import melons.innocent.parts.core.PartAt;
import melons.innocent.vehicles.mocks.Cargo;
import melons.innocent.vehicles.mocks.Parted;
import melons.innocent.vehicles.mocks.Shape;

/**
 * What hangs under an aircraft, on the card: the load and its slings where it is, and its rope from the hook to it.
 *
 * @param shapes which shape each part of the rope is
 * @param ropes  that on the card
 * @param seen   how the rope is seen
 * @param drawn  the load
 * @param shown  how that is seen
 */
record LoadSeen(List<PartAt> shapes, PlatformDrawn ropes, OnShow seen, PlatformDrawn drawn, OnShow shown)
        implements AutoCloseable {

    /** Of how many pieces the rope is, each straight. */
    private static final int PIECES = 10;
    private static final double CM = 100;

    /** {@code cargo}, its slings coming together so far over its middle, in metres, put on {@code card}. */
    LoadSeen(final Cargo cargo, final double ring, final Card card, final Laid laid) {
        this(new Parted(cargo.rope(PIECES)), new Parted(cargo.shapes(ring)), card, laid);
    }

    private LoadSeen(final Parted rope, final Parted load, final Card card, final Laid laid) {
        this(List.copyOf(rope.built().placed().keySet()), new PlatformDrawn(card, laid, rope.built()), new MockSeen(
                rope).shown(), new PlatformDrawn(card, laid, load.built()), new MockSeen(load).shown());
    }

    /** It by {@code pass} as {@code camera} sees it, as {@code it} has it. */
    void drawn(final Pass pass, final Camera camera, final Loaded.Shown it) {
        drawn.drawn(pass, camera, shown, placed(it.at(), way(it, new Spot(1, 0, 0)), way(it, new Spot(0, 1, 0)), way(it,
                new Spot(0, 0, 1))), part -> new Mat4());
        if (it.on()) {
            final Function<PartAt, Mat4> pieces = pieces(it);
            ropes.drawn(pass, camera, seen, new Mat4(), pieces);
        }
    }

    private Vec3 way(final Loaded.Shown it, final Spot own) {
        final Spot way = it.turned().turned(own);
        return new Vec3(way.across(), way.up(), way.along());
    }

    /** Each piece of the rope from one spot of it to the next: straight, pulled, and hanging through as it is not. */
    private Function<PartAt, Mat4> pieces(final Loaded.Shown it) {
        final Vec3 ring = it.at().plus(way(it, new Spot(0, it.ring() * CM, 0)));
        final Vec3 off = ring.minus(it.hook());
        final double slack = Math.max(0, it.rope() * CM - off.length());
        final double level = Math.hypot(off.x(), off.z());
        // as deep as a rope so much longer than its ends are apart hangs, but not under where it is made fast
        final double through = Math.min(Math.sqrt(3 * level * slack / 8), level / 4);
        final List<Vec3> spots = new ArrayList<>();
        for (int k = 0; k <= PIECES; k++) {
            final double on = (double) k / PIECES;
            spots.add(it.hook().plus(off.times(on)).minus(new Vec3(0, 4 * through * on * (1 - on), 0)));
        }
        return part -> {
            final int k = shapes.indexOf(part);
            return between(spots.get(k), spots.get(k + 1));
        };
    }

    /** What makes a piece a metre high about nothing into one from {@code one} to {@code other}. */
    private Mat4 between(final Vec3 one, final Vec3 other) {
        final Vec3 along = other.minus(one);
        final Vec3 up = along.unit();
        final Vec3 right = (Math.abs(up.z()) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1)).cross(up).unit();
        return placed(one.plus(other).times(0.5), right, along.times(1 / CM), right.cross(up));
    }

    private Mat4 placed(final Vec3 at, final Vec3 right, final Vec3 up, final Vec3 ahead) {
        return new Mat4(new double[] {right.x(), up.x(), ahead.x(), at.x(), right.y(), up.y(), ahead.y(), at.y(), right
                .z(), up.z(), ahead.z(), at.z(), 0, 0, 0, 1});
    }

    @Override
    public void close() {
        drawn.close();
        ropes.close();
    }
}
