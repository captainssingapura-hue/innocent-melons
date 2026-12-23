package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.pipes.Bends;
import melons.innocent.extended.pipes.BentPipe;
import melons.innocent.extended.pipes.Vessel;
import melons.innocent.extended.rear.Flange;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.model.Slung;
import melons.innocent.frame.spec.RodHook;
import melons.innocent.frame.spec.Underslung;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;
import melons.innocent.vehiclelab.forms.Course;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Section;
import melons.innocent.vehiclelab.forms.Shapes;
import melons.innocent.vehiclelab.forms.Sleeve;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The light pickup's exhaust: a manifold on each bank, inside the V; the two joined behind the engine into one pipe,
 * down on the right past the gearbox through a catalytic converter; back over the crossmembers to a silencer behind
 * the cab, on the right; and out under the rail ahead of the rear wheel. So it is the same under either rear axle and
 * leaves the room under the bed's end for the spare wheel. Hung from two of the frame's hooks by rubbers. What is in
 * the converter and the silencer is not drawn. Every size and place chosen.
 *
 * @param engine the engine, where it is
 */
public record Exhaust(EngineInFrame engine) {

    /** What its parts are called. */
    public static final String DOWN = "exhaust downpipe";
    public static final String SILENCER = "exhaust silencer";
    public static final String TAIL = "exhaust tailpipe";
    private static final String RUBBER = " exhaust rubber";
    private static final Making PIPES = new Making(new Made(Material.STEEL, true));
    private static final Making SOFT = new Making(new Made(Material.RUBBER, true));
    private static final int ROUND = 24;
    /** How far round its pipes are: from each bank, from there on, and at its end; its walls. */
    private static final double BRANCH = 2.5;
    private static final double PIPE = 3.8;
    private static final double END = 3.2;
    private static final double WALL = 0.15;
    private static final double BENT = 9;
    /** How far over a rubber's lower pin its upper one is; the pins; how thick it is. */
    private static final double HUNG = 5;
    private static final double PIN = 0.55;
    private static final double SOFT_THICK = 2.2;

    /** The pipe from both manifolds, down through the converter and back under the gearbox. */
    Part downpipe() {
        final Shapes shapes = new Shapes(ROUND);
        final Flange right = new Manifold(engine, 0).flange();
        final Flange left = new Manifold(engine, 1).flange();
        final Vec3 meet = at(6, 55.3, -42);
        final Vec3 in = at(28, 35, -57);
        final Vec3 out = at(29, 22, -84);
        final Vec3 through = out.minus(in).unit();
        final Flange rear = down();
        final List<Mesh> made = new ArrayList<>(List.of(
                pipe(List.of(right.at(), right.at().plus(right.way().times(3)), at(12, 53.8, -44.5)), BRANCH, 3),
                pipe(List.of(left.at(), left.at().plus(left.way().times(3)), meet), BRANCH, 3),
                shapes.body(meet, 2 * PIPE, 2 * PIPE, 2 * PIPE),
                pipe(List.of(meet, at(17, 52, -47), at(26, 43, -51.5), in.plus(through.times(0.5))), PIPE, BENT),
                new Vessel(new Course(List.of(in, in.plus(through.times(3)), out.minus(through.times(3)), out), 1),
                        List.of(new Section(8), new Section(12.8), new Section(12.8), new Section(8)), WALL, ROUND)
                        .mesh(),
                pipe(List.of(out.minus(through.times(0.5)), at(29, 13.5, -96), at(27, 12.3, -105), rear.at()), PIPE,
                        BENT), ring(rear.at(), rear.way().times(-1), PIPE)));
        for (final Flange f : List.of(right, left)) {
            made.add(ring(f.at(), f.way(), BRANCH));
        }
        return PIPES.part(DOWN, Group.EXHAUST, false, named("bank 1", right.at(), "bank 2", left.at(), "rear",
                rear.at()), shapes.joined(made)).as(new ServiceParts.Downpipe());
    }

    /** The pipe on from there, the silencer, and what they hang by. */
    Part silencer() {
        final Shapes shapes = new Shapes(ROUND);
        final Flange front = down();
        final Vec3 in = back(28, 13.5, 158.6);
        final Flange rear = silenced();
        final Vec3 pins = pin(0);
        final Vec3 pinned = pin(1);
        final Vec3 middle = back(29.5, 11, 0);
        final List<Mesh> made = List.of(ring(front.at(), front.way(), PIPE),
                pipe(List.of(front.at(), at(27, 12.3, -121), at(27, 15, -133), back(27, 15, 167), back(28, 13.5, 162),
                        in.minus(new Vec3(0, 0, 1))), PIPE, BENT),
                new Vessel(new Course(List.of(on(middle, 158.6), on(middle, 156), on(middle, 100), on(middle, 97.4)), 1),
                        List.of(new Section(26, 12, 3), new Section(32, 17, 3), new Section(32, 17, 3),
                                new Section(26, 12, 3)), WALL, 2 * ROUND).mesh(),
                pipe(List.of(on(rear.at(), 98), rear.at()), END, BENT), ring(rear.at(), rear.way().times(-1), END),
                shapes.pipe(List.of(new Vec3(30.6, pins.y() - 2, pins.z()), new Vec3(33, pins.y(), pins.z()),
                        pins.plus(new Vec3(2.1, 0, 0))), PIN),
                shapes.pipe(List.of(new Vec3(33, pinned.y() - 2.7, pinned.z()), new Vec3(33, pinned.y(), pinned.z()),
                        pinned.plus(new Vec3(2.1, 0, 0))), PIN));
        final Map<String, Vec3> named = named("front", front.at(), "rear", rear.at(), "front hanger", pins);
        named.put("rear hanger", pinned);
        return PIPES.part(SILENCER, Group.EXHAUST, false, named, shapes.joined(made)).as(new ServiceParts.Silencer());
    }

    /** The pipe out from under the rail, ahead of the rear wheel. */
    Part tailpipe() {
        final Flange from = silenced();
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("silencer", from.at());
        named.put("end", back(93, 0, 74));
        return PIPES.part(TAIL, Group.EXHAUST, false, named, new Shapes(ROUND).joined(List.of(
                ring(from.at(), from.way(), END), pipe(List.of(from.at(), on(from.at(), 86),
                        back(46, 2.8, 82), back(60, 1.5, 78.5), named.get("end")), END, BENT))))
                .as(new ServiceParts.Tailpipe());
    }

    /** How its parts are joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part down = downpipe();
        final Part silencer = silencer();
        final List<Connection> joined = new ArrayList<>();
        for (int bank = 0; bank < 2; bank++) {
            final Manifold manifold = new Manifold(engine, bank);
            final Part cast = manifold.part();
            joined.add(new Connection(manifold.called() + ", head", made.named(engine.engine().name()
                    + " cylinder head, bank " + (bank + 1)), "exhaust port " + (bank + 1) + ".1", cast, "head",
                    Joining.BOLTED));
            joined.add(new Connection(DOWN + ", bank " + (bank + 1), cast, "pipe", down, "bank " + (bank + 1),
                    Joining.BOLTED));
        }
        joined.add(new Connection(SILENCER + ", front", down, "rear", silencer, "front", Joining.BOLTED));
        joined.add(new Connection(TAIL, silencer, "rear", tailpipe(), "silencer", Joining.BOLTED));
        for (int k = 0; k < 2; k++) {
            final String end = k == 0 ? "front" : "rear";
            final Part rubber = rubber(end, pin(k));
            joined.add(new Connection(end + RUBBER + ", hook", made.named(hook(k).name()), Slung.PIN, rubber, "hook",
                    Joining.BUSHED));
            joined.add(new Connection(end + RUBBER + ", pipe", rubber, "pipe", silencer, end + " hanger",
                    Joining.BUSHED));
        }
        return joined;
    }

    /** A rubber, its lower pin's middle at {@code pin}. */
    private Part rubber(final String end, final Vec3 pin) {
        final Vec3 up = new Vec3(0, HUNG, 0);
        final Outlines outlines = new Outlines(ROUND);
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("hook", pin.plus(up));
        named.put("pipe", pin);
        return SOFT.part(end + RUBBER, Group.EXHAUST, false, named, new Plate(
                outlines.slot(new Spot(0, 0), HUNG + 3, 3), List.of(outlines.circle(new Spot(-HUNG / 2, 0), PIN + 0.05),
                outlines.circle(new Spot(HUNG / 2, 0), PIN + 0.05)), pin.plus(up.times(0.5)), new Vec3(0, 1, 0),
                new Vec3(0, 0, 1), SOFT_THICK).mesh()).as(new ServiceParts.ExhaustRubber());
    }

    /** Where hook {@code which}'s rubber holds the silencer: under the hook's pin. */
    private Vec3 pin(final int which) {
        final Slung slung = new Slung(engine.frame());
        return slung.hook(hook(which)).point(Slung.PIN).at().plus(slung.at(hook(which).crossmember()))
                .minus(new Vec3(0, HUNG, 0));
    }

    private RodHook hook(final int which) {
        return new Underslung(engine.frame()).exhaust().get(which);
    }

    /** Where the pipe under the gearbox ends, and where the silencer does. */
    private Flange down() {
        return new Flange(at(27, 12.3, -116), new Vec3(0, 0, -1));
    }

    private Flange silenced() {
        return new Flange(back(38, 10, 93.4), new Vec3(0, 0, -1));
    }

    private Mesh pipe(final List<Vec3> corners, final double out, final double bent) {
        return new BentPipe(new Bends(corners, bent).course(), out, WALL, ROUND).mesh();
    }

    /** A flange round a pipe {@code out} round, from {@code at} on {@code way}. */
    private Mesh ring(final Vec3 at, final Vec3 way, final double out) {
        return new Sleeve(at.plus(way.times(0.4)), way, 0.8, out + 1.4, out, ROUND).mesh();
    }

    private Map<String, Vec3> named(final String a, final Vec3 at, final String b, final Vec3 bt, final String c,
                                    final Vec3 ct) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(a, at);
        named.put(b, bt);
        named.put(c, ct);
        return named;
    }

    /** The place {@code out} to the right and {@code up} over the bottom of the rails' middle. */
    private Vec3 at(final double out, final double up, final double along) {
        return new Vec3(out, engine.frame().ground() + up, along);
    }

    /** The same, {@code ahead} of the rear axle. */
    private Vec3 back(final double out, final double up, final double ahead) {
        return at(out, up, ahead - engine.frame().wheelbase());
    }

    private Vec3 on(final Vec3 place, final double ahead) {
        return new Vec3(place.x(), place.y(), ahead - engine.frame().wheelbase());
    }
}
