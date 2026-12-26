package melons.innocent.rack.vehicles;

import melons.innocent.extended.running.Axles;
import melons.innocent.extended.running.Going;
import melons.innocent.extended.running.Road;
import melons.innocent.rack.loads.Resting;
import melons.innocent.rack.loads.Weighed;
import melons.innocent.rack.spec.Belt;
import melons.innocent.rack.spec.Foot;
import melons.innocent.rack.spec.RackFigures;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A vehicle whose wheels turn on the rack's belts. The belts all go at one speed and are held back as hard as the road
 * and the air would hold the vehicle, so its engine has as much to do as on a road. Straps keep it from walking off
 * them; they are not drawn.
 *
 * <p>Its axles are open: what turns one turns both its wheels as hard as the lighter pressed of them can take. So an
 * axle with a wheel off its belt drives nothing; that wheel turns in the air, twice as fast if the other stands. If no
 * driven axle has both its wheels pressed, the belts stand.
 *
 * @param vehicle the vehicle
 * @param rack    the rack
 */
public record OnBelts(Running vehicle, RackFigures rack) {

    private static final double GRAVITY = 9.81;
    /** How hard a tyre holds on its belt, as a share of what it carries. An estimate. */
    private static final double GRIP = 0.9;
    /** What two wheels in the air are to move: as heavy as so many kilograms at their treads, held back so hard. */
    private static final Road FREE = new Road(40, 0, 30, 100_000);
    private static final double METRE = 100;
    private static final List<String> SIDES = List.of("left ", "right ");

    /** What its driven wheels have to move, it resting so with {@code cargo} in it. */
    public Road road(final Resting resting, final Weighed.Cargo cargo, final Axles axles) {
        double held = 0;
        double all = 0;
        for (int k = 0; k < resting.left().size(); k++) {
            final double left = Math.max(0, resting.left().get(k).load());
            final double right = Math.max(0, resting.right().get(k).load());
            all += left + right;
            held += vehicle.drives(k, axles) ? 2 * Math.min(left, right) : 0;
        }
        final double moves = vehicle.moves(cargo);
        // what it draws rolls on wheels of its own, not on the belts, and is to be drawn all the same
        final double drawn = moves - vehicle.weighed().with(cargo).kilograms();
        return held <= 0 ? FREE : new Road(moves, vehicle.air(), vehicle.rolls() * GRAVITY * (all + drawn),
                GRIP * GRAVITY * held);
    }

    /** Whether its wheels drive the belts, or the belts stand. */
    public boolean drives(final Resting resting, final Axles axles) {
        for (int k = 0; k < resting.left().size(); k++) {
            if (vehicle.drives(k, axles) && !resting.left().get(k).lifted() && !resting.right().get(k).lifted()) {
                return true;
            }
        }
        return false;
    }

    /** How fast everything in it and under it turns, in turns a minute, by what its shaft is called. */
    public Map<String, Double> speeds(final Going going, final Resting resting) {
        final Axles axles = going.box().axles();
        final double wheels = vehicle.works().wheels(going.speed());
        final boolean belts = drives(resting, axles);
        final Map<String, Double> all = new LinkedHashMap<>();
        final Map<String, Double> under = new LinkedHashMap<>();
        final List<Foot> feet = vehicle.stance().feet();
        for (int k = 0; k < feet.size(); k++) {
            for (final String side : SIDES) {
                final boolean left = SIDES.getFirst().equals(side);
                final Resting.Wheel own = (left ? resting.left() : resting.right()).get(k);
                final Resting.Wheel other = (left ? resting.right() : resting.left()).get(k);
                all.put(side + feet.get(k).name() + " wheel", !own.lifted() ? belts ? wheels : 0
                        : !vehicle.drives(k, axles) ? 0 : belts || other.lifted() ? wheels : 2 * wheels);
                under.put(side + feet.get(k).name() + " belt", belts ? drums(going.speed()) : 0);
            }
        }
        final Map<String, Double> own = vehicle.speeds(new Running.Turning(going.engine().revs(),
                going.engine().fires(), vehicle.works().propeller(going.speed()), axles, all));
        all.putAll(own);
        all.putAll(under);
        return all;
    }

    private double drums(final double speed) {
        return rack.post().belt().map((Belt b) -> speed * METRE / (2 * Math.PI * (b.drum() + b.thick())) * 60)
                .orElse(0.0);
    }
}
