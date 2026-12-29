package melons.innocent.demos.roads.ride;

import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Outing;

import java.util.Set;

/**
 * A base and the way over its roads, gone along with whatever is chosen: a figure with the machines it may take, or one
 * machine by itself, ridden or driven from the start.
 *
 * @param base  the base
 * @param road  the way over its roads
 * @param title what the roads' map is called, in a window beside a machine by itself
 */
public record OverRoad(Base base, Ridable road, String title) {

    /** With a figure on foot, and these {@code machines}, one at least. */
    public Outing afoot(final Set<Machine> machines) {
        return new AllInOne(base, road, machines).outing();
    }

    /** On or in {@code machine}, with nobody else there. */
    public Outing alone(final Machine machine) {
        return switch (machine) {
            case MOTORCYCLE -> new RoadRide(base, road, title).outing();
            case SUV, SALOON -> new CarRide(base, road, title).outing(machine == Machine.SALOON);
            case TRUCK, BUS, FARM_TRACTOR, QUAD, SIDECAR -> throw new IllegalArgumentException(machine.called()
                    + " is on no road");
        };
    }
}
