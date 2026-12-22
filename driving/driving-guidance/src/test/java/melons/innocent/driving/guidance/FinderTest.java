package melons.innocent.driving.guidance;

import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Where a car is found to be, over the ridge's road and over the made-up map alike. */
class FinderTest {

    private final MapWorks ridge = new MapWorks(new RidgeRoads().map());
    private final MapWorks town = new MapWorks(new TownMap().map());

    @Test
    void aCarIsFoundInItsLane() {
        for (final MapWorks map : List.of(ridge, town)) {
            final Finder finder = new Finder(map);
            final Driven driven = new Driven(map);
            map.works().forEach((name, works) -> works.ways().forEach(way -> {
                final List<Fix> lane = driven.lane(name, way, 40);
                for (int k = 0; k < lane.size(); k += 7) {
                    final List<Spot> spots = finder.spots(lane.get(k));
                    if (works instanceof PlainWorks) {
                        final Spot spot = spots.getFirst();
                        assertEquals(name, spot.section());
                        assertEquals(way, spot.way());
                        assertEquals(map.owned(name).of().name(), spot.of());
                        assertEquals((k + 0.5) / lane.size() * spot.length(), spot.along(), 100);
                        assertEquals(40, spot.off(), 10);
                        assertTrue(spot.with());
                    } else {
                        // where ways share their ground it may be on any of them, and all are told
                        assertTrue(spots.stream().anyMatch(spot -> spot.section().equals(name) && spot.way().comes()
                                .equals(way.comes()) && spot.way().goes().equals(way.goes())), name + way);
                    }
                }
            }));
        }
    }

    @Test
    void roundARampItIsOnTheTurnItStandsOn() {
        final Finder finder = new Finder(ridge);
        final String ramp = "Both ways round ramp 1";
        final List<Fix> lane = new Driven(ridge).lane(ramp, new Way(Way.MAIN, 1, Way.MAIN, 1), 0);
        final List<Double> heights = ridge.works().get(ramp).heights(lane.get(lane.size() / 2).x(), lane.get(lane
                .size() / 2).z()).stream().sorted(Comparator.reverseOrder()).toList();
        assertTrue(heights.size() >= 6, "" + heights);
        final Fix at = lane.get(lane.size() / 2);
        double before = Double.NEGATIVE_INFINITY;
        for (final double up : heights) {
            // it goes down eastward: the lower the turn, the further along, by about once round
            final double along = finder.spot(new Fix(at.x(), at.z(), up, at.yaw())).orElseThrow().along();
            assertTrue(along > before + 30_000, along + " and " + before);
            before = along;
            assertEquals(Optional.empty(), finder.spot(new Fix(at.x(), at.z(), up + 400, at.yaw())));
        }
    }

    @Test
    void oneThatGoesAgainstTheTrafficIsFoundToAndOneOffTheRoadIsNot() {
        final Finder finder = new Finder(ridge);
        final Fix right = new Driven(ridge).lane("Both ways round ramp 1", new Way(Way.MAIN, 1, Way.MAIN, 1), 0).get(
                100);
        final Spot wrong = finder.spot(new Fix(right.x(), right.z(), right.up(), right.yaw() + 180)).orElseThrow();
        assertEquals(Way.MAIN, wrong.way().comes());
        assertFalse(wrong.with());
        assertEquals(Optional.empty(), finder.spot(new Fix(right.x() + 100_000, right.z(), right.up(), right.yaw())));
    }
}
