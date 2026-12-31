package melons.innocent.demos.silverstone.ride;

import melons.innocent.demos.roads.RoadWalk;
import melons.innocent.demos.roads.ride.Machine;
import melons.innocent.demos.roads.ride.OverRoad;
import melons.innocent.demos.roads.ride.Ridable;
import melons.innocent.demos.roads.ride.Works;
import melons.innocent.demos.silverstone.SilverstoneCircuitBase;
import melons.innocent.grounds.works.Base;
import melons.innocent.grounds.works.Outing;
import melons.innocent.maps.silverstone.SilverstoneCircuit;
import melons.innocent.road.sections.MapWorks;

import java.io.IOException;

/** A lap of Silverstone's circuit on the GLM motorcycle, or with whatever machine is chosen. */
public final class SilverstoneRide {

    private static final double FASTEST = 160;

    public static void main(final String[] args) throws IOException {
        new SilverstoneRide().over().alone(Machine.MOTORCYCLE).run();
    }

    /** The land with the circuit on it, walked and flown over, the circuit's map beside. */
    public Outing walk() {
        return new RoadWalk(new SilverstoneCircuitBase().base(), new SilverstoneCircuit().map(),
                SilverstoneCircuit.NAME).outing();
    }

    /** That land, and the way round. */
    public OverRoad over() {
        final Base base = new SilverstoneCircuitBase().base();
        final SilverstoneCircuit circuit = new SilverstoneCircuit();
        final MapWorks map = new MapWorks(circuit.map());
        return new OverRoad(base, new Ridable(map, circuit.lap(map), new Works(circuit.works()), base.called().datum(),
                FASTEST), SilverstoneCircuit.NAME);
    }
}
