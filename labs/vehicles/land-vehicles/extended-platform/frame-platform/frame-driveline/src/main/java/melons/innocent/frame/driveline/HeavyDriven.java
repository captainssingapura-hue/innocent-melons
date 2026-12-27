package melons.innocent.frame.driveline;
import com.example.fxsuite.vulkan.form.Mesh;
import melons.innocent.extended.cooling.EngineFan;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.axles.RollingFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.moving.Hinge;
import melons.innocent.parts.moving.Posture;
import melons.innocent.parts.moving.Spinning;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.TruckEngines;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The heavy pickup's frame on its axles with what drives it in it, as far as that is made.
 *
 * @param rolling the frame on its axles
 * @param figures its engine's figures
 */
public record HeavyDriven(RollingFrame rolling, EngineFigures figures) implements DrivenPickup {

    /** How much of the water pump's turning its fan's clutch lets through, the engine warm: an estimate. */
    private static final double GRIPS = 0.7;

    /** With the petrol V8. */
    public HeavyDriven(final RollingFrame rolling) {
        this(rolling, new TruckEngines().v8());
    }

    @Override
    public Platform platform() {
        final Platform bare = rolling.platform();
        final InFrame made = new InFrame(bare);
        final List<Connection> joined = new ArrayList<>(bare.connections());
        final List<Connection> mounted = engine().joined(made);
        joined.addAll(mounted);
        joined.addAll(drive().joined(made, mounted.get(2).carried()));
        joined.addAll(front().joined(new InFrame(new Platform("so far", bare.root(), joined))));
        joined.addAll(new HeavyTank(rolling.frame()).joined(made));
        final HeavyBelts belts = belts();
        joined.addAll(belts.joined(new InFrame(new Platform("so far", bare.root(), joined))));
        joined.addAll(new HeavyCooling(belts).joined(new InFrame(new Platform("so far", bare.root(), joined))));
        joined.addAll(new HeavyExhaust(engine()).joined(new InFrame(new Platform("so far", bare.root(), joined))));
        return new Platform("The heavy pickup's frame, driven", bare.root(), joined);
    }

    @Override
    public RearDrive drive() {
        return new RearDrive(rolling.frame(), engine().behind(), rolling.rear());
    }

    /** What carries it on to the front one. */
    public HeavyFrontDrive front() {
        return new HeavyFrontDrive(rolling, drive().front());
    }

    /** What its engine turns by the belts on its front. */
    public HeavyBelts belts() {
        return new HeavyBelts(engine());
    }

    @Override
    public Posture posed(final Wheels front, final Wheels back) {
        final Map<String, Posture.Placed> shafts = new LinkedHashMap<>();
        shafts.put(HeavyFrontDrive.SHAFT, new Posture.Placed(frontShaft(front, 0)));
        shafts.put(RearDrive.SHAFT, new Posture.Placed(drive().shaft().mesh(
                rolling.rear().flange(back.left(), back.right()))));
        return rolling.frontPosed(front.left(), front.right()).with(rolling.rear().posed(back.left(), back.right()))
                .with(new Posture(shafts));
    }

    /** Its two belts' pulleys, and the fan with its clutch, which turn about the water pump's line. */
    @Override
    public List<Spinning> ahead() {
        final BeltTurning main = new BeltTurning(engine(), belts().main());
        final Hinge pump = main.about(BeltLayout.What.PUMP);
        return List.of(main.of(BeltDriven.CRANK, BeltLayout.What.CRANK),
                main.of(BeltDriven.TENSIONER, BeltLayout.What.TENSIONER),
                main.of(BeltDriven.PUMP, BeltLayout.What.PUMP),
                main.of(Accessories.UPPER_IDLER, BeltLayout.What.UPPER_IDLER),
                main.of(BeltDriven.ALTERNATOR, BeltLayout.What.ALTERNATOR),
                main.of(Accessories.IDLER, BeltLayout.What.IDLER),
                main.of(HeavyBelts.STEERING, BeltLayout.What.STEERING),
                new BeltTurning(engine(), belts().climate()).of(BeltDriven.COMPRESSOR, BeltLayout.What.COMPRESSOR),
                new Spinning(EngineFan.CLUTCH, pump, TurningParts.FAN, 1),
                new Spinning(Fans.FAN, pump, TurningParts.FAN, 1));
    }

    @Override
    public double fans(final double revs, final boolean fires) {
        return GRIPS * revs * belts().main().faster(belts().main().pump());
    }

    @Override
    public Mesh frontShaft(final Wheels front, final double turn) {
        return front().shaft().mesh(front().axle(front.left(), front.right()), turn);
    }

    EngineInFrame engine() {
        return new EngineInFrame(rolling.frame(), figures);
    }
}
