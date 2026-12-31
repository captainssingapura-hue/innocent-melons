package melons.innocent.demos.minimap;

import melons.innocent.demos.roads.ride.InTheVillage;
import melons.innocent.demos.roads.ride.Machine;
import melons.innocent.demos.roads.ride.Machines;
import melons.innocent.demos.roads.ride.RoughRide;
import melons.innocent.grounds.works.Outing;

import java.io.IOException;
import java.util.Set;

/**
 * The mini map gone about: a figure on foot in the village street, a motorcycle and two cars on the road beside it,
 * each taken and left with T ({@link InTheVillage}). {@code -Dride.at=} and {@code -Dride.saloon=} say how far along
 * the road the motorcycle stands, the figure beside it, and the saloon is parked, in metres. With
 * {@code -Dride.machine=none} it is walked and flown over as any map is, with no machine on it; and so it is where
 * {@code -Dbench.at=} says somewhere else to begin.
 */
public final class MiniMapWalk {

    /**
     * How far along the road, in metres, the machines stand between the shops: the motorcycle, the large car behind it,
     * and the saloon over the road, facing the other way. Nothing stops one machine going through another, so none is
     * parked before another.
     */
    private static final double MOTORCYCLE = 702;
    private static final double SUV = 690;
    private static final double SALOON = 3_172;

    public static void main(final String[] args) throws IOException {
        final boolean none = "none".equals(System.getProperty("ride.machine")) || System.getProperty("bench.at")
                != null;
        new MiniMapWalk().outing(none ? Set.of() : new Machines().onRoads()).run();
    }

    /** It made ready to go, with these {@code machines}: with none of them, as any map is walked. */
    public Outing outing(final Set<Machine> machines) {
        final MiniMap.Whole map = new MiniMap().whole();
        return machines.isEmpty() ? map.walk().outing() : new InTheVillage(map.walk().opened(), map.road(), said(
                "ride.at", MOTORCYCLE), SUV, said("ride.saloon", SALOON), machines).outing();
    }

    /** It made ready to go in whatever the run asks for, set down on its road and free to leave it. */
    public Outing free() {
        final MiniMap.Whole map = new MiniMap().whole();
        return new RoughRide(map.walk(), map.road(), "The village's road", MOTORCYCLE).outing();
    }

    /** It made ready to go with one machine of each type by its road, those {@code asked} for to begin with. */
    public Outing slots(final Set<Machine> asked) {
        final MiniMap.Whole map = new MiniMap().whole();
        return new RoughRide(map.walk(), map.road(), "The village's road", MOTORCYCLE).slots(asked);
    }

    private double said(final String name, final double otherwise) {
        return Double.parseDouble(System.getProperty(name, String.valueOf(otherwise)));
    }
}
