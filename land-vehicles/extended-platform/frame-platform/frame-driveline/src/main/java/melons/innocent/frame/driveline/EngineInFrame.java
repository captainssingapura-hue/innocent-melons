package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.spec.EngineShelf;
import melons.innocent.frame.spec.PickupFrame;
import melons.innocent.glm.core.Carrying;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.glm.core.Platform;
import melons.innocent.glm.engine.DeepSump;
import melons.innocent.glm.engine.CastBlock;
import melons.innocent.glm.engine.EngineFigures;
import melons.innocent.glm.engine.EngineInternals;
import melons.innocent.glm.engine.EngineRange;
import melons.innocent.vehiclelab.forms.Shapes;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * An engine of the GLM's range in a ladder frame, lengthwise, its timing end ahead: its crank's line down the middle,
 * tipped down a little behind, so the propeller shaft from the gearbox bends less at its joints. On each side a rubber
 * mount stands on the frame's bracket, and an arm goes from it to the block; its oil pan under it, shallow enough to
 * leave room for a front differential.
 *
 * @param frame  the frame it is in
 * @param engine which engine
 */
public record EngineInFrame(PickupFrame frame, EngineFigures engine) {

    /** How high the crank's line is at its mounts over the bottom of the rails' straight middle; how far tipped. */
    private static final double CRANK = 34;
    private static final double TIPPED = 3;
    /** How deep its oil pan is. */
    private static final double SUMP = 6.5;
    /** How far its block's boss stands out past its middle; the bolt in it. */
    private static final double BOSS = 1.5;
    private static final double BOLT = 1.1;
    private static final double RUBBER = 3;
    private static final double RUBBER_HIGH = 4;
    private static final double ARM = 1.6;
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final Making CAST = new Making(new Made(Material.ALUMINIUM, true));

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
        final EngineShelf shelf = frame.engineShelf();
        final Vec3 seat = new Vec3(shelf.out(), shelf.up(), shelf.along());
        final Vec3 top = seat.plus(new Vec3(0, RUBBER_HIGH, 0));
        final Vec3 boss = block.point("mount, right").at();
        final Shapes shapes = new Shapes(16);
        final Part rubber = SOFT.part("engine mount", Group.ENGINE, true, named("foot", seat, "top", top),
                shapes.drum(seat, top, RUBBER)).as(new DriveParts.EngineMount());
        final Vec3 face = boss.plus(new Vec3(BOSS + 0.02, 0, 0));
        final Vec3 pad = face.plus(new Vec3(1.6, 0, 0));
        final Mesh form = shapes.joined(List.of(shapes.drum(top, top.plus(new Vec3(0, 1.2, 0)), RUBBER + 0.5),
                shapes.pipe(List.of(top.plus(new Vec3(0, ARM + 0.2, 0)), pad), ARM), shapes.drum(face, pad, 3),
                shapes.drum(boss, face, BOLT)));
        final Part arm = CAST.part("engine mount arm", Group.ENGINE, true, named("mount", top, "block", boss), form)
                .as(new DriveParts.EngineMountArm());
        final List<Connection> joined = new ArrayList<>();
        joined.add(new Connection("engine mount", bare.named(EngineShelf.NAME), "mount", rubber, "foot",
                Joining.BOLTED));
        joined.add(new Connection("engine mount arm", rubber, "top", arm, "mount", Joining.BUSHED));
        joined.add(new Connection("engine on its mounts", arm, "block", block, "mount, right", Joining.BOLTED));
        joined.addAll(carried.connections());
        joined.add(new Connection("oil pan under the block", block, "crank, front",
                carrying().carried(new DeepSump(engine, SUMP).part()), "crank, front", Joining.BOLTED));
        return joined;
    }

    /** It, covered, turned end for end and set where it goes along: its mounts over the frame's brackets. */
    private Platform carried() {
        return carrying().carried(new EngineInternals(engine).platform(true));
    }

    /** What carries it, and what is bolted behind it, from its own frame into the vehicle's. */
    Carrying carrying() {
        final Vec3 mount = new CastBlock(engine).mount();
        final double down = Math.sin(Math.toRadians(TIPPED));
        final double level = Math.cos(Math.toRadians(TIPPED));
        return new Carrying(new Mat4(new double[] {-1, 0, 0, 0,
            0, level, -down, frame.ground() + CRANK + down * mount.z(),
            0, -down, -level, frame.engineShelf().along() + level * mount.z(), 0, 0, 0, 1}));
    }

    /** What tips as far what is on the engine's front, about its crank's line where its block begins. */
    Carrying ahead() {
        return tipped(carrying().at(new Vec3(0, 0, 0)));
    }

    /** What tips the gearbox and all behind it as far, about where the engine ends. */
    Carrying behind() {
        return tipped(rear());
    }

    /** Tipped as the engine is about {@code at}, ahead still ahead. */
    private Carrying tipped(final Vec3 at) {
        final double down = Math.sin(Math.toRadians(TIPPED));
        final double level = Math.cos(Math.toRadians(TIPPED));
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
