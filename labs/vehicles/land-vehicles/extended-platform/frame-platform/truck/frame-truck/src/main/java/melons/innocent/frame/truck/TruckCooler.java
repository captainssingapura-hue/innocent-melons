package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.DeepShroud;
import melons.innocent.extended.cooling.EngineFan;
import melons.innocent.extended.cooling.FanSize;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.extended.cooling.RadiatorSize;
import melons.innocent.extended.cooling.RadiatorSupport;
import melons.innocent.extended.cooling.SupportSize;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.truck.model.SlungBar;
import melons.innocent.frame.truck.spec.RadiatorSling;
import melons.innocent.frame.truck.spec.TruckFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.parts.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * What keeps a truck's engine cool: low between the frame's horns a radiator that the water runs down through, in a
 * frame that stands on the bar between them; behind it one large fan that the engine turns, in a shroud; the hoses
 * between it and the engine; and ahead of it the cooler for the engine's air ({@link ChargeAir}).
 *
 * <p>As listed by those who sell them for the long sleeper tractor with this engine: a core 35.75 in high, 38.6 wide
 * and 2 deep, the water running down through it, in on the right and out on the left by necks for hoses of 2.5 in; a
 * fan of nine blades, 32 in across, in a shroud with an opening of 33. The rest is chosen. It stands as low as
 * lets a sloping bonnet over it; the fan is higher, as the engine makes it, and reaches a little past the core's top,
 * under a hood of the shroud's. What swells into a bottle, the cooler for the cab's air, and
 * the rods that stay its top to the cab are not made.
 *
 * @param engine the engine, in its frame
 */
public record TruckCooler(DieselInTruck engine) {

    /** What the hoses are called, and the rubbers under the radiator's frame. */
    public static final String UPPER = "upper radiator hose";
    public static final String LOWER = "lower radiator hose";
    public static final String MOUNT = "radiator mount rubber";
    private static final double INCH = 2.54;
    /** Where the middle of the radiator is: how high, and how far ahead of the front axle. */
    private static final double HIGH = 112.1;
    private static final double AHEAD = 95.5;
    private static final RadiatorSize CORE = new RadiatorSize(35.75 * INCH / 2, 38.625 * INCH, 2 * INCH, 96, 6.5, 99, 7,
            3.15, 14, 1);
    private static final SupportSize HELD = new SupportSize(4.3, 2.5, 3, 7.4, 2.4, 53.6);
    /** How far out the fan's blades reach at their middles, their corners being 16 in out. */
    private static final double TIP = 40.2;
    /** The shroud's opening, and how deep it is. */
    private static final double RING = 33 * INCH / 2;
    private static final double DEEP = 3.5;

    /** The radiator in what holds it. */
    public RadiatorSupport support() {
        final RadiatorSling on = engine.frame().sling();
        return new RadiatorSupport(new Radiator(new Vec3(0, HIGH, AHEAD), true, CORE), HELD,
                new Vec3(on.rests(), on.top(), on.along()));
    }

    /** The fan, on the pulley over the crank's. */
    public EngineFan fan() {
        final Vec3 belt = engine.within(engine.engine(), " fan pulley").point("belt").at();
        final double on = belt.z();
        return new EngineFan(engine.carrying(), new Spot(belt.x(), belt.y()), new FanSize(new FanSize.Clutch(on,
                on + 2.9, on + 5, on + 14.5, 5, 12, 12.8, 6), on + 13.4, TIP, 14, 0.6, 9, 30, 5, 6));
    }

    public DeepShroud shroud() {
        return new DeepShroud(support().radiator(), fan().middle(), RING, DEEP);
    }

    /** What cools the engine's air. */
    public ChargeAir air() {
        return new ChargeAir(engine, support().face());
    }

    /** What the water goes through between the two. */
    public WaterHoses water() {
        return new WaterHoses(engine, support().radiator());
    }

    /** How all of it is joined to the truck {@code made} so far, and to each other. */
    List<Connection> joined(final Platform made) {
        final Part bar = new InFrame(made).named(TruckFrame.RADIATOR);
        final List<Connection> joined = new ArrayList<>(support().joined(bar, SlungBar.RADIATOR,
                support().mount(MOUNT, new ServiceParts.RadiatorRubbers())));
        final Part held = joined.get(1).carried();
        final Part tanks = joined.getLast().carrier();
        final Part clutch = fan().clutch();
        joined.add(new Connection(EngineFan.CLUTCH + " on the fan's pulley", engine.within(made, " fan pulley"), "belt",
                clutch, "pulley", Joining.BOLTED));
        joined.add(new Connection(EngineFan.FAN + " on its clutch", clutch, "fan", fan().fan(), "clutch",
                Joining.BOLTED));
        joined.add(new Connection(DeepShroud.SHROUD + " on the radiator", tanks, "middle", shroud().part(), "radiator",
                Joining.BOLTED));
        joined.addAll(water().joined(made, tanks));
        joined.addAll(air().joined(made, held));
        return joined;
    }
}
