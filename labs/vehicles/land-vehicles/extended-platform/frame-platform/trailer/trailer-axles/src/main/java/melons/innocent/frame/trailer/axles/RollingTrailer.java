package melons.innocent.frame.trailer.axles;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.axles.Stood;
import melons.innocent.frame.trailer.model.TrailerLadder;
import melons.innocent.frame.trailer.spec.ContainerTrailerFrame;
import melons.innocent.frame.trailer.spec.SlideHanger;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.core.Side;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A container trailer's frame on its two axles: each hung by two springs, their ends sliding under the hangers' shoes
 * and under the lever's between them, and pushed and pulled along by two rods; at its ends hubs, drum brakes and twin
 * wheels.
 *
 * @param frame the trailer's frame
 */
public record RollingTrailer(ContainerTrailerFrame frame) {

    /** The one 53 feet long, its axles at their rearmost. */
    public RollingTrailer() {
        this(new ContainerTrailerFrame());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Platform bare = new TrailerLadder(frame).platform();
        final InFrame in = new InFrame(bare);
        final List<SlideHanger> hangers = frame.axleFrame().hangers();
        final TrailerPoints points = new TrailerPoints(frame);
        final Part lever = new TrailerLever(points).part();
        final Part front = in.named(hangers.get(0).name());
        final Part middle = in.named(hangers.get(1).name());
        final Part rear = in.named(hangers.get(2).name());
        final List<Connection> joined = new ArrayList<>(bare.connections());
        joined.add(new Connection("spring lever on its hanger", middle, SlideHanger.PIVOT, lever, TrailerLever.PIVOT,
                Joining.HINGE));
        joined.addAll(axle(new TrailerAxle(points, 0), front, SlideHanger.CAM, lever, TrailerLever.AHEAD, front));
        joined.addAll(axle(new TrailerAxle(points, 1), lever, TrailerLever.BEHIND, rear, SlideHanger.CAM, middle));
        return new Platform("The container trailer's frame on its axles, so far", bare.root(), joined);
    }

    /**
     * An axle: its springs' front ends under what is {@code ahead}, their back ones {@code behind}, its rods {@code
     * held}, and what is at its ends.
     */
    private List<Connection> axle(final TrailerAxle axle, final Part ahead, final String shoe, final Part behind,
                                  final String other, final Part held) {
        final Part spring = axle.spring();
        final Part tube = axle.tube();
        final Part clamps = axle.clamps();
        final Part rod = axle.rod();
        final List<Connection> all = new ArrayList<>(List.of(
                new Connection(spring.name() + ", front", ahead, shoe, spring, TrailerLever.AHEAD, Joining.SLIDING),
                new Connection(spring.name() + ", back", behind, other, spring, TrailerLever.BEHIND, Joining.SLIDING),
                new Connection(tube.name() + " on its springs", spring, TrailerAxle.SEAT, tube, TrailerAxle.SEAT
                        + ", right", Joining.BOLTED),
                new Connection(clamps.name(), tube, TrailerAxle.SEAT + ", right", clamps, TrailerAxle.SEAT,
                        Joining.BOLTED),
                new Connection(rod.name() + ", front", held, SlideHanger.ROD, rod, TrailerLever.AHEAD, Joining.BUSHED),
                new Connection(rod.name() + ", back", tube, TrailerAxle.EAR + ", right", rod, TrailerLever.BEHIND,
                        Joining.BUSHED)));
        all.addAll(axle.ends().joined(tube));
        return all;
    }

    /** Where its right wheels stand and on which tyres. */
    public List<Stood> wheels() {
        final TrailerPoints points = new TrailerPoints(frame);
        final List<Stood> all = new ArrayList<>();
        for (int which = 0; which < 2; which++) {
            final String called = new TrailerAxle(points, which).called();
            all.add(new Stood(called + "inner", points.inner(which), TrailerPoints.TYRE));
            all.add(new Stood(called + "outer", points.outer(which), TrailerPoints.TYRE));
        }
        return all;
    }

    /** Its axles and what they hang in alone, where they stand: nothing that does not slide with them. */
    public Assembled axles() {
        final Map<PartAt, Vec3> its = new LinkedHashMap<>(assembled().placed());
        new TrailerLadder(frame).still().forEach(name -> its.keySet().removeIf(p -> p.part().name().equals(name)));
        return new Assembled(its, List.of(), List.of());
    }

    /** The first axle's right brake alone, where it stands: what of it does not go round with the wheel. */
    public Assembled brake() {
        final String called = new TrailerAxle(new TrailerPoints(frame), 0).called();
        final Map<PartAt, Vec3> its = new LinkedHashMap<>(assembled().placed());
        its.keySet().removeIf(p -> p.part().group() != Group.CALIPERS || p.side() != Side.RIGHT
                || !p.part().name().startsWith(called));
        return new Assembled(its, List.of(), List.of());
    }

    /** It put together: the ground at nought, and its pin at nought along. */
    public Assembled assembled() {
        return new Assembly(platform()).assembled();
    }
}
