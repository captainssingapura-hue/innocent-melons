package melons.innocent.frame.diesel;

import com.example.fxsuite.vulkan.space.Mat4;
import com.example.fxsuite.vulkan.space.Turned;
import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.glm.existences.EngineParts;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Point;
import melons.innocent.vehiclelab.forms.Outlines;
import melons.innocent.vehiclelab.forms.Plate;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * What is behind a diesel's block, put together on the rest of it: the plate its idlers stand on; the gears from its
 * crank to its camshafts, the fifth idler on its head; and those of its oil pump, its compressor and its fuel pump,
 * each behind its hole in the plate, on the shaft of what it turns ({@link OutsideParts}). Made once and its parts
 * kept, so it can say where each has gone when the crank has turned.
 */
public final class GearTrain {

    private static final Vec3 BACK = new Vec3(0, 0, -1);
    private static final Vec3 ALONG = new Vec3(0, 0, 1);

    private final GearLayout layout;
    private final Part plate;
    private final Part crank;
    private final Part oil;
    private final Part compressor;
    private final Part fuel;
    private final List<Part> standing = new ArrayList<>();
    private final Map<Part, Gearing> turning = new IdentityHashMap<>();
    private final List<Connection> joined = new ArrayList<>();

    /** It, laid out as {@code layout} says, on {@code bottom} and {@code top}. */
    GearTrain(final GearLayout layout, final BottomEnd bottom, final TopEnd top) {
        this.layout = layout;
        final DieselGears gears = new DieselGears(layout);
        this.plate = backing();
        this.crank = gears.crank();
        this.oil = gears.oil();
        this.compressor = gears.compressor();
        this.fuel = gears.fuel();
        stand(bottom.platform().root(), "crank, rear", plate, "block");
        turn(bottom.crank(), "rear", crank, layout.crank(), Joining.BOLTED);
        for (final boolean in : List.of(true, false)) {
            turn(top.camshaft(in), "gear", gears.camshaft(in), layout.camshaft(in), Joining.BOLTED);
        }
        final double back = -layout.gears().plate().thick();
        idler(plate, "first idler", gears.first(), layout.first(), back);
        idler(plate, "second idler", gears.second(), layout.second(), back);
        idler(plate, "third idler", gears.third(), layout.third(), back);
        idler(top.head(), "rear", gears.fifth(), layout.fifth(), 0);
        turning.put(oil, layout.oil());
        turning.put(compressor, layout.compressor());
        turning.put(fuel, layout.fuel());
    }

    /** What its idlers stand on. */
    Part plate() {
        return plate;
    }

    /** The gear on the crank. */
    Part crank() {
        return crank;
    }

    /** The oil pump's gear, joined to nothing here. */
    Part oil() {
        return oil;
    }

    /** The compressor's, the same. */
    Part compressor() {
        return compressor;
    }

    /** The fuel pump's, the same. */
    Part fuel() {
        return fuel;
    }

    /** How its parts are joined, to each other and to the rest of the engine. */
    public List<Connection> joined() {
        return List.copyOf(joined);
    }

    /** Whether {@code part} is one of its parts. */
    public boolean has(final Part part) {
        return moves(part) || standing.stream().anyMatch(p -> p == part);
    }

    /** Whether {@code part} is one of its gears. */
    public boolean moves(final Part part) {
        return turning.containsKey(part);
    }

    /** How far {@code part} has gone from where it was made, the crank turned {@code turned} degrees on from rest. */
    public Mat4 moved(final Part part, final double turned) {
        final Gearing gear = turning.get(part);
        if (gear == null) {
            return new Mat4();
        }
        final Vec3 middle = new Vec3(gear.at().u(), gear.at().v(), 0);
        return new Mat4(middle).times(new Turned(ALONG, turned * gear.turns()).matrix())
                .times(new Mat4(middle.times(-1)));
    }

    /** {@code gear} and what it turns on, standing back from {@code foot} on {@code holder}. */
    private void idler(final Part holder, final String on, final Part gear, final Gearing at, final double foot) {
        final GearFigures figures = layout.gears();
        final Vec3 front = gear.point("front").at();
        final double wide = front.minus(gear.point("rear").at()).length();
        final Part shaft = figures.idler().part(gear.name() + "'s shaft", new Vec3(at.at().u(), at.at().v(), foot),
                BACK, foot - front.z(), wide + figures.wheels().play(),
                List.of(new Point("held", holder.point(on).at())));
        stand(holder, on, shaft, "held");
        turn(shaft, "gear", gear, at, Joining.HINGE);
    }

    /**
     * The plate, as wide as their case, holed for the crank and for what the small gears turn. Its points: where each
     * thing is held.
     */
    private Part backing() {
        final GearFigures.Backing plate = layout.gears().plate();
        final List<List<Spot>> holes = List.of(hole(layout.crank(), plate.crank()), hole(layout.oil(), plate.oil()),
                hole(layout.compressor(), plate.compressor()), hole(layout.fuel(), plate.fuel()));
        final List<Point> points = List.of(new Point("block", new Vec3(0, 0, 0)),
                point("first idler", layout.first(), -plate.thick()),
                point("second idler", layout.second(), -plate.thick()),
                point("third idler", layout.third(), -plate.thick()),
                point("oil pump", layout.oil(), -plate.thick()),
                point("compressor", layout.compressor(), 0),
                point("fuel pump", layout.fuel(), 0), new Point("case", new Vec3(0, 0, -plate.thick())));
        return new Part(layout.plan().figures().name() + " gear plate", Group.ENGINE, false, points,
                new Plate(new GearRound(layout).lower(), holes, new Vec3(0, 0, -plate.thick() / 2), new Vec3(1, 0, 0),
                        new Vec3(0, 1, 0), plate.thick()).mesh(), plate.made()).as(new EngineParts.GearPlate());
    }

    private List<Spot> hole(final Gearing at, final double radius) {
        return new Outlines(layout.gears().wheels().round()).circle(at.at(), radius);
    }

    private Point point(final String name, final Gearing at, final double z) {
        return new Point(name, new Vec3(at.at().u(), at.at().v(), z));
    }

    private void turn(final Part holder, final String on, final Part gear, final Gearing at, final Joining how) {
        turning.put(gear, at);
        join(holder, on, gear, "front", how);
    }

    private void stand(final Part holder, final String on, final Part part, final String to) {
        standing.add(part);
        join(holder, on, part, to, Joining.BOLTED);
    }

    private void join(final Part carrier, final String on, final Part carried, final String to, final Joining how) {
        joined.add(new Connection(carried.name() + " on " + carrier.name() + ", " + on, carrier, on, carried, to, how));
    }
}
