package melons.innocent.frame.model;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.frame.spec.EndBar;
import melons.innocent.frame.spec.EyeHanger;
import melons.innocent.frame.spec.GussetedCrossmember;
import melons.innocent.frame.spec.Horn;
import melons.innocent.frame.spec.TandemMounts;
import melons.innocent.frame.spec.TruckFrame;
import melons.innocent.glm.core.Assembled;
import melons.innocent.glm.core.Assembly;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.PartAt;
import melons.innocent.glm.core.Platform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A truck's frame as far as it is made: its two rails, the crossmembers bolted between them by their plates, the bar
 * under the radiator, what closes it at its back, ahead of the rails their horns and the bumper's crossmember, and what
 * its axles are carried by; put together from the crossmember the first rear axle hangs by.
 *
 * @param frame the frame's figures
 */
public record TruckLadder(TruckFrame frame) {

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
        joined.add(on(rail, TruckFrame.RADIATOR, new RadiatorBar(frame).part(), BeamBar.RAIL));
        joined.add(on(rail, EndBar.NAME, new ClosingBar(frame).part(), BeamBar.RAIL));
        joined.add(on(rail, Horn.NAME, horn, FrontHorn.RAIL));
        for (final EyeHanger hanger : List.of(frame.steer().front(), frame.steer().back())) {
            joined.add(on(rail, hanger.name(), new ShelfHanger(frame, hanger).part(), ShelfHanger.RAIL));
        }
        joined.add(on(rail, frame.steer().damper().name(), new RailStud(frame, frame.steer().damper()).part(),
                RailStud.RAIL));
        frame.rear().forEach(by -> joined.addAll(rear(rail, by)));
        joined.add(on(horn, FrontHorn.BUMPER, new FrontBar(frame).part(), FrontBar.HORN));
        return new Platform("The truck's frame, so far", root, joined);
    }

    /** What a rear axle is carried by, on the {@code rail}. */
    private List<Connection> rear(final Part rail, final TandemMounts by) {
        return List.of(on(rail, by.hanger().name(), new ShelfHanger(frame, by.hanger()).part(), ShelfHanger.RAIL),
                on(rail, by.shelf().name(), new ShelfPlate(frame, by.shelf()).part(), ShelfPlate.RAIL),
                on(rail, by.damper().name(), new RailStud(frame, by.damper()).part(), RailStud.RAIL),
                on(rail, by.rod().name(), new RodEars(frame, by.rod()).part(), RodEars.RAIL));
    }

    /** It put together: the ground at nought, and the front axle's line at nought along. */
    public Assembled assembled() {
        return stood(platform());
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
