package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.form.Mesh;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.model.Slung;
import melons.innocent.frame.pickup.spec.RodHook;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Making;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.forms.Course;
import melons.innocent.parts.forms.Section;
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Vessel;
import melons.innocent.powertrain.petrol.ExhaustManifold;
import melons.innocent.powertrain.petrol.ManifoldSize;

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
    private static final ManifoldSize MANIFOLDS = new ManifoldSize(0.8, 2, 3.4, 0, 5, 2.3, 0.25, 5, 3.7);
    private static final ManifoldEnd ENDS = new ManifoldEnd(6.8, 57.5, -35, new Vec3(0, -0.35, -1));
    private static final Making PIPES = new Making(new Made(Material.STEEL, true));
    private static final int ROUND = 24;
    /** How far round its pipes are: from each bank, from there on, and at its end; its walls. */
    private static final double BRANCH = 2.5;
    private static final double PIPE = 3.8;
    private static final double END = 3.2;
    private static final double WALL = 0.15;
    private static final double BENT = 9;

    private Manifolds manifolds() {
        return new Manifolds(engine, MANIFOLDS, ENDS);
    }

    /** The pipe from both manifolds, down through the converter and back under the gearbox. */
    Part downpipe() {
        final Shapes shapes = new Shapes(ROUND);
        final Flange right = manifolds().flange(0);
        final Flange left = manifolds().flange(1);
        final Vec3 meet = at(6, 55.3, -42);
        final Vec3 in = at(28, 35, -57);
        final Vec3 out = at(29, 22, -84);
        final Vec3 through = out.minus(in).unit();
        final Flange rear = down();
        final List<Mesh> made = new ArrayList<>(List.of(
                piping().pipe(List.of(right.at(), right.at().plus(right.way().times(3)), at(12, 53.8, -44.5)),
                        BRANCH, 3),
                piping().pipe(List.of(left.at(), left.at().plus(left.way().times(3)), meet), BRANCH, 3),
                shapes.body(meet, 2 * PIPE, 2 * PIPE, 2 * PIPE),
                piping().pipe(List.of(meet, at(17, 52, -47), at(26, 43, -51.5), in.plus(through.times(0.5))), PIPE,
                        BENT),
                new Vessel(new Course(List.of(in, in.plus(through.times(3)), out.minus(through.times(3)), out), 1),
                        List.of(new Section(8), new Section(12.8), new Section(12.8), new Section(8)), WALL, ROUND)
                        .mesh(),
                piping().pipe(List.of(out.minus(through.times(0.5)), at(29, 13.5, -96), at(27, 12.3, -105),
                        rear.at()), PIPE, BENT), piping().ring(rear.at(), rear.way().times(-1), PIPE)));
        for (final Flange f : List.of(right, left)) {
            made.add(piping().ring(f.at(), f.way(), BRANCH));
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
        final List<Mesh> made = List.of(piping().ring(front.at(), front.way(), PIPE),
                piping().pipe(List.of(front.at(), at(27, 12.3, -121), at(27, 15, -133), back(27, 15, 167),
                        back(28, 13.5, 162), in.minus(new Vec3(0, 0, 1))), PIPE, BENT),
                new Vessel(new Course(List.of(on(middle, 158.6), on(middle, 156), on(middle, 100),
                        on(middle, 97.4)), 1),
                        List.of(new Section(26, 12, 3), new Section(32, 17, 3), new Section(32, 17, 3),
                                new Section(26, 12, 3)), WALL, 2 * ROUND).mesh(),
                piping().pipe(List.of(on(rear.at(), 98), rear.at()), END, BENT),
                piping().ring(rear.at(), rear.way().times(-1), END),
                shapes.pipe(List.of(new Vec3(30.6, pins.y() - 2, pins.z()), new Vec3(33, pins.y(), pins.z()),
                        pins.plus(new Vec3(2.1, 0, 0))), Piping.PIN),
                shapes.pipe(List.of(new Vec3(33, pinned.y() - 2.7, pinned.z()), new Vec3(33, pinned.y(), pinned.z()),
                        pinned.plus(new Vec3(2.1, 0, 0))), Piping.PIN));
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
                piping().ring(from.at(), from.way(), END), piping().pipe(List.of(from.at(), on(from.at(), 86),
                        back(46, 2.8, 82), back(60, 1.5, 78.5), named.get("end")), END, BENT))))
                .as(new ServiceParts.Tailpipe());
    }

    /** How its parts are joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part down = downpipe();
        final Part silencer = silencer();
        final List<Connection> joined = new ArrayList<>();
        for (int bank = 0; bank < 2; bank++) {
            final ExhaustManifold manifold = manifolds().of(bank);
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
            final Part rubber = piping().rubber(end, hook(k));
            joined.add(new Connection(end + Piping.RUBBER + ", hook", made.named(hook(k).name()), Slung.PIN, rubber,
                    "hook", Joining.BUSHED));
            joined.add(new Connection(end + Piping.RUBBER + ", pipe", rubber, "pipe", silencer, end + " hanger",
                    Joining.BUSHED));
        }
        return joined;
    }

    /** Where hook {@code which}'s rubber holds the silencer: under the hook's pin. */
    private Vec3 pin(final int which) {
        return piping().pin(hook(which));
    }

    private Piping piping() {
        return new Piping(engine.frame(), WALL, ROUND);
    }

    private RodHook hook(final int which) {
        return engine.frame().underslung().exhaust().get(which);
    }

    /** Where the pipe under the gearbox ends, and where the silencer does. */
    private Flange down() {
        return new Flange(at(27, 12.3, -116), new Vec3(0, 0, -1));
    }

    private Flange silenced() {
        return new Flange(back(38, 10, 93.4), new Vec3(0, 0, -1));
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
