package melons.innocent.frame.driveline;

import melons.innocent.extended.travel.Posture;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.axles.RearEnd;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.frame.model.FrameSoFar;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Mirrored;
import melons.innocent.glm.core.Platform;
import melons.innocent.glm.engine.EngineFigures;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The light pickup's frame on its axles with what drives them in it: its engine, its gearbox, its transfer case and
 * what goes from that to the rear axle and to the front wheels. What its engine's belt turns, its cooling, its fuel
 * tank and its exhaust are in it too.
 *
 * @param rolling the frame on its axles
 * @param figures its engine's figures, one in a V
 */
public record DrivenFrame(RollingFrame rolling, EngineFigures figures) {

    /** How far up from where they stand an axle's two wheels are, against the frame, in centimetres. */
    public record Wheels(double left, double right) {
    }

    /** With the V6. */
    public DrivenFrame(final RollingFrame rolling) {
        this(rolling, PickupEngine.V6.figures());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Platform bare = rolling.platform();
        final InFrame made = new InFrame(bare);
        final EngineInFrame engine = engine();
        final List<Connection> joined = new ArrayList<>(bare.connections());
        final List<Connection> mounted = engine.joined(made);
        joined.addAll(mounted);
        joined.addAll(drive().joined(made, mounted.get(2).carried()));
        joined.addAll(front().joined(new InFrame(new Platform("so far", bare.root(), joined))));
        joined.addAll(new FuelTank(rolling.frame()).joined(made));
        final BeltDriven driven = new BeltDriven(engine);
        joined.addAll(driven.joined(new InFrame(new Platform("so far", bare.root(), joined))));
        joined.addAll(new Cooling(driven).joined(new InFrame(new Platform("so far", bare.root(), joined))));
        joined.addAll(new Exhaust(engine).joined(new InFrame(new Platform("so far", bare.root(), joined))));
        return new Platform("The pickup's frame, driven", bare.root(), joined);
    }

    /** What carries the engine's turning to the rear axle. */
    public RearDrive drive() {
        return new RearDrive(rolling.frame(), engine().behind(), rolling.rear());
    }

    /** What carries it to the front wheels. */
    public FrontDrive front() {
        return new FrontDrive(rolling.frame(), drive().front());
    }

    /**
     * Where all that goes with its wheels has got to, the shafts that drive them too.
     *
     * @param front how far up from where they stand its front wheels are
     * @param back  and its rear ones
     */
    public Posture posed(final Wheels front, final Wheels back) {
        final RearEnd rear = rolling.rear();
        final Map<String, Posture.Placed> shafts = new LinkedHashMap<>();
        shafts.put("right " + FrontDrive.HALF, new Posture.Placed(front().half(front.right())));
        shafts.put("left " + FrontDrive.HALF, new Posture.Placed(new Mirrored(front().half(front.left())).mesh()));
        shafts.put(RearDrive.SHAFT, new Posture.Placed(drive().shaft().mesh(rear.flange(back.left(), back.right()))));
        return rolling.frontPosed(front.left(), front.right()).with(rear.posed(back.left(), back.right()))
                .with(new Posture(shafts));
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return new FrameSoFar(rolling.frame()).stood(platform());
    }

    private EngineInFrame engine() {
        return new EngineInFrame(rolling.frame(), figures);
    }
}
