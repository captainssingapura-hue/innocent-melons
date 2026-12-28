package melons.innocent.powertrain.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.parts.core.Carrying;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.parts.forms.Spot;
import melons.innocent.powertrain.belts.BeltLayout;
import melons.innocent.powertrain.belts.Held;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.belts.PumpSize;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.existences.AccessoryParts;
import melons.innocent.powertrain.existences.EngineParts;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * What a diesel's crank turns by belts on its front, put on the rest of it. On the crank's nose a pulley, the damper
 * that steadies it, and a second pulley. Round the first a belt to the cab's compressor and the alternator, both on a
 * bracket on the right, and to the water pump on the left, two idlers and a tensioner on its back; round the second one
 * to the fan's pulley over the crank, on a bracket of its own with its tensioner. The fan itself is not of the engine.
 * Made once and its parts kept.
 */
public final class FrontBelts {

    private final BeltFigures figures;
    private final String engine;
    private final OnTheFront inner;
    private final OnTheFront outer;
    private final Map<Part, Going> turning = new IdentityHashMap<>();
    private final List<Connection> joined = new ArrayList<>();

    /** How a part goes round: about where, ahead of the engine's middle, and how many times to the crank's once. */
    public record Going(Vec3 middle, double turns) {
    }

    /** It, made to {@code figures}, on {@code block} and its {@code crank}. */
    FrontBelts(final BeltFigures figures, final String engine, final Part block, final Part crank) {
        this.figures = figures;
        this.engine = engine;
        final Carrying ahead = new Carrying(new Mat4(block.point("crank, front").at()));
        this.inner = new OnTheFront(ahead, figures.inner());
        this.outer = new OnTheFront(ahead, figures.outer());
        final Part fan = nose(ahead, crank);
        final Part pumped = pump(block);
        beside(block);
        over(block, fan);
        round(inner, joined.getFirst().carried(), pumped, "accessory belt", BeltLayout.What.PUMP);
    }

    /** How its parts are joined, to each other and to the rest of the engine. */
    public List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** Whether {@code part} is one of its parts. */
    public boolean has(final Part part) {
        return joined.stream().anyMatch(on -> on.carried() == part);
    }

    /** What turns as the crank does, by its name, and how. */
    public Map<String, Going> turning() {
        final Map<String, Going> all = new TreeMap<>();
        turning.forEach((part, going) -> all.put(part.name(), going));
        return all;
    }

    /** Whether {@code part} is one of those that turn as the crank does. */
    public boolean moves(final Part part) {
        return turning.containsKey(part);
    }

    /** How far {@code part} has gone from where it was made, the crank turned {@code turned} degrees on from rest. */
    public Mat4 moved(final Part part, final double turned) {
        final Going going = turning.get(part);
        return going == null ? new Mat4() : new Mat4(going.middle())
                .times(new Turned(HeadPlan.ALONG, turned * going.turns()).matrix())
                .times(new Mat4(going.middle().times(-1)));
    }

    /** What is on the crank's nose; the last of it, the fan's belt's pulley. */
    private Part nose(final Carrying ahead, final Part crank) {
        final BeltFigures.Nose nose = figures.crank();
        final Spot middle = new Spot(0, 0);
        final Part pulley = ahead.carried(nose.pulley().part(called("crank pulley"), middle, List.of(
                on("crank", nose.at().getFirst()), on("damper", nose.at().get(1)), on("belt", figures.inner().ahead())),
                new AccessoryParts.CrankPulley()));
        final Part damper = ahead.carried(nose.damper().part(called("crank damper"), middle,
                List.of(on("pulley", nose.at().get(1)), on("fan", nose.at().get(2))), new EngineParts.CrankDamper()));
        final Part fan = ahead.carried(nose.fan().part(called("fan belt's crank pulley"), middle,
                List.of(on("damper", nose.at().get(2)), on("belt", figures.outer().ahead())),
                new AccessoryParts.CrankPulley()));
        join(crank, "front", pulley, "crank", Joining.BOLTED);
        join(pulley, "damper", damper, "pulley", Joining.BOLTED);
        join(damper, "fan", fan, "damper", Joining.BOLTED);
        List.of(pulley, damper, fan).forEach(p -> turning.put(p, new Going(new Vec3(0, 0, 0), 1)));
        return fan;
    }

    /** The water pump on the left, and on its foot what keeps the first belt tight; the pump's pulley. */
    private Part pump(final Part block) {
        final PumpSize size = figures.pump();
        final Part pump = named(new WaterPump(inner.ahead(), inner.layout(), size).part());
        join(block, "crank, front", pump, "cover", Joining.BOLTED);
        pressed(pump, "idler", inner, new Held(inner, size.back(), size.foot()), figures.slack());
        return driving(inner, pump, "water pump pulley", BeltLayout.What.PUMP, size.ahead());
    }

    /** The bracket on the right, and what is on it. */
    private void beside(final Part block) {
        final Held held = held(inner, figures.beside());
        final BeltLayout layout = inner.layout();
        final BeltLayout.Turned low = layout.of(BeltLayout.What.IDLER);
        final BeltLayout.Turned high = layout.of(BeltLayout.What.UPPER_IDLER);
        final Part bracket = named(held.bracket("accessory bracket", List.of(layout.alternator().at(),
                layout.compressor().at()), List.of(low.at(), high.at()), figures.beside().bolts()));
        join(block, "crank, front", bracket, "cover", Joining.BOLTED);
        final Part alternator = named(held.driven("alternator", layout.alternator().at(), figures.alternator())
                .as(new AccessoryParts.BeltAlternator()));
        join(bracket, "held", alternator, "held", Joining.BOLTED);
        driving(inner, alternator, "alternator pulley", BeltLayout.What.ALTERNATOR, figures.alternator().nose());
        final Part compressor = named(held.driven("air conditioning compressor", layout.compressor().at(),
                figures.compressor()).as(new AccessoryParts.ClimateCompressor()));
        join(bracket, "held 2", compressor, "held", Joining.BOLTED);
        driving(inner, compressor, "compressor pulley", BeltLayout.What.COMPRESSOR, figures.compressor().nose());
        idling(bracket, "small", named(held.rolling("lower idler pulley", low, figures.beside().face())), low);
        idling(bracket, "small 2", named(held.rolling("upper idler pulley", high, figures.beside().face())), high);
    }

    /** What its fan turns on over the crank, and the belt to that from {@code crank}. */
    private void over(final Part block, final Part crank) {
        final Held held = held(outer, figures.over());
        final Spot at = outer.layout().of(BeltLayout.What.FAN).at();
        final Part bracket = named(held.bracket("fan bracket", List.of(at), List.of(figures.fanned().swung()),
                figures.over().bolts()));
        join(block, "crank, front", bracket, "cover", Joining.BOLTED);
        final Part hub = named(held.driven("fan hub", at, figures.hub()).as(new AccessoryParts.FanHub()));
        join(bracket, "held", hub, "held", Joining.BOLTED);
        final Part pulley = driving(outer, hub, "fan pulley", BeltLayout.What.FAN, figures.hub().nose());
        pressed(bracket, "small", outer, held, figures.fanned());
        round(outer, crank, pulley, "fan belt", BeltLayout.What.FAN);
    }

    /** What keeps the belt of {@code front} tight, on {@code holder} at {@code on}. */
    private void pressed(final Part holder, final String on, final OnTheFront front, final Held held,
                         final BeltFigures.Arm arm) {
        final String belt = front == outer ? "fan belt" : "accessory belt";
        final BeltLayout.Turned turned = front.layout().of(BeltLayout.What.TENSIONER);
        final Part tensioner = named(held.tensioner(belt + " tensioner", turned, arm.swung(), arm.swung(),
                arm.standing()));
        join(holder, on, tensioner, "foot", Joining.BOLTED);
        driving(front, tensioner, belt + " tensioner's pulley", BeltLayout.What.TENSIONER,
                held.face() + arm.standing() + 1);
    }

    /** The pulley {@code what} is, its shaft in {@code in}, {@code from} ahead. */
    private Part driving(final OnTheFront front, final Part in, final String name, final BeltLayout.What what,
                         final double from) {
        final BeltLayout.Turned turned = front.layout().of(what);
        final Part made = named(front.driving(name, turned, from));
        final Part pulley = turned.backed() ? made.as(new AccessoryParts.IdlerPulley()) : made;
        join(in, "shaft", pulley, "shaft", Joining.HINGE);
        turning.put(pulley, new Going(front.at(turned.at(), 0), front.layout().faster(turned)));
        return pulley;
    }

    private void idling(final Part holder, final String on, final Part idler, final BeltLayout.Turned turned) {
        join(holder, on, idler, "foot", Joining.HINGE);
        turning.put(idler, new Going(inner.at(turned.at(), 0), inner.layout().faster(turned)));
    }

    /** The belt of {@code front}, round {@code crank} and {@code pulley}. */
    private void round(final OnTheFront front, final Part crank, final Part pulley, final String name,
                       final BeltLayout.What what) {
        final Part belt = named(front.belt(name, BeltLayout.What.CRANK, what));
        join(crank, "belt", belt, BeltLayout.What.CRANK.name(), Joining.SEATED);
        join(pulley, "belt", belt, what.name(), Joining.SEATED);
    }

    private Held held(final OnTheFront front, final BeltFigures.Bracket bracket) {
        return new Held(front, bracket.back(), bracket.face(), bracket.sizes());
    }

    private Point on(final String name, final double along) {
        return new Point(name, new Vec3(0, 0, along));
    }

    private Part named(final Part part) {
        return new Part(called(part.name()), part.group(), part.paired(), part.points(), part.form(), part.made(),
                part.kind());
    }

    private String called(final String what) {
        return engine + " " + what;
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
