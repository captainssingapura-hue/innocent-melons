package melons.innocent.grounds.works;

import com.example.fxsuite.vulkan.onfoot.InScene;
import com.example.fxsuite.vulkan.onfoot.Underneath;
import melons.innocent.core.index.Bounds;
import melons.innocent.core.motion.Spot;
import melons.innocent.grounds.core.Ground;
import melons.innocent.grounds.core.Heights;
import melons.innocent.grounds.core.Pad;
import melons.innocent.grounds.core.Relief;
import melons.innocent.towers.core.Tower;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** What there is at a spot: the groundwork asked first, and the terrain only where that leaves it to it. */
class EarthlyTest {

    /** A land that is as high everywhere. */
    private record Level(double up) implements Heights {

        @Override
        public double high(final double across, final double along) {
            return up;
        }

        @Override
        public Ground cover(final double high, final double upward) {
            return Ground.GRASS;
        }
    }

    private final Rim rim = new Rim();
    private final Sited piers = new Shown(new Sited(rim.natural(), rim.tower(), List.of(rim.asked()))).sited()
            .getFirst();

    @Test
    void itIsAsTheLandIsWalkedOnAndTheGroundworksInItAreTogether() {
        for (final Sited sited : List.of(piers, piers.filled(new Filled.Solid()), piers.filled(new Filled.Earth(20,
                150)))) {
            final Earthly earthly = sited.earthly();
            // the land as it is walked on, with no building and no groundwork on it
            final Underneath below = new Underneath(new InScene(sited.land().scene(), false), -100_000);
            final Sited.Plot plot = sited.plots().getFirst();
            final Work work = sited.work(plot);
            final Random chance = new Random(7);
            final int[] did = new int[Does.values().length];
            for (int k = 0; k < 150_000; k++) {
                final Spot spot = new Spot(plot.site().across() + 4_000 * (2 * chance.nextDouble() - 1), plot.site()
                        .foot() + 3_000 * (2 * chance.nextDouble() - 1), plot.site().along() + 4_000 * (2 * chance
                                .nextDouble() - 1));
                final Does does = work.at(spot);
                did[does.ordinal()]++;
                final boolean was = spot.up() <= below.under(spot.across(), spot.along()) || does == Does.ADDS;
                final Earthly.Found found = earthly.at(spot);
                assertEquals(was, found.solid(), "at " + spot);
                assertEquals(does == Does.NOTHING ? Optional.empty() : Optional.of(plot.work()), found.of());
            }
            for (final Does one : Does.values()) {
                assertTrue(did[one.ordinal()] > 100, one + " only " + did[one.ordinal()] + " times");
            }
        }
    }

    @Test
    void aGroundworkTakesOutAndPutsThereWhateverTheTerrainHas() {
        final Relief flat = new Relief(new Level(1_000), 1_000_000, 1_000_000, 100_000, 5_000);
        // a trench five metres deep with a wall in it, and beside it a bank three metres high
        final Work trench = new Work("a trench", new Pad(0, 0, 400, 900, 500, 1, 600), List.of(new Bounds(
                new Spot(-50, 500, -900), new Spot(50, 800, 900))));
        final Work bank = new Work("a bank", new Pad(20_000, 0, 400, 400, 1_300, 1, 0), List.of(new Bounds(
                new Spot(19_600, 900, -400), new Spot(20_400, 1_300, 400))));
        final Earthly earthly = new Earthly(flat, List.of(trench, bank));
        assertEquals(new Earthly.Found(false, Optional.of("a trench")), earthly.at(new Spot(300, 700, 0)));
        assertEquals(new Earthly.Found(true, Optional.of("a trench")), earthly.at(new Spot(0, 700, 0)));
        assertEquals(new Earthly.Found(true, Optional.empty()), earthly.at(new Spot(300, 400, 0)));
        // its side goes up as much as it goes out: under the side is the land, over it nothing
        assertEquals(new Earthly.Found(true, Optional.empty()), earthly.at(new Spot(600, 650, 0)));
        assertEquals(new Earthly.Found(false, Optional.of("a trench")), earthly.at(new Spot(600, 750, 0)));
        assertEquals(new Earthly.Found(true, Optional.of("a bank")), earthly.at(new Spot(20_000, 1_200, 0)));
        assertEquals(new Earthly.Found(true, Optional.of("a bank")), earthly.at(new Spot(20_000, 950, 0)));
        assertEquals(new Earthly.Found(false, Optional.empty()), earthly.at(new Spot(10_000, 1_200, 0)));
        assertEquals(new Earthly.Found(true, Optional.empty()), earthly.at(new Spot(10_000, 900, 0)));
    }

    @Test
    void aBuildingIsSetInItsGroundworkByTheGlueAndNoDeeper() {
        for (final Sited sited : List.of(piers, piers.filled(new Filled.Solid()), piers.filled(new Filled.Earth(20,
                150)))) {
            assertEquals(List.of(), new Joined(sited).problems());
        }
        // and two that stand in each other's groundwork are found
        final Sited.Asked one = rim.asked();
        final Tower tower = rim.tower();
        final Sited.Asked other = new Sited.Asked(tower.existence("another", one.building().given()), "another", one
                .across() + 500, one.along(), one.filled());
        assertTrue(new Joined(new Sited(rim.natural(), tower, List.of(one, other))).problems().size() >= 2);
    }
}
