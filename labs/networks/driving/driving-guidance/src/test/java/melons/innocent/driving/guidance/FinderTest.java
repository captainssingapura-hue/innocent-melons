package melons.innocent.driving.guidance;

import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.Way;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Test;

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
    void whereOneRoadGoesOverAnotherItIsOnTheOneItStandsOn() {
        // the road off the third winding road goes over that one's second leg
        final Finder finder = new Finder(ridge);
        final Fix over = new Driven(ridge).lane("Eastbound 4", new Way(Way.MAIN, 1, Way.MAIN, 1), 0).stream().filter(
                fix -> ridge.levels(fix.x(), fix.z()).getLast() - ridge.levels(fix.x(), fix.z()).getFirst() > 500)
                .findFirst().orElseThrow();
        final double under = ridge.levels(over.x(), over.z()).getFirst();
        assertEquals("Eastbound 4", finder.spot(over).orElseThrow().section());
        assertTrue(finder.spot(new Fix(over.x(), over.z(), under, over.yaw())).orElseThrow().section().startsWith(
                "Both ways winding up 3"));
        assertEquals(Optional.empty(), finder.spot(new Fix(over.x(), over.z(), (over.up() + under) / 2, over.yaw())));
    }

    @Test
    void oneThatGoesAgainstTheTrafficIsFoundToAndOneOffTheRoadIsNot() {
        final Finder finder = new Finder(ridge);
        final Fix right = new Driven(ridge).lane("Both ways winding up 4 leg 2", new Way(Way.MAIN, 1, Way.MAIN, 1), 0)
                .get(100);
        final Spot wrong = finder.spot(new Fix(right.x(), right.z(), right.up(), right.yaw() + 180)).orElseThrow();
        assertEquals(Way.MAIN, wrong.way().comes());
        assertFalse(wrong.with());
        assertEquals(Optional.empty(), finder.spot(new Fix(right.x() + 100_000, right.z(), right.up(), right.yaw())));
    }
}
