package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.model.EngineStand;
import melons.innocent.frame.pickup.spec.PickupFrame;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.petrol.CastBlock;
import melons.innocent.powertrain.petrol.DeepSump;
import melons.innocent.powertrain.petrol.EngineFigures;
import melons.innocent.powertrain.petrol.EngineInternals;
import melons.innocent.powertrain.petrol.EngineRange;
import melons.innocent.powertrain.petrol.RearSump;
import melons.innocent.powertrain.petrol.front.OneBelt;
import melons.innocent.powertrain.petrol.front.TwoBelts;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An engine in a ladder frame, lengthwise, its timing end ahead: its crank's line down the middle,
 * tipped down a little behind, so the propeller shaft from the gearbox bends less at its joints. On each side a rubber
 * mount stands on what the frame has for it, and an arm goes from it to the block; its oil pan under it, shallow where
 * the front axle's own parts need the room.
 *
 * @param frame  the frame it is in
 * @param engine which engine
 * @param seat   how it is set in it
 */
public record EngineInFrame(PickupFrame frame, EngineFigures engine, EngineSeat seat) {

    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));

    /** {@code engine}, set as a frame of that size has it. */
    public EngineInFrame(final PickupFrame frame, final EngineFigures engine) {
        this(frame, engine, new EngineSeat(frame.size()));
    }

    /** The V6. */
    public EngineInFrame(final PickupFrame frame) {
        this(frame, new EngineRange().v6());
    }

    /** Where its block ends behind, on the crank's line, and the gearbox begins. */
    public Vec3 rear() {
        return carrying().at(new Vec3(0, 0, engine.length()));
    }

    /** How it and its mounts are joined to {@code frame}'s, in the order walked. */
    List<Connection> joined(final InFrame bare) {
        final Platform carried = carried();
        final Part block = carried.root();
        final EngineStand stand = new EngineStand(frame);
        final Vec3 foot = stand.at();
        final Vec3 top = foot.plus(new Vec3(0, seat.rubberHigh(), 0));
        final Vec3 boss = block.point("mount, right").at();
        final Shapes shapes = new Shapes(16);
        final Part rubber = SOFT.part("engine mount", Group.ENGINE, true, named("foot", foot, "top", top),
                shapes.drum(foot, top, seat.rubber())).as(new DriveParts.EngineMount());
        final Vec3 face = boss.plus(new Vec3(seat.boss() + 0.02, 0, 0));
        final Vec3 pad = face.plus(new Vec3(1.6, 0, 0));
        final Mesh form = shapes.joined(List.of(shapes.drum(top, top.plus(new Vec3(0, 1.2, 0)), seat.rubber() + 0.5),
                shapes.pipe(List.of(top.plus(new Vec3(0, seat.arm() + 0.2, 0)), pad), seat.arm()),
                shapes.drum(face, pad, 3), shapes.drum(boss, face, seat.bolt())));
        final Part arm = CAST.part("engine mount arm", Group.ENGINE, true, named("mount", top, "block", boss), form)
                .as(new DriveParts.EngineMountArm());
        final List<Connection> joined = new ArrayList<>();
        joined.add(new Connection("engine mount", bare.named(stand.part()), stand.point(), rubber, "foot",
                Joining.BOLTED));
        joined.add(new Connection("engine mount arm", rubber, "top", arm, "mount", Joining.BUSHED));
        joined.add(new Connection("engine on its mounts", arm, "block", block, "mount, right", Joining.BOLTED));
        joined.addAll(carried.connections());
        joined.add(new Connection("oil pan under the block", block, "crank, front",
                carrying().carried(sump()), "crank, front", Joining.BOLTED));
        return joined;
    }

    private Part sump() {
        final EngineSeat.Sump of = seat.sump();
        return of.ahead() < of.deep() ? new RearSump(engine, of.ahead(), of.deep(), of.from(), of.slope()).part()
                : new DeepSump(engine, of.deep()).part();
    }

    /** It, covered, turned end for end and set where it goes along: its mounts over the frame's brackets. */
    private Platform carried() {
        return carrying().carried(new EngineInternals(engine).platform(true));
    }

    /** What carries it, and what is bolted behind it, from its own frame into the vehicle's. */
    Carrying carrying() {
        final Vec3 mount = new CastBlock(engine).mount();
        final double down = Math.sin(Math.toRadians(seat.tipped()));
        final double level = Math.cos(Math.toRadians(seat.tipped()));
        return new Carrying(new Mat4(new double[] {-1, 0, 0, 0,
            0, level, -down, frame.ground() + seat.crank() + down * mount.z(),
            0, -down, -level, frame.engineRest().along() + level * mount.z(), 0, 0, 0, 1}));
    }

    /** What tips as far what is on the engine's front, about its crank's line where its block begins. */
    Carrying ahead() {
        return tipped(carrying().at(new Vec3(0, 0, 0)));
    }

    /** What tips the gearbox and all behind it as far, about where the engine ends. */
    Carrying behind() {
        return tipped(rear());
    }

    /** What is on its front and turned from its crank, by one belt. */
    OneBelt oneBelt() {
        return new OneBelt(ahead(), engine.name());
    }

    /** The same by two. */
    TwoBelts twoBelts() {
        return new TwoBelts(ahead(), engine.name());
    }

    /** Tipped as the engine is about {@code at}, ahead still ahead. */
    private Carrying tipped(final Vec3 at) {
        final double down = Math.sin(Math.toRadians(seat.tipped()));
        final double level = Math.cos(Math.toRadians(seat.tipped()));
        return new Carrying(new Mat4(new double[] {1, 0, 0, at.x(), 0, level, down, at.y(), 0, -down, level, at.z(),
            0, 0, 0, 1}));
    }

    private Map<String, Vec3> named(final String a, final Vec3 at, final String b, final Vec3 bt) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(a, at);
        named.put(b, bt);
        return named;
    }
}
