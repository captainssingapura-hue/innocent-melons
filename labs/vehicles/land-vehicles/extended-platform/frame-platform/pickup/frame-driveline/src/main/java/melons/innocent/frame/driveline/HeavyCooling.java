package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.DeepShroud;
import melons.innocent.extended.cooling.EngineFan;
import melons.innocent.extended.cooling.Hose;
import melons.innocent.extended.cooling.Radiator;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.pickup.spec.FrameSize;
import melons.innocent.parts.core.Connection;
import melons.innocent.parts.core.Flange;
import melons.innocent.parts.core.Joining;
import melons.innocent.parts.core.Part;
import melons.innocent.powertrain.belts.OnTheFront;
import melons.innocent.powertrain.belts.WaterPump;
import melons.innocent.powertrain.petrol.front.OneBelt;
import melons.innocent.powertrain.petrol.front.TwoBelts;

import java.util.ArrayList;
import java.util.List;

/**
 * What keeps the heavy pickup's engine cool: a radiator on a support that stands on the rails' front body mounts, one
 * fan behind it that the engine turns, in a deep shroud, and a hose each way between it and the water pump: the one
 * that takes the water to it high on the left, the other low on the right. What is not made is as said of the light
 * one's, {@link Cooling}.
 *
 * @param engine the engine, where it is, the water pump on its front
 */
public record HeavyCooling(EngineInFrame engine) {

    private static final double BORE = 2.28;
    private static final double BENT = 8;
    /** How far the fan's blades are from the shroud's ring, and how deep the box of that is: both chosen. */
    private static final double CLEAR = 2;
    private static final double DEEP = 5;

    Radiator radiator() {
        return held().support().radiator();
    }

    private TwoBelts belts() {
        return engine.twoBelts();
    }

    private PickupRadiator held() {
        return new PickupRadiator(engine.frame());
    }

    EngineFan fan() {
        final OnTheFront front = belts().held().main();
        return new EngineFan(front.ahead(), front.layout().pump().at(),
                new CoolingSize(FrameSize.HEAVY).fan(front.layout().ahead()));
    }

    DeepShroud shroud() {
        return new DeepShroud(radiator(), fan().middle(), fan().size().tip() + CLEAR, DEEP);
    }

    /** From the pump out to the left, over the alternator, and up beside the fan's shroud. */
    Hose upper() {
        final Flange from = belts().pump().outlet();
        final Flange to = radiator().inlet();
        final Vec3 out = from.at().plus(from.way().times(13));
        return new Hose(Cooling.UPPER, from, to, List.of(out, new Vec3(to.at().x(), to.at().y(), to.at().z() - 12)),
                BORE, BENT);
    }

    /** From the pump out to the right, over the compressor and ahead of its pulley, and down beside the shroud. */
    Hose lower() {
        final Flange from = belts().pump().inlet();
        final Flange to = radiator().outlet();
        final Vec3 out = from.at().plus(from.way().times(13));
        final double ahead = to.at().z() - 11;
        return new Hose(Cooling.LOWER, from, to, List.of(out, new Vec3(to.at().x(), out.y() - 5, ahead),
                new Vec3(to.at().x(), to.at().y(), ahead)), BORE, BENT);
    }

    /** How its parts are joined to what is {@code made} so far, and to each other. */
    List<Connection> joined(final InFrame made) {
        final List<Connection> joined = new ArrayList<>(held().joined(made));
        final Part tanks = joined.getLast().carrier();
        final Part pump = made.named(WaterPump.NAME);
        final Part clutch = fan().clutch();
        joined.add(new Connection(EngineFan.CLUTCH + " on the water pump's pulley", made.named(OneBelt.PUMP), "belt",
                clutch, "pulley", Joining.BOLTED));
        joined.add(new Connection(Fans.FAN + " on its clutch", clutch, "fan", fan().fan(), "clutch", Joining.BOLTED));
        joined.add(new Connection(Fans.SHROUD + " on the radiator", tanks, "middle", shroud().part(), "radiator",
                Joining.BOLTED));
        joined.addAll(upper().joined(pump, "out", tanks, "in"));
        joined.addAll(lower().joined(pump, "in", tanks, "out"));
        return joined;
    }
}
