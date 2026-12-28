package melons.innocent.frame.driveline;

import melons.innocent.extended.cooling.Hose;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.belts.WaterPump;

import java.util.ArrayList;
import java.util.List;

/**
 * What keeps the light pickup's engine cool: a radiator on a support that stands on the rails' front body mounts, two
 * fans behind it, and a hose each way between it and the water pump, the upper one taking the water to it. The bottle
 * the water swells into, the gearbox's own cooler and the turbochargers', and the air conditioning's, are not made.
 *
 * @param engine the engine, where it is, the water pump on its front
 */
public record Cooling(EngineInFrame engine) {

    /** What the hoses are called. */
    public static final String UPPER = "upper radiator hose";
    public static final String LOWER = "lower radiator hose";
    /** The hoses: how far round inside; how round they bend. */
    private static final double BORE = 1.935;
    private static final double BENT = 9;

    Radiator radiator() {
        return held().support().radiator();
    }

    private WaterPump pump() {
        return engine.oneBelt().pump();
    }

    private PickupRadiator held() {
        return new PickupRadiator(engine.frame());
    }

    /** From the pump up over the belt, across to the right and ahead. */
    Hose upper() {
        final Flange from = pump().outlet();
        final Flange to = radiator().inlet();
        return new Hose(UPPER, from, to, List.of(from.at().plus(from.way().times(13)),
                to.at().plus(to.way().times(5))), BORE, BENT);
    }

    /** From the pump ahead over the belt and down to the left. */
    Hose lower() {
        final Flange from = pump().inlet();
        final Flange to = radiator().outlet();
        return new Hose(LOWER, from, to, List.of(from.at().plus(from.way().times(9)),
                to.at().plus(to.way().times(5.5))), BORE, BENT);
    }

    /** How its parts are joined to what is {@code made} so far, and to each other. */
    List<Connection> joined(final InFrame made) {
        final List<Connection> joined = new ArrayList<>(held().joined(made));
        final Part tanks = joined.getLast().carrier();
        final Fans fans = new Fans(radiator());
        final Part shroud = fans.shroud();
        final Part pump = made.named(WaterPump.NAME);
        joined.add(new Connection(Fans.SHROUD + " on the radiator", tanks, "middle", shroud, "radiator",
                Joining.BOLTED));
        joined.add(new Connection(Fans.FAN, shroud, "fan, right", fans.fan(), "shroud", Joining.BOLTED));
        joined.addAll(upper().joined(pump, "out", tanks, "in"));
        joined.addAll(lower().joined(pump, "in", tanks, "out"));
        return joined;
    }
}
