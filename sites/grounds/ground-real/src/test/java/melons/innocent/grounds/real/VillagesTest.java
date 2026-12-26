package melons.innocent.grounds.real;

import melons.innocent.grounds.core.Housed;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Stand-in houses put where the land-cover map has the Ao-Tai ridge built on: passed over where its file is not. */
@Tag("slow")
class VillagesTest {

    private final Place place = new Place("aotai");
    private final LandCover cover = new LandCover();

    @Test
    void housesStandOnlyByBuiltSquaresTheSameEveryTimeAndNoneWhereTheLandIsSteep() {
        Assumptions.assumeTrue(cover.had(place.north(), place.east()), "the land-cover file is not in the cache");
        final List<Housed> houses = new Villages(place, cover).houses((across, along) -> 0);
        System.out.println("stand-in houses on the Ao-Tai ridge: " + houses.size());
        assertTrue(houses.size() > 1_000, "villages there are: " + houses.size());
        assertEquals(houses, new Villages(place, cover).houses((across, along) -> 0), "the same every time");
        for (final Housed house : houses) {
            boolean near = false;
            for (int by = 0; by < 9 && !near; by++) {
                near = cover.at(place.north(house.foot().along() / 100 + (by / 3 - 1) * 2.2), place.east(house.foot()
                        .across() / 100 + (by % 3 - 1) * 2.2)) == Cover.BUILT;
            }
            assertTrue(near, "a house with no built ground within three metres");
            assertTrue(house.sort() >= 0 && house.sort() < Housed.SORTS && house.sized() >= 0.85 && house.sized()
                    <= 1.15, "of a sort and a size there is");
        }
        assertEquals(0, new Villages(place, cover).houses((across, along) -> across * 0.6).size(),
                "none on a slope of six in ten");
    }
}
