package melons.innocent.demos.town;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** A town of every building there is. */
class EverythingTest {

    private final Town town = new Town();

    @Test
    void everyBuildingStandsOnceBesideTheFlatsAndTheSandsAreLeftOut() {
        final List<String> names = town.housing().stream().map(Housing.Block::name).toList();
        assertEquals(names.size(), new HashSet<>(names).size(), "each is called something of its own");
        final int once = town.designs().size() - new Flats().designs().size();
        assertEquals(IntStream.range(0, once).boxed().toList(), town.housing().stream().map(Housing.Block::design)
                .filter(design -> design < once).sorted().toList());
        assertTrue(names.contains("Republic Plaza") && names.contains("Town church"));
        assertTrue(names.stream().noneMatch(List.of("Wall tower", "Sky park")::contains));
    }

    @Test
    void noneStandsInAnotherNorOnARoad() {
        final List<Housing.Block> all = town.housing();
        for (int one = 0; one < all.size(); one++) {
            for (int other = one + 1; other < all.size(); other++) {
                assertTrue(!all.get(one).footprint().meets(all.get(other).footprint(), 300),
                        all.get(one).name() + " and " + all.get(other).name());
            }
        }
    }

    @Test
    void eachStandsOnABlockAndOnlyAFewSmallOnesShareOneAndNobodyIsInThePark() {
        final Grid grid = (Grid) town.roads();
        final Map<Grid.Spot, Integer> many = new HashMap<>();
        for (final Housing.Block block : town.housing()) {
            final Footprint there = block.footprint();
            final Grid.Spot spot = new Grid.Spot(at(grid, there.across0(), there.across1()), at(grid, there.along0(),
                    there.along1()));
            assertFalse(grid.park(spot), block.name());
            many.merge(spot, 1, Integer::sum);
            for (final double off : new double[] {grid.middle(spot.across()) - there.across0(), there.across1()
                    - grid.middle(spot.across()), grid.middle(spot.along()) - there.along0(), there.along1()
                    - grid.middle(spot.along())}) {
                assertTrue(off < Grid.BLOCK / 2 - 250, block.name() + " keeps off its block's edge");
            }
        }
        assertEquals(grid.many() * grid.many() - 4, many.size(), "no block is empty");
        assertTrue(many.values().stream().allMatch(of -> of <= CityBlocks.HUTS), "none has more than a few: " + many);
        assertTrue(many.values().stream().filter(of -> of == 1).count() > 50, "most that are large are by themselves");
    }

    private int at(final Grid grid, final double least, final double most) {
        return (int) Math.floor((least + most) / 2 / grid.apart() + grid.many() / 2.0);
    }
}
