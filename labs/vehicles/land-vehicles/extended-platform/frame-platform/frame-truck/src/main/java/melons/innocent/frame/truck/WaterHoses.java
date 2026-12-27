package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.Hose;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.extended.engine.HoseJoint;
import melons.innocent.extended.engine.ThermostatHousing;
import melons.innocent.extended.rear.Flange;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Group;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Made;
import melons.innocent.parts.core.Material;
import melons.innocent.parts.core.Part;
import melons.innocent.parts.core.Platform;
import melons.innocent.vehiclelab.forms.Spot;

import java.util.ArrayList;
import java.util.List;

/**
 * The two hoses between a truck's engine and its radiator, a clamp at either end of each: the upper from what the
 * thermostat is in, behind the fan and up beside it to the tank on top; the lower from the other tank, low between the
 * rails, back to under the water pump.
 *
 * @param engine   the engine, in its frame
 * @param radiator the radiator
 */
public record WaterHoses(DieselInTruck engine, Radiator radiator) {

    private static final double BORE = 2.5 * 2.54 / 2;
    private static final double BENT = 8;
    /** How far out the lower one goes past the front spring's hanger, and until how far ahead of the axle. */
    private static final double PAST = 27.5;
    private static final double UNTIL = 73;
    /** How far ahead of the front axle the upper one goes up, between the fan's belt and the fan. */
    private static final double BEHIND_FAN = 75.4;
    private static final String HOUSING = " thermostat housing";
    private static final String PUMP = " water pump";
    private static final String IN = "in";
    private static final HoseJoint CLAMPED = new HoseJoint(new Spot(BORE, BORE), new Spot(6, Hose.WALL), 0,
            new Spot(1.2, 0.1), 40, Group.COOLING, new Made(Material.RUBBER, true), new Made(Material.STEEL, true));

    /** From the engine to the radiator. */
    public Hose upper() {
        final Flange from = new Flange(engine.at(HOUSING, ThermostatHousing.OUT), engine.carrying()
                .way(new Vec3(0, 0, 1)));
        final Flange to = radiator.inlet();
        final Vec3 out = from.at().plus(from.way().times((BEHIND_FAN - from.at().z()) / from.way().z()));
        return new Hose(TruckCooler.UPPER, from, to, List.of(out, new Vec3(to.at().x(), to.at().y(), BEHIND_FAN)), BORE,
                BENT);
    }

    /** Back from the radiator, the pump's neck open downward. */
    public Hose lower() {
        final Flange from = new Flange(engine.at(PUMP, IN), engine.carrying().way(new Vec3(0, -1, 0)));
        final Flange to = radiator.outlet();
        final Vec3 under = from.at().plus(from.way().times((to.at().y() - from.at().y()) / from.way().y()));
        return new Hose(TruckCooler.LOWER, from, to, List.of(from.at().plus(from.way().times(6)),
                new Vec3(-PAST, under.y(), under.z()),
                new Vec3(-PAST, under.y(), UNTIL), to.at().plus(to.way().times(3))), BORE,
                BENT);
    }

    /** How they are joined to the engine in {@code made} and to the radiator's {@code tanks}. */
    List<Connection> joined(final Platform made, final Part tanks) {
        final List<Connection> joined = new ArrayList<>(clamped(upper(), engine.within(made, HOUSING),
                ThermostatHousing.OUT, tanks, IN));
        joined.addAll(clamped(lower(), engine.within(made, PUMP), IN, tanks, "out"));
        return joined;
    }

    private List<Connection> clamped(final Hose hose, final Part on, final String neck, final Part tanks,
                                     final String other) {
        final List<Connection> joined = new ArrayList<>(hose.joined(on, neck, tanks, other));
        final Part part = joined.getFirst().carried();
        for (int k = 1; k <= 2; k++) {
            final String at = "clamp " + k;
            final Flange end = k == 1 ? hose.from() : hose.to();
            final Vec3 middle = part.point(at).at().minus(part.point("engine").at()).plus(hose.from().at());
            joined.add(new Connection(hose.name() + ", " + at, part, at, CLAMPED.clamp(hose.name() + "'s "
                    + at, k, middle, end.way()), "on", Joining.SEATED));
        }
        return joined;
    }
}
