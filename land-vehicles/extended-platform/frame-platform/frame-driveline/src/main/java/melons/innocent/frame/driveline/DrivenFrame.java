package melons.innocent.frame.driveline;
import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.driveline.PropellerShaft;
import melons.innocent.extended.travel.Hinge;

import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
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
public record DrivenFrame(RollingFrame rolling, EngineFigures figures) implements DrivenPickup {

    private static final Vec3 AHEAD = new Vec3(0, 0, 1);
    /** How fast its radiator's fans turn, driven by motors of their own: an estimate. */
    private static final double FANS = 2_100;

    /** With the V6. */
    public DrivenFrame(final RollingFrame rolling) {
        this(rolling, PickupEngine.V6.figures());
    }

    @Override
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

    @Override
    public RearDrive drive() {
        return new RearDrive(rolling.frame(), engine().behind(), rolling.rear());
    }

    /** What carries it to the front wheels. */
    public FrontDrive front() {
        return new FrontDrive(rolling.frame(), drive().front());
    }

    @Override
    public Posture posed(final Wheels front, final Wheels back) {
        final RearEnd rear = rolling.rear();
        final Map<String, Posture.Placed> shafts = new LinkedHashMap<>();
        shafts.put("right " + FrontDrive.HALF, new Posture.Placed(front().half(front.right())));
        shafts.put("left " + FrontDrive.HALF, new Posture.Placed(new Mirrored(front().half(front.left())).mesh()));
        shafts.put(RearDrive.SHAFT, new Posture.Placed(drive().shaft().mesh(rear.flange(back.left(), back.right()))));
        return rolling.frontPosed(front.left(), front.right()).with(rear.posed(back.left(), back.right()))
                .with(new Posture(shafts));
    }

    @Override
    public List<Spinning> ahead() {
        final BeltTurning belt = new BeltTurning(engine(), new BeltDriven(engine()).layout());
        final Vec3 fan = new Fans(new Cooling(new BeltDriven(engine())).support().radiator()).motor();
        return List.of(belt.of(BeltDriven.CRANK, BeltLayout.What.CRANK),
                belt.of(Accessories.IDLER, BeltLayout.What.IDLER),
                belt.of(BeltDriven.ALTERNATOR, BeltLayout.What.ALTERNATOR),
                belt.of(Accessories.UPPER_IDLER, BeltLayout.What.UPPER_IDLER),
                belt.of(BeltDriven.PUMP, BeltLayout.What.PUMP),
                belt.of(BeltDriven.COMPRESSOR, BeltLayout.What.COMPRESSOR),
                belt.of(BeltDriven.TENSIONER, BeltLayout.What.TENSIONER),
                new Spinning("right " + Fans.FAN, new Hinge(fan, AHEAD), TurningParts.FAN, 1),
                new Spinning("left " + Fans.FAN, new Hinge(new Vec3(-fan.x(), fan.y(), fan.z()), AHEAD),
                        TurningParts.FAN, -1));
    }

    @Override
    public double fans(final double revs, final boolean fires) {
        return fires ? FANS : 0;
    }

    /** It is held at both ends, whatever the wheels do. */
    @Override
    public Mesh frontShaft(final Wheels front, final double turn) {
        final PropellerShaft shaft = front().shaft();
        return shaft.mesh(shaft.to(), turn);
    }

    EngineInFrame engine() {
        return new EngineInFrame(rolling.frame(), figures);
    }
}
