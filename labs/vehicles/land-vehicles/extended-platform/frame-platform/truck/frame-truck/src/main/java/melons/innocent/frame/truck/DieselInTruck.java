package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.DriveParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.MountStand;
import melons.innocent.frame.truck.spec.MountShelf;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.powertrain.diesel.DieselSoFar;
import melons.innocent.powertrain.diesel.FrontBelts;
import melons.innocent.powertrain.twelvespeed.TwelveSpeed;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A truck's engine in its frame with its gearbox bolted behind it, both tipped down a little behind, so the shaft from
 * there bends less at its joints. They stand on four rubber mounts on the rails: two by the engine's block, two by the
 * gearbox's clutch housing.
 *
 * @param frame   the frame they are in
 * @param engine  the engine, its crank's line at nought and its block's rear face at nought along
 * @param gearbox the gearbox, that line at nought and what it is bolted by at nought along
 * @param seat    how they are set in it
 * @param belted  what of the engine its belts turn, by name, and how
 */
public record DieselInTruck(TruckFrame frame, Platform engine, Platform gearbox, DieselSeat seat,
                            Map<String, FrontBelts.Going> belted) {

    private static final Shapes SHAPES = new Shapes(20);
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final Making CAST = new Making(new Made(Material.IRON, true));
    private static final double GAP = 0.02;
    /** How far past its rubber an arm is before it goes down to the engine. */
    private static final double CLEAR = 0.1;
    /** The engine's parts that others are bolted to, as each is called after the engine itself. */
    private static final String BLOCK = " block";
    private static final String HOUSING = " flywheel housing";
    private static final String FLYWHEEL = " flywheel";
    /** The points of the engine's parts, of a mount and of its arm. */
    private static final String MOUNT = "mount, right";
    private static final String FOOT = "foot";
    private static final String TOP = "top";
    private static final String HELD = "held";

    /** The diesel and its gearbox, set as the long sleeper tractor has them. */
    public DieselInTruck(final TruckFrame frame, final DieselSoFar engine, final TwelveSpeed gearbox) {
        this(frame, engine.platform(), gearbox.platform(), new DieselSeat(), engine.belts().turning());
    }

    /** What the propeller shaft is bolted to. */
    public Flange flange() {
        final Vec3 at = within(gearbox, " output flange").point(TwelveSpeed.DRIVES).at();
        return new Flange(behind().at(at), behind().way(new Vec3(0, 0, -1)));
    }

    /** What carries the engine from its own frame into the truck's. */
    public Carrying carrying() {
        final double down = Math.sin(Math.toRadians(seat.tipped()));
        final double level = Math.cos(Math.toRadians(seat.tipped()));
        return new Carrying(new Mat4(new double[] {1, 0, 0, 0,
            0, level, down, seat.crank() + seat.rear() * down / level,
            0, -down, level, seat.rear(), 0, 0, 0, 1}));
    }

    /** Where the engine's part called {@code ending}, after what it itself is called, has {@code point}. */
    Vec3 at(final String ending, final String point) {
        return carrying().at(within(engine, ending).point(point).at());
    }

    /** What carries the gearbox. */
    public Carrying behind() {
        return new Carrying(carrying().by().times(new Mat4(within(engine, HOUSING).point("gearbox").at())));
    }

    /** How all of it is joined to the frame's {@code bare} parts, in the order walked. */
    List<Connection> joined(final InFrame bare) {
        final Platform diesel = carrying().carried(engine);
        final Platform box = behind().carried(gearbox);
        final List<Connection> joined = new ArrayList<>(mounted("front engine mount", bare, frame.mounts().getFirst(),
                within(diesel, BLOCK), new Vec3(1, 0, 0)));
        joined.addAll(diesel.connections());
        joined.add(new Connection("gearbox on the engine", within(diesel, HOUSING), "gearbox", box.root(),
                TwelveSpeed.ENGINE, Joining.BOLTED));
        joined.addAll(box.connections());
        joined.add(new Connection("clutch on the flywheel", within(diesel, FLYWHEEL), "clutch",
                within(box, " clutch pressure plate"), TwelveSpeed.FLYWHEEL, Joining.BOLTED));
        joined.addAll(mounted("rear engine mount", bare, frame.mounts().getLast(), box.root(), new Vec3(1, 0, 0)));
        return joined;
    }

    /** One pair of mounts and their arms, to {@code held} where it has its pads, which face {@code out}. */
    private List<Connection> mounted(final String name, final InFrame bare, final MountShelf on, final Part held,
                                     final Vec3 out) {
        final Vec3 foot = new Vec3(on.out(), on.up(), on.along());
        final Vec3 top = foot.plus(new Vec3(0, seat.high(), 0));
        final Vec3 pad = held.point(MOUNT).at();
        final Part rubber = SOFT.part(name, Group.ENGINE, true, named(FOOT, foot, TOP, top),
                SHAPES.drum(foot.plus(new Vec3(0, GAP, 0)), top, seat.rubber())).as(new DriveParts.EngineMount());
        final Vec3 face = pad.plus(out.times(seat.foot().thick()));
        final Vec3 over = top.plus(new Vec3(0, seat.arm(), 0));
        final Vec3 past = new Vec3(top.x() - seat.rubber() - seat.arm() - CLEAR, over.y(), over.z());
        final Mesh form = SHAPES.joined(List.of(
                SHAPES.drum(top.plus(new Vec3(0, GAP, 0)), top.plus(new Vec3(0, seat.foot().thick(), 0)),
                        seat.rubber()),
                SHAPES.pipe(List.of(over, past, face), seat.arm()),
                SHAPES.drum(pad.plus(out.times(GAP)), face, seat.foot().round())));
        final Part arm = CAST.part(name + " arm", Group.ENGINE, true, named(TOP, top, HELD, pad), form)
                .as(new DriveParts.EngineMountArm());
        return List.of(new Connection(name, bare.named(on.name()), MountStand.MOUNT, rubber, FOOT, Joining.BOLTED),
                new Connection(name + " arm", rubber, TOP, arm, TOP, Joining.BUSHED),
                new Connection(held.name() + " on its " + name, arm, HELD, held, MOUNT, Joining.BOLTED));
    }

    /** The part of {@code of} called {@code ending} after what that itself is called. */
    Part within(final Platform of, final String ending) {
        return of.parts().stream().filter(p -> p.name().endsWith(ending)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("nothing called ..." + ending + " in " + of.name()));
    }

    private Map<String, Vec3> named(final String a, final Vec3 at, final String b, final Vec3 there) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(a, at);
        named.put(b, there);
        return named;
    }
}
