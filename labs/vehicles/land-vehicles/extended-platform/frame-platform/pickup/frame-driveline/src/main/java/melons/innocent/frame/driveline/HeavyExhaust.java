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
import melons.innocent.parts.forms.Shapes;
import melons.innocent.parts.forms.Vessel;
import melons.innocent.powertrain.petrol.ExhaustManifold;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The heavy pickup's exhaust: a manifold outside each bank; a pipe down from each beside the gearbox, a catalytic
 * converter in it; the left one crossing under the gearbox behind its pan to run beside the right one, both over the
 * gearbox's crossmember into one silencer on the right beside the propeller shaft; and one pipe on from there, under
 * the bed's crossmembers, over the rear axle and out under the spring behind the right wheel. So photographs of such a
 * truck's have it as far as the silencer. Where it goes is {@link HeavyPipes}'. What is in the converters and the
 * silencer is not drawn.
 *
 * @param engine the engine, where it is
 */
public record HeavyExhaust(EngineInFrame engine) {

    /** What its parts are called; the pipes down, after their side. */
    public static final String DOWN = " exhaust downpipe";
    public static final String SILENCER = "exhaust silencer";
    public static final String TAIL = "exhaust tailpipe";
    private static final List<String> SIDES = List.of("right", "left");
    private static final List<String> HUNG = List.of("front", "middle", "rear");
    private static final Making PIPES = new Making(new Made(Material.STEEL, true));
    private static final int ROUND = 24;

    /** The pipe down from {@code bank}. */
    Part downpipe(final int bank) {
        final HeavyPipes at = pipes();
        final Flange from = manifolds().flange(bank);
        final Vessel converter = at.converter(bank, ROUND);
        final Flange to = at.inlet(bank);
        final List<Mesh> made = List.of(piping().ring(from.at(), from.way(), HeavyPipes.BRANCH),
                piping().pipe(at.toConverter(bank, from), HeavyPipes.BRANCH, HeavyPipes.BENT), converter.mesh(),
                piping().pipe(at.toSilencer(bank), HeavyPipes.BRANCH, HeavyPipes.BENT),
                piping().ring(to.at(), to.way().times(-1), HeavyPipes.BRANCH));
        return PIPES.part(SIDES.get(bank) + DOWN, Group.EXHAUST, false, named("manifold", from.at(), "silencer",
                to.at()), shapes().joined(made)).as(new ServiceParts.Downpipe());
    }

    /** The silencer, the ends of both pipes into it and the start of the one out. */
    Part silencer() {
        final HeavyPipes at = pipes();
        final Flange right = at.inlet(0);
        final Flange left = at.inlet(1);
        final Flange out = at.outlet();
        final Vec3 pin = pin(0);
        final List<Mesh> made = new ArrayList<>();
        for (final Flange in : List.of(right, left)) {
            made.add(piping().ring(in.at(), in.way(), HeavyPipes.BRANCH));
            made.add(piping().pipe(List.of(in.at(), at.entered(in)), HeavyPipes.BRANCH, HeavyPipes.BENT));
        }
        made.add(at.silencer(2 * ROUND).mesh());
        made.add(piping().pipe(List.of(at.left(), out.at()), HeavyPipes.PIPE, HeavyPipes.BENT));
        made.add(piping().ring(out.at(), out.way().times(-1), HeavyPipes.PIPE));
        made.add(hanger(at.held(0), pin));
        final Map<String, Vec3> named = named("right", right.at(), "left", left.at());
        named.put("rear", out.at());
        named.put("front hanger", pin);
        return PIPES.part(SILENCER, Group.EXHAUST, false, named, shapes().joined(made))
                .as(new ServiceParts.Silencer());
    }

    /** The pipe on from it, over the axle and out behind the wheel. */
    Part tailpipe() {
        final HeavyPipes at = pipes();
        final Flange from = at.outlet();
        final List<Vec3> line = at.tail();
        final Map<String, Vec3> named = named("silencer", from.at(), "end", line.getLast());
        named.put("middle hanger", pin(1));
        named.put("rear hanger", pin(2));
        return PIPES.part(TAIL, Group.EXHAUST, false, named, shapes().joined(List.of(
                piping().ring(from.at(), from.way(), HeavyPipes.PIPE),
                piping().pipe(line, HeavyPipes.PIPE, HeavyPipes.SWEPT), hanger(at.held(1), pin(1)),
                hanger(at.held(2), pin(2))))).as(new ServiceParts.Tailpipe());
    }

    /** How its parts are joined to what is {@code made} so far. */
    List<Connection> joined(final InFrame made) {
        final Part silencer = silencer();
        final Part tail = tailpipe();
        final List<Connection> joined = new ArrayList<>();
        for (int bank = 0; bank < 2; bank++) {
            final ExhaustManifold manifold = manifolds().of(bank);
            final Part cast = manifold.part();
            final Part down = downpipe(bank);
            joined.add(new Connection(manifold.called() + ", head", made.named(engine.engine().name()
                    + " cylinder head, bank " + (bank + 1)), "exhaust port " + (bank + 1) + ".1", cast, "head",
                    Joining.BOLTED));
            joined.add(new Connection(down.name() + ", manifold", cast, "pipe", down, "manifold", Joining.BOLTED));
            joined.add(new Connection(down.name() + ", silencer", down, "silencer", silencer, SIDES.get(bank),
                    Joining.BOLTED));
        }
        joined.add(new Connection(TAIL, silencer, "rear", tail, "silencer", Joining.BOLTED));
        for (int k = 0; k < HUNG.size(); k++) {
            final String which = HUNG.get(k);
            final Part rubber = piping().rubber(which, hook(k));
            joined.add(new Connection(which + Piping.RUBBER + ", hook", made.named(hook(k).name()), Slung.PIN, rubber,
                    "hook", Joining.BUSHED));
            joined.add(new Connection(which + Piping.RUBBER + ", pipe", rubber, "pipe", k == 0 ? silencer : tail,
                    which + " hanger", Joining.BUSHED));
        }
        return joined;
    }

    /** Where its pipes go. */
    public HeavyPipes pipes() {
        return new HeavyPipes(engine.frame().ground(), engine.frame().wheelbase());
    }

    private Manifolds manifolds() {
        return new Manifolds(engine, HeavyPipes.MANIFOLDS, HeavyPipes.ENDS);
    }

    /** A rod from the pipe at {@code held} up through a rubber at {@code pin}. */
    private Mesh hanger(final Vec3 held, final Vec3 pin) {
        final Vec3 end = pin.minus(new Vec3(2.1, 0, 0));
        final Vec3 on = pin.plus(new Vec3(2.1, 0, 0));
        return held.x() < pin.x() ? shapes().pipe(List.of(held, end, on), Piping.PIN)
                : shapes().pipe(List.of(held, on, end), Piping.PIN);
    }

    private Vec3 pin(final int which) {
        return piping().pin(hook(which));
    }

    private RodHook hook(final int which) {
        return engine.frame().underslung().exhaust().get(which);
    }

    private Piping piping() {
        return new Piping(engine.frame(), HeavyPipes.WALL, ROUND);
    }

    private Shapes shapes() {
        return new Shapes(ROUND);
    }

    private Map<String, Vec3> named(final String a, final Vec3 at, final String b, final Vec3 bt) {
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put(a, at);
        named.put(b, bt);
        return named;
    }
}
