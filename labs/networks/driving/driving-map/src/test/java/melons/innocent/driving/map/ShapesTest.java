package melons.innocent.driving.map;

import melons.innocent.maps.aotai.road.RidgeRoads;
import melons.innocent.road.sections.MapWorks;
import melons.innocent.road.sections.PlainWorks;
import melons.innocent.road.sections.town.TownMap;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What is drawn of a map of roads: of the ridge's and of the made-up one alike. */
class ShapesTest {

    @Test
    void everySectionIsDrawnTheLowestFirst() {
        for (final MapWorks map : List.of(new MapWorks(new RidgeRoads().map()), new MapWorks(new TownMap().map()))) {
            final List<Shape> all = new Shapes(map).all();
            assertEquals(map.works().keySet(), all.stream().map(Shape::section).collect(Collectors.toSet()));
            for (int k = 1; k < all.size(); k++) {
                assertTrue(all.get(k).up() >= all.get(k - 1).up());
            }
        }
    }

    @Test
    void aRoadForBothWaysHasALineBetweenThem() {
        final MapWorks map = new MapWorks(new RidgeRoads().map());
        final List<Shape> ridge = new Shapes(map).all();
        // where a plain piece of it is a road for both ways: the winding roads, and the roads to the lakes
        ridge.forEach(shape -> assertEquals(map.works().get(shape.section()) instanceof PlainWorks plain && plain
                .spec().both().isPresent() ? 1 : 0, shape.middles().size(), shape.section()));
        ridge.forEach(shape -> assertEquals(List.of(), shape.lanes(), "one lane each way"));
        final List<Shape> town = new Shapes(new MapWorks(new TownMap().map())).all();
        final Shape ring = town.stream().filter(shape -> shape.section().equals("Ring Road 2, 5084.832 m along"))
                .findFirst().orElseThrow();
        assertEquals(2, ring.lanes().size());
    }
}
