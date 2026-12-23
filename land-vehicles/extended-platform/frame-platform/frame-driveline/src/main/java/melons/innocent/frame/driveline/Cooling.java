package melons.innocent.frame.driveline;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.corner.Making;
import melons.innocent.extended.existences.ServiceParts;
import melons.innocent.extended.pipes.Bends;
import melons.innocent.extended.pipes.BentPipe;
import melons.innocent.extended.rear.Flange;
import melons.innocent.frame.axles.InFrame;
import melons.innocent.frame.model.CabArm;
import melons.innocent.glm.core.Connection;
import melons.innocent.glm.core.Group;
import melons.innocent.glm.core.Joining;
import melons.innocent.glm.core.Made;
import melons.innocent.glm.core.Material;
import melons.innocent.glm.core.Part;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What keeps the engine cool: a radiator on a support that stands on the rails' front body mounts, two fans behind it,
 * and a hose each way between it and the water pump, the upper one taking the water to it. The bottle the water swells
 * into, the gearbox's own cooler and the turbochargers', and the air conditioning's, are not made.
 *
 * @param driven what is on the engine's front, the water pump in it
 */
public record Cooling(BeltDriven driven) {

    /** What the hoses are called. */
    public static final String UPPER = "upper radiator hose";
    public static final String LOWER = "lower radiator hose";
    /** The hoses: how far round inside, how thick; how far they reach over a neck; how round they bend. */
    private static final double BORE = 1.935;
    private static final double WALL = 0.45;
    private static final double OVER = 3;
    private static final double BENT = 9;

    RadiatorSupport support() {
        return new RadiatorSupport(driven.engine().frame());
    }

    /** From the pump up over the belt, across to the right and ahead. */
    Part upper() {
        final Flange from = driven.pump().outlet();
        final Flange to = support().radiator().inlet();
        return hose(UPPER, from, to, List.of(from.at().plus(from.way().times(13)),
                to.at().plus(to.way().times(5))));
    }

    /** From the pump ahead over the belt and down to the left. */
    Part lower() {
        final Flange from = driven.pump().inlet();
        final Flange to = support().radiator().outlet();
        return hose(LOWER, from, to, List.of(from.at().plus(from.way().times(9)),
                to.at().plus(to.way().times(5.5))));
    }

    private Part hose(final String name, final Flange from, final Flange to, final List<Vec3> corners) {
        final List<Vec3> all = new ArrayList<>(List.of(from.at().minus(from.way().times(OVER))));
        all.addAll(corners);
        all.add(to.at().minus(to.way().times(OVER)));
        final Map<String, Vec3> named = new LinkedHashMap<>();
        named.put("pump", from.at());
        named.put("radiator", to.at());
        return new Making(new Made(Material.RUBBER, true)).part(name, Group.COOLING, false, named,
                new BentPipe(new Bends(all, BENT).course(), BORE + WALL, WALL, 24).mesh())
                .as(new ServiceParts.RadiatorHose());
    }

    /** How its parts are joined to what is {@code made} so far, and to each other. */
    List<Connection> joined(final InFrame made) {
        final RadiatorSupport support = support();
        final Fans fans = new Fans(support.radiator());
        final Part mount = support.mount();
        final Part frame = support.part();
        final Part rubbers = support.rubbers();
        final Part tanks = support.radiator().tanks();
        final Part shroud = fans.shroud();
        final Part pump = made.named(WaterPump.NAME);
        final Part upper = upper();
        final Part lower = lower();
        return List.of(new Connection(RadiatorSupport.MOUNT,
                        made.named(driven.engine().frame().frontBodyMount().name()), CabArm.TOP, mount, "arm",
                        Joining.SEATED),
                new Connection(RadiatorSupport.NAME + " on its mounts", mount, "support", frame, "mount, right",
                        Joining.BOLTED),
                new Connection(RadiatorSupport.RUBBERS, frame, "radiator", rubbers, "support", Joining.SEATED),
                new Connection("radiator in its rubbers", rubbers, "pin", tanks, "lower pin, right", Joining.SEATED),
                new Connection(Radiator.CORE + " in its tanks", tanks, "middle", support.radiator().core(), "middle",
                        Joining.SEATED),
                new Connection(Fans.SHROUD + " on the radiator", tanks, "middle", shroud, "radiator", Joining.BOLTED),
                new Connection(Fans.FAN, shroud, "fan, right", fans.fan(), "shroud", Joining.BOLTED),
                new Connection(UPPER + ", pump", pump, "out", upper, "pump", Joining.SEATED),
                new Connection(UPPER + ", radiator", tanks, "in", upper, "radiator", Joining.SEATED),
                new Connection(LOWER + ", pump", pump, "in", lower, "pump", Joining.SEATED),
                new Connection(LOWER + ", radiator", tanks, "out", lower, "radiator", Joining.SEATED));
    }
}
