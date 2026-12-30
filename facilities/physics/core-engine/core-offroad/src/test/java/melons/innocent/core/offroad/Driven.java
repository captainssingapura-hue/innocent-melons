package melons.innocent.core.offroad;

import melons.innocent.core.driving.Machine;
import melons.innocent.core.free.Moves;
import melons.innocent.core.free.Round;
import melons.innocent.core.free.Solids;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.core.motion.Turn;
import melons.innocent.core.scene.Changes;
import melons.innocent.core.scene.Form;
import melons.innocent.core.scene.Frame;
import melons.innocent.core.scene.Plain;
import melons.innocent.core.scene.Scene;
import melons.innocent.core.step.Explained;
import melons.innocent.core.step.Explaining;
import melons.innocent.core.tick.Tick;
import melons.innocent.core.touch.Hold;
import melons.innocent.core.vehicles.Axle;
import melons.innocent.core.vehicles.Block;
import melons.innocent.core.vehicles.Carried;
import melons.innocent.core.vehicles.Handling;
import melons.innocent.core.vehicles.Hitch;
import melons.innocent.core.vehicles.Leaning;
import melons.innocent.core.vehicles.Power;
import melons.innocent.core.vehicles.Sheet;
import melons.innocent.core.vehicles.Springs;
import melons.innocent.core.vehicles.Tyre;
import melons.innocent.core.vehicles.Weight;

import java.util.List;
import java.util.Optional;

/** A plain vehicle for bad roads, on ground made of boxes, driven for a while as it is told: in metres. */
final class Driven {

    static final double G = 9.81;
    static final int RATE = 120;

    private Scene scene;
    private final Hold hold;
    private final OffRoad engine;
    private Rough now;
    private long ticks;
    private Why.Worked why;

    /** Set down with its nought at {@code at}, turned so, on {@code scene}, which holds as {@code grip} says. */
    Driven(final Scene scene, final double grip, final Spot at, final Turn turned) {
        this(scene, grip, at, turned, new Helped());
    }

    Driven(final Scene scene, final double grip, final Spot at, final Turn turned, final Helped helped) {
        this.scene = scene;
        this.hold = new Hold(grip, 0.1, 0.72, 0.1, 0.015, 0);
        this.engine = new OffRoad(new Explaining(true), helped);
        this.now = new Rough(new FromSheet(sheet()).build(), at, turned, G, round(at));
    }

    /** One of {@code sheet} set down there, upright. */
    Driven(final Scene scene, final Sheet sheet, final Spot at) {
        this(scene, sheet, at, 1);
    }

    /** The same where that holds as {@code grip} says. */
    Driven(final Scene scene, final Sheet sheet, final Spot at, final double grip) {
        this(scene, grip, at, new Turn());
        this.now = new Rough(new FromSheet(sheet).build(), at, new Turn(), G, round(at));
    }

    /** A tractor: its front axle rocking, its back one fixed, and let go no faster than so many metres a second. */
    static Sheet tractor(final double fastest) {
        return new Sheet(new Weight(5_500, 1, 8_500, 1.05), new Carried.OnWheels(List.of(
                new Axle(0, 1.8, new Tyre(0.62, 0.42), new Springs(Springs.Hung.ROCKING, 0, 0, 0.17, 0.17))
                        .driven(false).steered(Math.toRadians(50)),
                new Axle(2.7, 1.8, new Tyre(0.9, 0.58), new Springs(Springs.Hung.FIXED, 0, 0, 0, 0)).driven(true)),
                0.4, new Handling(0.8, 5), true), Optional.of(new Power(110_000, 2, 4, 0.03).upTo(fastest)),
                List.of(new Block(Block.Sort.BODY, "body", 0.9, 0.95, 1.75, -3, 0.8)));
    }

    /** A motorcycle, whoever rides it on it; or with a car made fast to its right side, and its wheel. */
    static Sheet motorcycle(final boolean sidecar) {
        final Axle front = new Axle(0, List.of(0.0), new Tyre(0.33, 0.11), false, false, Math.toRadians(35),
                new Springs(Springs.Hung.APART, 18_000, 0, 0.09, 0.05));
        final Axle side = new Axle(1.25, List.of(1.15), new Tyre(0.3, 0.1), false, false, 0,
                new Springs(Springs.Hung.APART, 9_000, 0, 0.06, 0.05));
        final Axle back = new Axle(1.5, List.of(0.0), new Tyre(0.32, 0.16), true, false, 0,
                new Springs(Springs.Hung.APART, 26_000, 0, 0.08, 0.05));
        final Block ridden = new Block(Block.Sort.BODY, "body", 0.42, 0.17, 1.6, -1.95, -0.1);
        final Handling handling = new Handling(1.1, 0.12, 0.7, 9, 0.5, 1.5, 4, 0.15);
        return sidecar ? new Sheet(new Weight(400, 0.62, 590, 0.66), new Carried.OnWheels(List.of(front, side, back),
                0.36, handling, false), Optional.of(new Power(50_000, 5, 0.9, 0.022)), List.of(ridden, new Block(
                        Block.Sort.LOAD, "sidecar", new Spot(0.45, 0.3, -1.75), new Spot(1.03, 0.9, 0.1))))
                : new Sheet(new Weight(300, 0.65, 470, 0.72), new Carried.OnWheels(List.of(front, back), 0.48, handling,
                        false, Optional.of(new Leaning(6, 14, 1, Math.toRadians(120), Math.toRadians(150), Math
                                .toRadians(42), 0.5, 1.07)), List.of()), Optional.of(new Power(70_000, 8, 0.5, 0.02)),
                        List.of(ridden));
    }

    /** Level ground, its top where height is nothing. */
    static Scene level() {
        return slope(0);
    }

    /** Ground that rises {@code steep} for a metre along the world, through nothing. */
    static Scene slope(final double steep) {
        return box(new Scene(), "ground", new Spot(100, 10, 300), new Spot(0, 0, 0), climbing(steep), true);
    }

    /** Land that rises and falls so much either way each so far along: a surface, and no solid of any plain shape. */
    static Scene waved(final double high, final double far) {
        final Form form = spot -> {
            final double turn = 2 * Math.PI * spot.along() / (far * 100);
            final Spot out = new Spot(0, 1, -high * 100 * Math.cos(turn) * 2 * Math.PI / (far * 100)).unit();
            return new Form.Off((spot.up() - high * 100 * Math.sin(turn)) * out.up(), out);
        };
        return new Scene().changes().rooted("land", new Plain(new Bounds(new Spot(-1e4, -1e4, -1e5), new Spot(1e4,
                1e3, 1e5)), form), new Frame()).scene();
    }

    /** Turned so that it points up a slope that rises {@code steep}. */
    static Turn climbing(final double steep) {
        return new Turn(new Spot(1, 0, 0), -Math.atan(steep));
    }

    /** {@code scene} with a box in it reaching {@code half} each way from {@code at}, or under it. */
    static Scene box(final Scene scene, final String name, final Spot half, final Spot at, final Turn turned,
                     final boolean under) {
        final Changes changes = scene.changes();
        final Spot least = new Spot(-half.across(), under ? -2 * half.up() : -half.up(), -half.along());
        final Spot most = new Spot(half.across(), under ? 0 : half.up(), half.along());
        return changes.rooted(name, new Plain(new Bounds(least.times(100), most.times(100))), new Frame(at.times(100),
                turned)).scene();
    }

    /** What a vehicle for bad roads usually is. */
    static Sheet sheet() {
        final Tyre tyre = new Tyre(0.39, 0.265);
        return new Sheet(new Weight(2_200, 0.75, 2_900, 0.82), new Carried.OnWheels(List.of(
                new Axle(0, 1.62, tyre, new Springs(Springs.Hung.APART, 30_000, 20_000, 0.13, 0.13)).driven(true)
                        .steered(Math.toRadians(35)),
                new Axle(2.85, 1.62, tyre, new Springs(Springs.Hung.TOGETHER, 34_000, 10_000, 0.15, 0.17))
                        .driven(true)), 0.5, new Handling(0.9, 9), true),
                Optional.of(new Power(150_000, 4.5, 1.1, 0.014)), List.of(
                        new Block(Block.Sort.UNDER, "underneath", 1.1, 0.27, 0.48, -3.2, 0.35),
                        new Block(Block.Sort.BODY, "body", 1.9, 0.48, 1.12, -3.65, 0.72),
                        new Block(Block.Sort.CABIN, "cabin", 1.62, 1.12, 1.86, -3.6, -0.8)));
    }

    private Round round(final Spot at) {
        return new Solids(scene, at, 8, "land"::equals, of -> hold);
    }

    /** Told {@code asked} for so many {@code seconds}. */
    Driven told(final Asked asked, final double seconds) {
        for (int k = 0; k < Math.round(seconds * RATE); k++) {
            final Explained<Machine, Rough, Why> next = engine.simulated(now.round(one -> round(one.moves().at())), new
                    Tick( ticks++, RATE), List.of(asked));
            now = next.state();
            why = (Why.Worked) next.why();
        }
        return this;
    }

    /** With {@code trailer} behind it from now on, in place of the one there was, swung so far round. */
    Driven drawing(final Sheet ahead, final Sheet trailer, final double swung) {
        final Drawing drawing = new Drawing(ahead, trailer);
        final Rough head = new Rough(drawing.ahead(), now.nought(), now.moves().turned(), G, now.round());
        now = drawing.drawn(head, new Turn(new Spot(0, 1, 0), swung).then(head.moves().turned()));
        return this;
    }

    /** What draws a trailer on a plate over its back axle. */
    static Sheet hauler() {
        final Tyre tyre = new Tyre(0.5, 0.3);
        return new Sheet(new Weight(8_000, 1, 8_200, 1), new Carried.OnWheels(List.of(
                new Axle(0, 2.05, tyre, new Springs(Springs.Hung.TOGETHER, 230_000, 20_000, 0.1, 0.1)).steered(Math
                        .toRadians(45)),
                new Axle(3.7, 1.83, tyre, new Springs(Springs.Hung.TOGETHER, 420_000, 70_000, 0.1, 0.12)).twinned(0.34)
                        .driven(true)), 0.66, new Handling(0.7, 0.1, 0.75, 6, 0.5, 2, 6, 0.25, true), true,
                                Optional.empty(), List.of(new Hitch(3.1, 1.15, true, Hitch.Sort.PLATE))),
                                        Optional.of(new Power(350_000, 2.8, 5, 0.006).upTo(25)),
                List.of(new Block(Block.Sort.CABIN, "cab", 2.5, 0.4, 3.8, -0.86, 1.4)));
    }

    /** The trailer. */
    static Sheet trailer() {
        final Springs air = new Springs(Springs.Hung.TOGETHER, 260_000, 60_000, 0.1, 0.1);
        final Tyre tyre = new Tyre(0.53, 0.385);
        return new Sheet(new Weight(12_000, 1.6, 32_000, 2), new Carried.OnWheels(List.of(new Axle(6.4, 2.04, tyre,
                air), new Axle(7.7, 2.04, tyre, air), new Axle(9, 2.04, tyre, air)), 0.28, new Handling(0.7, 5.5),
                        false,
                Optional.empty(), List.of(new Hitch(0, 1.15, false, Hitch.Sort.PLATE))), Optional.empty(), List.of(
                        new Block(Block.Sort.LOAD, "box", 2.55, 1.2, 4, -12, 1.6)));
    }

    /** Driven by that from now on. */
    Driven through(final Drivetrain other) {
        now = now.through(other);
        return this;
    }

    /** On that from now on. */
    Driven on(final Scene other) {
        scene = other;
        return this;
    }

    Rough now() {
        return now;
    }

    Why.Worked why() {
        return why;
    }

    /** It going so from now on, each way as it is turned. */
    Driven going(final Spot own) {
        return going(own, now.moves().spins());
    }

    /** It going so and turning so from now on. */
    Driven going(final Spot own, final Spot spins) {
        final Moves moves = now.moves();
        now = new Rough(now.build(), new Moves(moves.at(), moves.turned(), moves.turned().turned(own), spins),
                now.wheels().stream().map(wheel -> new Wheel(wheel.up(), wheel.rising(), own.along() / 0.39, wheel
                        .round(), wheel.along(), wheel.aside(), wheel.load(), wheel.slides(), wheel.hold())).toList(),
                now.steered(), now.asked(), 0, now.gravity(), now.round(), now.through());
        return this;
    }
}
