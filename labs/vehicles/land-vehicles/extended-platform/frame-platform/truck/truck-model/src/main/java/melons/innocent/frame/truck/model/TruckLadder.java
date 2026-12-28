package melons.innocent.frame.truck.model;

import com.example.fxsuite.taxonomy.Leaf;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.model.MadeLadder;
import melons.innocent.frame.truck.spec.CouplingMounts;
import melons.innocent.frame.truck.spec.EndBar;
import melons.innocent.frame.truck.spec.EyeHanger;
import melons.innocent.frame.truck.spec.GussetedCrossmember;
import melons.innocent.frame.truck.spec.Horn;
import melons.innocent.frame.truck.spec.TandemMounts;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Assembled;
import melons.innocent.parts.core.Assembly;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.PartAt;
import melons.innocent.parts.core.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A truck's frame as far as it is made: its two rails, the crossmembers bolted between them by their plates, the bar
 * under the engine, what the radiator stands in, what the engine stands on, what closes it at its back, ahead of the
 * rails their horns and the bumper's crossmember, and what its axles, its exhaust, its tanks, its cab and its
 * coupling or its body are carried by; put together from the crossmember the first rear axle hangs by.
 *
 * @param frame the frame's figures
 */
public record TruckLadder(TruckFrame frame) implements MadeLadder {

    /** The long sleeper tractor's. */
    public TruckLadder() {
        this(new TruckFrame());
    }

    /** It as its parts and how they are joined. */
    public Platform platform() {
        final Part rail = new TruckRail(frame).part();
        final Part horn = new FrontHorn(frame).part();
        final Part root = new BeamBar(frame, frame.root()).part();
        final List<Connection> joined = new ArrayList<>();
        joined.add(new Connection("rail on the " + root.name(), root, BeamBar.RAIL, rail, root.name(),
                Joining.BOLTED));
        for (final GussetedCrossmember c : frame.crossmembers()) {
            final Part beam = c.name().equals(root.name()) ? root : new BeamBar(frame, c).part();
            if (beam != root) {
                joined.add(on(rail, c.name(), beam, BeamBar.RAIL));
            }
            joined.add(on(beam, BeamBar.OVER, new Gusset(frame, c, true).part(), Gusset.CORNER));
            joined.add(on(beam, BeamBar.UNDER, new Gusset(frame, c, false).part(), Gusset.CORNER));
        }
        frame.dipped().forEach(bar -> joined.add(on(rail, bar.name(), new DippedBar(frame, bar).part(),
                BeamBar.RAIL)));
        frame.mounts().forEach(by -> joined.add(on(rail, by.name(), new MountStand(frame, by).part(),
                MountStand.RAIL)));
        joined.add(on(rail, EndBar.NAME, new ClosingBar(frame).part(), BeamBar.RAIL));
        joined.add(on(rail, Horn.NAME, horn, FrontHorn.RAIL));
        for (final EyeHanger hanger : List.of(frame.steer().front(), frame.steer().back())) {
            joined.add(on(rail, hanger.name(), new ShelfHanger(frame, hanger).part(), ShelfHanger.RAIL));
        }
        joined.add(on(rail, frame.steer().damper().name(), new RailStud(frame, frame.steer().damper()).part(),
                RailStud.RAIL));
        frame.rear().forEach(by -> joined.addAll(rear(rail, by)));
        frame.exhaust().arms().forEach(by -> joined.add(on(rail, by.name(), new ExhaustArm(frame, by).part(),
                ExhaustArm.RAIL + ", right")));
        frame.exhaust().pipes().forEach(by -> joined.add(on(rail, by.name(), new RingHanger(frame, by).part(),
                RingHanger.RAIL + ", right")));
        joined.addAll(hung(rail));
        frame.coupling().ifPresent(by -> joined.add(on(rail, CouplingMounts.ANGLE, new CouplingAngle(frame, by).part(),
                CouplingAngle.RAIL)));
        final CabHolder cab = new CabHolder(frame);
        joined.add(on(rail, frame.cab().front().name(), cab.front(), CabHolder.RAIL));
        joined.add(on(rail, frame.cab().rear().ledge().name(), cab.rear(), CabHolder.RAIL));
        final BodyHolder holds = new BodyHolder(frame);
        frame.body().ifPresent(by -> {
            by.brackets().forEach(b -> joined.add(on(rail, b.name(), holds.bracket(b), BodyHolder.RAIL)));
            by.plates().forEach(p -> joined.add(on(rail, p.name(), holds.plate(p), BodyHolder.RAIL)));
        });
        joined.add(on(horn, FrontHorn.BUMPER, new FrontBar(frame).part(), FrontBar.HORN));
        joined.add(on(horn, FrontHorn.SLING, new SlungBar(frame).part(), SlungBar.HORN));
        return new Platform("The truck's frame, so far", root, joined);
    }

    /** What the tanks are carried by, on the {@code rail}. */
    private List<Connection> hung(final Part rail) {
        final List<Connection> joined = new ArrayList<>();
        frame.hung().cradles().forEach(by -> joined.add(on(rail, by.name(), new TankCradle(frame, by).part(),
                TankCradle.RAIL)));
        frame.hung().rings().forEach(by -> joined.add(on(rail, by.name(), new RingHanger(frame, by).part(),
                RingHanger.RAIL + ", right")));
        frame.hung().trays().forEach(by -> joined.add(on(rail, by.name(), new HungTray(frame, by).part(),
                HungTray.RAIL + ", right")));
        return joined;
    }

    /** What a rear axle is carried by, on the {@code rail}. */
    private List<Connection> rear(final Part rail, final TandemMounts by) {
        return List.of(on(rail, by.hanger().name(), new ShelfHanger(frame, by.hanger()).part(), ShelfHanger.RAIL),
                on(rail, by.shelf().name(), new ShelfPlate(frame, by.shelf()).part(), ShelfPlate.RAIL),
                on(rail, by.damper().name(), new RailStud(frame, by.damper()).part(), RailStud.RAIL),
                on(rail, by.rod().name(), new RodEars(frame, by.rod()).part(), RodEars.RAIL));
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    @Override
    public Assembled assembled() {
        return stood(platform());
    }

    @Override
    public TruckLadder thickened(final Leaf<?> part, final double centimetres) {
        return new TruckLadder(frame.thickened(part, centimetres));
    }

    /** {@code platform}, this frame the root of it, put together so. */
    public Assembled stood(final Platform platform) {
        final Assembled made = new Assembly(platform).assembled();
        final Vec3 at = new BeamBar(frame, frame.root()).at();
        final Map<PartAt, Vec3> placed = new HashMap<>();
        made.placed().forEach((part, where) -> placed.put(part, where.plus(at)));
        return new Assembled(placed, made.gaps(), made.unreached());
    }

    /** {@code carried} bolted on {@code carrier}, at its point {@code at}. */
    private Connection on(final Part carrier, final String at, final Part carried, final String to) {
        return new Connection(carried.name() + " on the " + carrier.name(), carrier, at, carried, to, Joining.BOLTED);
    }
}
