package melons.innocent.demos.aotai.ride;

import java.io.IOException;
import melons.innocent.demos.aotai.road.AoTaiRoadBase;
import melons.innocent.demos.roads.ride.AllInOne;
import melons.innocent.demos.roads.ride.CarRide;
import melons.innocent.demos.roads.ride.OverRoad;
import melons.innocent.demos.roads.ride.Ridable;
import melons.innocent.demos.roads.ride.RoadRide;
import melons.innocent.demos.roads.ride.Works;
import melons.innocent.grounds.works.Base;
import melons.innocent.maps.aotai.road.RidgeGroundworks;
import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;

/**
 * The Ao-Tai road ridden on the GLM motorcycle, there and back: from where it comes on at its west end to the top of
 * 拔仙台, where it turns back, and back again. With {@code -Dride.machine=car} it is driven in the GLM car instead, by
 * the car's engine, along the same way; {@code -Dride.car=santana} makes that the retro saloon, and {@code
 * -Dride.car=tractor} the road tractor by itself. With {@code -Dride.machine=all} a figure, the motorcycle and both
 * cars are on the road at once, in one run, the figure taking and leaving each with T ({@link AllInOne}). The walk
 * and the flight of the map are its own main's, left as they are.
 *
 * <p>With {@code -Dride.machine=car} and {@code -Dride.engine=offroad} the car is moved by the off-road engine, on the
 * road or off it, over whatever land its wheels take it; {@code -Dride.beside=} so many metres sets it down that far to
 * the right of the road to begin with, and {@code -Dride.mock=true} makes it the plain one that engines are made with.
 *
 * <p>It is for playing, so what the card is told is not looked over as it is told: looked over, it has a third of its
 * pictures a second. {@code -Dbench.checks=true} has it looked over, for finding what is drawn wrong.
 */
public final class AoTaiRide {

    private static final double FASTEST = 100;
    private static final String TITLE = "The Ao-Tai road";


    public static void main(final String[] args) throws IOException {
        // before anything opens the card, which reads it
        System.setProperty("bench.checks", System.getProperty("bench.checks", "false"));
        final OverRoad over = new AoTaiRide().over();
        final Base base = over.base();
        final Ridable road = over.road();
        final String machine = System.getProperty("ride.machine", "motorcycle");
        if ("all".equals(machine)) {
            new AllInOne(base, road).run();
        } else if ("car".equals(machine)) {
            new CarRide(base, road, TITLE).driven();
        } else {
            new RoadRide(base, road, TITLE).ridden();
        }
    }

    /** The ridge with its road, and the way along it. */
    public OverRoad over() {
        final Base base = new AoTaiRoadBase().base();
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        return new OverRoad(base, new Ridable(map, map.courses(RidgeRoads.NAME).getFirst(), new Works(
                new RidgeGroundworks().all()), base.called().datum(), FASTEST), TITLE);
    }
}
