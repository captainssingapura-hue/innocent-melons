package melons.innocent.maps.land;

import melons.innocent.grounds.walk.Called;
import melons.innocent.grounds.works.Base;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Features are laid over a place's chart one by one, none of them changing it for another. */
class ChartTest {

    /** A feature of somebody's. */
    private record Feature(String name) implements Layer {

        @Override
        public void draw(final Sheet sheet) {
        }
    }

    private final Layer road = new Feature("road");
    private final Layer hotels = new Feature("hotels");
    private final Chart place = new Chart(new Base("hill", "a hill", new Cone(0, 0, 4).land(),
            List.of(new Tower()), List.of(),
            new Called(), below -> below, "0,0,0,0"), "the land's");

    @Test
    void whatIsAddedLiesOverWhatIsThereAndThePlaceStaysAsItWas() {
        final Chart roads = place.with(road);
        assertEquals(List.of(road, hotels), roads.with(hotels).layers());
        assertEquals(List.of(road), roads.layers());
        assertEquals(List.of(), place.layers());
    }

    @Test
    void whoeverIsCreditedTwiceIsNamedOnce() {
        assertEquals(List.of("the land's", "the map's"), place.credited("the map's").credited("the land's").credited(
                "the map's").with(road).credits());
    }
}
