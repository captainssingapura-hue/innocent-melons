package melons.innocent.frame.truck;

import com.example.fxsuite.vulkan.space.Vec3;
import melons.innocent.extended.cooling.EngineFan;
import melons.innocent.extended.rear.Flange;
import melons.innocent.extended.travel.Hinge;
import melons.innocent.extended.travel.Lifted;
import melons.innocent.extended.travel.Posture;
import melons.innocent.extended.travel.Spinning;
import melons.innocent.extended.travel.Turns;
import melons.innocent.frame.axles.TruckRiding;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * What of a truck is seen to turn as it runs, and with which shaft: what the belts on its engine's front run round, its
 * fan, the shafts to its driven axles, the gears in those, and its wheels. The belts and the tyres go round too, but
 * are as round one way as another; so do the engine and the gearbox inside, which are closed in.
 *
 * <p>The shafts go round as the crank does, their tops to the truck's left.
 *
 * @param truck the truck
 */
public record TruckTurning(DrivenTruck truck) {

    /** The shafts it goes by, as what turns them says them; a wheel's own is called as the wheel is. */
    public static final String CRANK = "crank";
    public static final String FAN = "fan";
    public static final String SHAFT = "propeller shaft";
    /** How fast its fan goes for its pulley, the clutch between slipping: an estimate for water not yet hot. */
    private static final double SLIPS = 0.3;
    private static final String FANNED = " fan pulley";

    /** All that turns as it is, where it stands; but not what bends as it turns, {@link #shafts}. */
    public List<Spinning> spinning() {
        final List<Spinning> all = new ArrayList<>();
        final DieselInTruck engine = truck.engine();
        final Vec3 way = engine.carrying().way(new Vec3(0, 0, 1));
        engine.belted().forEach((part, going) -> all.add(new Spinning(part, new Hinge(engine
                .carrying().at(going.middle()), way), CRANK, going.turns())));
        final EngineFan fan = truck.cooling().fan();
        for (final String part : List.of(EngineFan.CLUTCH, EngineFan.FAN)) {
            all.add(new Spinning(part, new Hinge(fan.middle(), way), FAN, 1));
        }
        all.addAll(truck.riding().turning(SHAFT));
        return all;
    }

    /** How fast its fan turns with the crank at {@code revs}. */
    public double fans(final double revs) {
        return revs * SLIPS * truck.engine().belted().entrySet().stream()
                .filter(on -> on.getKey().endsWith(FANNED)).findFirst().orElseThrow().getValue().turns();
    }

    /** Its shafts with so many {@code turns} made, each of its axles {@code lifted} so, from the front. */
    public Posture shafts(final List<Lifted> lifted, final Turns turns) {
        final TruckRiding riding = truck.riding();
        // each goes backward from what drives it: the same turn is the other way seen along it
        final double turn = -2 * Math.PI * Math.IEEEremainder(turns.of(SHAFT), 1);
        final Flange axle = riding.flange(lifted);
        final TruckShafts shafts = truck.shafts();
        final Map<String, Posture.Placed> all = new LinkedHashMap<>();
        all.put(TruckShafts.FIRST, new Posture.Placed(shafts.first().mesh(turn)));
        all.put(TruckShafts.SECOND, new Posture.Placed(shafts.second().mesh(axle, turn)));
        return new Posture(all).with(riding.between(lifted, turn));
    }
}
