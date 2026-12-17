package melons.innocent.demos.town;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
            final Footprint there = all.get(one).footprint();
            final double street = town.roads().street() / 2 + 900;
            for (final double line : town.roads().lines()) {
                assertTrue(there.across0() > line + street || there.across1() < line - street, all.get(one).name());
                assertTrue(there.along0() > line + street || there.along1() < line - street, all.get(one).name());
            }
            assertTrue(there.across0() > town.roads().elevated() || there.across1() < -town.roads().elevated(),
                    all.get(one).name());
        }
    }
}
